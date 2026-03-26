package com.example.loanhub.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.loanhub.data.repository.ApplicationsRepository
import com.example.loanhub.data.repository.CurrencyRepository
import com.example.loanhub.domain.model.ApprovalCalculator
import com.example.loanhub.domain.model.ApprovalProbability
import com.example.loanhub.domain.model.Currency
import com.example.loanhub.domain.model.LoanApplication
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.ceil
import kotlin.math.floor

data class DetailRow(val label: String, val value: String, val isProbability: Boolean = false)

data class ApplicationDetailState(
    val application: LoanApplication? = null,
    val rows: List<DetailRow> = emptyList(),
    val probability: ApprovalProbability? = null,
    val comparisonRows: List<DetailRow> = emptyList(),
    val isLoading: Boolean = true
)

class ApplicationDetailViewModel(
    private val applicationId: String
) : ViewModel() {

    private val _state = MutableStateFlow(ApplicationDetailState())
    val state: StateFlow<ApplicationDetailState> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            val app = ApplicationsRepository.getApplication(applicationId) ?: run {
                _state.value = ApplicationDetailState(isLoading = false)
                return@launch
            }
            val (rows, probability) = buildRows(app)
            val comparison = buildComparison(app)
            _state.value = ApplicationDetailState(
                application = app,
                rows = rows,
                probability = probability,
                comparisonRows = comparison,
                isLoading = false
            )
        }
    }

    private suspend fun buildRows(app: LoanApplication): Pair<List<DetailRow>, ApprovalProbability?> {
        val list = mutableListOf<DetailRow>()
        list.add(DetailRow("Тип кредита", app.loanType.displayName))

        if (app.fullName != null) list.add(DetailRow("ФИО", app.fullName))
        if (app.lastName != null) list.add(DetailRow("Фамилия", app.lastName))
        if (app.firstName != null) list.add(DetailRow("Имя", app.firstName))
        if (app.middleName != null) list.add(DetailRow("Отчество", app.middleName))
        app.passportFull?.let { list.add(DetailRow("Паспорт", it)) }
        if (app.issuedBy != null) list.add(DetailRow("Кем выдан", app.issuedBy))
        if (app.issueDate != null) list.add(DetailRow("Дата выдачи", app.issueDate))
        if (app.departmentCode != null) list.add(DetailRow("Код подразделения", app.departmentCode))
        if (app.inn != null) list.add(DetailRow("ИНН", app.inn))
        if (app.registrationAddress != null) list.add(DetailRow("Адрес регистрации", app.registrationAddress))
        if (app.snils != null) list.add(DetailRow("СНИЛС", app.snils))
        if (app.email != null) list.add(DetailRow("Email", app.email))
        if (app.phone != null) list.add(DetailRow("Телефон", app.phone))
        if (app.postalIndex != null) list.add(DetailRow("Почтовый индекс", app.postalIndex))
        if (app.organizationName != null) list.add(DetailRow("Организация", app.organizationName))
        if (app.organizationInn != null) list.add(DetailRow("ИНН работодателя", app.organizationInn))

        val incomeRub = app.monthlyIncome?.let { convertIncome(it, app.monthlyIncomeCurrency) }
        if (incomeRub != null) list.add(DetailRow("Ежемесячный доход", "$incomeRub ₽"))

        if (app.propertyAddress != null) list.add(DetailRow("Адрес объекта", app.propertyAddress))
        if (app.carBrand != null) list.add(DetailRow("Марка авто", app.carBrand))

        val loanRub = app.loanAmount?.let { convertLoanAmount(it, app.loanAmountCurrency) }
        if (loanRub != null) list.add(DetailRow("Сумма кредита", "$loanRub ₽"))
        if (app.termMonths != null) list.add(DetailRow("Срок (мес.)", app.termMonths.toString()))

        var probability: ApprovalProbability? = null
        if (app.loanType.hasApprovalProbability && incomeRub != null && loanRub != null && app.termMonths != null) {
            val payment = ApprovalCalculator.monthlyPayment(loanRub.toDouble(), app.termMonths)
            probability = ApprovalCalculator.calculate(incomeRub, payment)
            list.add(DetailRow("Вероятность подтверждения", probability.displayName, isProbability = true))
        }

        return list to probability
    }

    private suspend fun buildComparison(current: LoanApplication): List<DetailRow> {
        val sameType = ApplicationsRepository.getApplicationsByType(current.loanType)
            .filter { it.id != current.id }
        if (sameType.isEmpty()) return emptyList()

        val currentIncome = current.monthlyIncome?.let { convertIncome(it, current.monthlyIncomeCurrency) } ?: 0
        val currentLoan = current.loanAmount?.let { convertLoanAmount(it, current.loanAmountCurrency) } ?: 0
        val currentPayment = if (current.termMonths != null && current.termMonths > 0)
            ApprovalCalculator.monthlyPayment(currentLoan.toDouble(), current.termMonths) else 0.0

        val others = sameType.take(3).map { other ->
            val income = other.monthlyIncome?.let { convertIncome(it, other.monthlyIncomeCurrency) } ?: 0
            val loan = other.loanAmount?.let { convertLoanAmount(it, other.loanAmountCurrency) } ?: 0
            val payment = if (other.termMonths != null && other.termMonths > 0)
                ApprovalCalculator.monthlyPayment(loan.toDouble(), other.termMonths) else 0.0
            val prob = if (income > 0) ApprovalCalculator.calculate(income, payment) else null
            other.displayName to (prob?.displayName ?: "-")
        }
        return listOf(
            DetailRow("Текущая заявка", "Вероятность: ${if (currentIncome > 0 && current.loanType.hasApprovalProbability) 
                ApprovalCalculator.calculate(currentIncome, currentPayment).displayName else "-"}")
        ) + others.map { DetailRow(it.first, it.second) }
    }

    private suspend fun convertIncome(amount: Double, currency: Currency): Int {
        if (currency == Currency.RUB) return amount.toInt()
        val converted = CurrencyRepository.convertToRub(amount, currency)
        return floor(converted).toInt()
    }

    private suspend fun convertLoanAmount(amount: Double, currency: Currency): Int {
        if (currency == Currency.RUB) return amount.toInt()
        val converted = CurrencyRepository.convertToRub(amount, currency)
        return ceil(converted).toInt()
    }
}
