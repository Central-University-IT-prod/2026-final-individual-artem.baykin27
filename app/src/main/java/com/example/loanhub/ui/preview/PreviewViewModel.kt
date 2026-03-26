package com.example.loanhub.ui.preview

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.loanhub.data.repository.ApplicationsRepository
import com.example.loanhub.data.repository.CurrencyRepository
import com.example.loanhub.domain.model.Currency
import com.example.loanhub.domain.model.LoanApplication
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.ceil
import kotlin.math.floor

data class PreviewRow(val label: String, val value: String)

data class PreviewState(
    val application: LoanApplication? = null,
    val rows: List<PreviewRow> = emptyList(),
    val isLoading: Boolean = true
)

class PreviewViewModel : ViewModel() {

    private val _state = MutableStateFlow(PreviewState())
    val state: StateFlow<PreviewState> = _state.asStateFlow()

    fun load() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            val app = ApplicationsRepository.currentDraft.value ?: return@launch
            val rows = buildPreviewRows(app)
            _state.value = PreviewState(application = app, rows = rows, isLoading = false)
        }
    }

    private suspend fun buildPreviewRows(app: LoanApplication): List<PreviewRow> {
        val list = mutableListOf<PreviewRow>()
        list.add(PreviewRow("Тип кредита", app.loanType.displayName))

        if (app.fullName != null) list.add(PreviewRow("ФИО", app.fullName))
        if (app.lastName != null) list.add(PreviewRow("Фамилия", app.lastName))
        if (app.firstName != null) list.add(PreviewRow("Имя", app.firstName))
        if (app.middleName != null) list.add(PreviewRow("Отчество", app.middleName))
        app.passportFull?.let { list.add(PreviewRow("Паспорт", it)) }
        if (app.issuedBy != null) list.add(PreviewRow("Кем выдан", app.issuedBy))
        if (app.issueDate != null) list.add(PreviewRow("Дата выдачи", app.issueDate))
        if (app.departmentCode != null) list.add(PreviewRow("Код подразделения", app.departmentCode))
        if (app.inn != null) list.add(PreviewRow("ИНН", app.inn))
        if (app.registrationAddress != null) list.add(PreviewRow("Адрес регистрации", app.registrationAddress))
        if (app.snils != null) list.add(PreviewRow("СНИЛС", app.snils))
        if (app.email != null) list.add(PreviewRow("Email", app.email))
        if (app.phone != null) list.add(PreviewRow("Телефон", app.phone))
        if (app.postalIndex != null) list.add(PreviewRow("Почтовый индекс", app.postalIndex))
        if (app.organizationName != null) list.add(PreviewRow("Организация", app.organizationName))
        if (app.organizationInn != null) list.add(PreviewRow("ИНН работодателя", app.organizationInn))

        val incomeRub = app.monthlyIncome?.let { convertIncome(it, app.monthlyIncomeCurrency) }
        if (incomeRub != null) list.add(PreviewRow("Ежемесячный доход", "$incomeRub ₽"))

        if (app.propertyAddress != null) list.add(PreviewRow("Адрес объекта", app.propertyAddress))
        if (app.carBrand != null) list.add(PreviewRow("Марка авто", app.carBrand))

        val loanRub = app.loanAmount?.let { convertLoanAmount(it, app.loanAmountCurrency) }
        if (loanRub != null) list.add(PreviewRow("Сумма кредита", "$loanRub ₽"))
        if (app.termMonths != null) list.add(PreviewRow("Срок (мес.)", app.termMonths.toString()))

        return list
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
