package com.example.loanhub.ui.form

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.loanhub.domain.model.Currency
import com.example.loanhub.domain.model.Draft
import com.example.loanhub.domain.model.LoanApplication
import com.example.loanhub.domain.model.LoanType
import com.example.loanhub.domain.validation.FormValidator
import com.example.loanhub.ui.components.formatDateDigits
import com.example.loanhub.ui.components.formatDepartmentCodeDigits
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private fun parseCurrency(code: String): Currency = try {
    Currency.entries.find { it.code == code } ?: Currency.RUB
} catch (_: Exception) {
    Currency.RUB
}

data class FormState(
    val currentStep: Int = 0,
    val fullName: String = "",
    val lastName: String = "",
    val firstName: String = "",
    val middleName: String = "",
    val passportSeries: String = "",
    val passportNumber: String = "",
    val issuedBy: String = "",
    val issueDate: String = "",
    val departmentCode: String = "",
    val inn: String = "",
    val registrationAddress: String = "",
    val snils: String = "",
    val email: String = "",
    val phone: String = "",
    val postalIndex: String = "",
    val organizationName: String = "",
    val organizationInn: String = "",
    val monthlyIncome: String = "",
    val monthlyIncomeCurrency: Currency = Currency.RUB,
    val loanAmount: String = "",
    val loanAmountCurrency: Currency = Currency.RUB,
    val termMonths: String = "",
    val propertyAddress: String = "",
    val carBrand: String = "",
    val errors: Map<String, String> = emptyMap()
)

class LoanFormViewModel(
    private val loanType: LoanType,
    private val draftId: String? = null,
    private val applicationId: String? = null
) : ViewModel() {

    private val _state = MutableStateFlow(FormState())
    val state: StateFlow<FormState> = _state.asStateFlow()

    val totalSteps: Int = 3
    /** ID черновика для удаления при подтверждении заявки */
    val draftIdForConfirm: String? = draftId
    /** ID заявки при редактировании */
    val editingApplicationId: String? = applicationId

    init {
        when {
            applicationId != null -> {
                com.example.loanhub.data.repository.ApplicationsRepository.getApplication(applicationId)?.let { app ->
                    if (app.loanType == loanType) {
                        _state.value = FormState(
                            fullName = app.fullName ?: "",
                            lastName = app.lastName ?: "",
                            firstName = app.firstName ?: "",
                            middleName = app.middleName ?: "",
                            passportSeries = app.passportSeries ?: "",
                            passportNumber = app.passportNumber ?: "",
                            issuedBy = app.issuedBy ?: "",
                            issueDate = app.issueDate ?: "",
                            departmentCode = app.departmentCode ?: "",
                            inn = app.inn ?: "",
                            registrationAddress = app.registrationAddress ?: "",
                            snils = app.snils ?: "",
                            email = app.email ?: "",
                            phone = app.phone ?: "",
                            postalIndex = app.postalIndex ?: "",
                            organizationName = app.organizationName ?: "",
                            organizationInn = app.organizationInn ?: "",
                            monthlyIncome = app.monthlyIncome?.toString() ?: "",
                            monthlyIncomeCurrency = app.monthlyIncomeCurrency,
                            loanAmount = app.loanAmount?.toString() ?: "",
                            loanAmountCurrency = app.loanAmountCurrency,
                            termMonths = app.termMonths?.toString() ?: "",
                            propertyAddress = app.propertyAddress ?: "",
                            carBrand = app.carBrand ?: ""
                        )
                    }
                }
            }
            draftId != null -> {
                com.example.loanhub.data.repository.ApplicationsRepository.getDraft(draftId)?.let { draft ->
                    if (draft.loanType == loanType.name) {
                        _state.value = FormState(
                            currentStep = draft.currentStep,
                            fullName = draft.fullName,
                            lastName = draft.lastName,
                            firstName = draft.firstName,
                            middleName = draft.middleName,
                            passportSeries = draft.passportSeries,
                            passportNumber = draft.passportNumber,
                            issuedBy = draft.issuedBy,
                            issueDate = draft.issueDate,
                            departmentCode = draft.departmentCode,
                            inn = draft.inn,
                            registrationAddress = draft.registrationAddress,
                            snils = draft.snils,
                            email = draft.email,
                            phone = draft.phone,
                            postalIndex = draft.postalIndex,
                            organizationName = draft.organizationName,
                            organizationInn = draft.organizationInn,
                            monthlyIncome = draft.monthlyIncome,
                            monthlyIncomeCurrency = parseCurrency(draft.monthlyIncomeCurrency),
                            loanAmount = draft.loanAmount,
                            loanAmountCurrency = parseCurrency(draft.loanAmountCurrency),
                            termMonths = draft.termMonths,
                            propertyAddress = draft.propertyAddress,
                            carBrand = draft.carBrand
                        )
                    }
                }
            }
        }
    }

    fun createDraft(): Draft? {
        val s = _state.value
        val draft = Draft(
            id = draftId ?: java.util.UUID.randomUUID().toString(),
            loanType = loanType.name,
            currentStep = s.currentStep,
            fullName = s.fullName,
            lastName = s.lastName,
            firstName = s.firstName,
            middleName = s.middleName,
            passportSeries = s.passportSeries,
            passportNumber = s.passportNumber,
            issuedBy = s.issuedBy,
            issueDate = s.issueDate,
            departmentCode = s.departmentCode,
            inn = s.inn,
            registrationAddress = s.registrationAddress,
            snils = s.snils,
            email = s.email,
            phone = s.phone,
            postalIndex = s.postalIndex,
            organizationName = s.organizationName,
            organizationInn = s.organizationInn,
            monthlyIncome = s.monthlyIncome,
            monthlyIncomeCurrency = s.monthlyIncomeCurrency.code,
            loanAmount = s.loanAmount,
            loanAmountCurrency = s.loanAmountCurrency.code,
            termMonths = s.termMonths,
            propertyAddress = s.propertyAddress,
            carBrand = s.carBrand
        )
        return if (draft.hasAnyData()) draft else null
    }

    fun updateField(field: String, value: String) {
        val current = _state.value
        val updated = when (field) {
            "fullName" -> current.copy(fullName = value)
            "lastName" -> current.copy(lastName = value)
            "firstName" -> current.copy(firstName = value)
            "middleName" -> current.copy(middleName = value)
            "passportSeries" -> current.copy(passportSeries = value.filter { it.isDigit() }.take(4))
            "passportNumber" -> current.copy(passportNumber = value.filter { it.isDigit() }.take(6))
            "issuedBy" -> current.copy(issuedBy = value)
            "issueDate" -> current.copy(issueDate = value)
            "departmentCode" -> current.copy(departmentCode = value.filter { it.isDigit() }.take(6))
            "inn" -> current.copy(inn = value.filter { it.isDigit() }.take(12))
            "registrationAddress" -> current.copy(registrationAddress = value)
            "snils" -> current.copy(snils = value.filter { it.isDigit() }.take(11))
            "email" -> current.copy(email = value)
            "phone" -> current.copy(phone = value.filter { it.isDigit() }.let { d ->
                if (d.length > 10 && (d.startsWith("8") || d.startsWith("7"))) d.drop(1).take(10) else d.take(10)
            })
            "postalIndex" -> current.copy(postalIndex = value)
            "organizationName" -> current.copy(organizationName = value)
            "organizationInn" -> current.copy(organizationInn = value.filter { it.isDigit() }.take(12))
            "monthlyIncome" -> current.copy(monthlyIncome = value)
            "loanAmount" -> current.copy(loanAmount = value)
            "termMonths" -> current.copy(termMonths = value)
            "propertyAddress" -> current.copy(propertyAddress = value)
            "carBrand" -> current.copy(carBrand = value)
            else -> current
        }
        _state.value = updated.copy(errors = updated.errors - field)
    }

    /**
     * Validates field on blur. Empty fields are not highlighted — only invalid data shows red.
     */
    fun validateFieldOnBlur(fieldName: String) {
        val s = _state.value
        val value = when (fieldName) {
            "lastName" -> s.lastName
            "firstName" -> s.firstName
            "middleName" -> s.middleName
            "fullName" -> s.fullName
            "passportSeries" -> s.passportSeries
            "passportNumber" -> s.passportNumber
            "issuedBy" -> s.issuedBy
            "issueDate" -> s.issueDate
            "departmentCode" -> s.departmentCode
            "inn" -> s.inn
            "registrationAddress" -> s.registrationAddress
            "snils" -> s.snils
            "email" -> s.email
            "phone" -> s.phone
            "postalIndex" -> s.postalIndex
            "organizationName" -> s.organizationName
            "organizationInn" -> s.organizationInn
            "monthlyIncome" -> s.monthlyIncome
            "loanAmount" -> s.loanAmount
            "termMonths" -> s.termMonths
            "propertyAddress" -> s.propertyAddress
            "carBrand" -> s.carBrand
            else -> ""
        }
        if (value.isBlank()) {
            val newErrors = s.errors - fieldName
            if (newErrors != s.errors) _state.value = s.copy(errors = newErrors)
            return
        }
        val err = when (s.currentStep) {
            0 -> when (fieldName) {
                "lastName" -> FormValidator.validateRequired(s.lastName, "Фамилия")
                "firstName" -> FormValidator.validateRequired(s.firstName, "Имя")
                "middleName" -> FormValidator.validateRequired(s.middleName, "Отчество")
                "fullName" -> FormValidator.validateFullNameThreeWords(s.fullName)
                "passportSeries" -> FormValidator.validatePassportSeries(s.passportSeries)
                "passportNumber" -> FormValidator.validatePassportNumber(s.passportNumber)
                "issuedBy" -> FormValidator.validateRequired(s.issuedBy, "Кем выдан")
                "issueDate" -> (FormValidator.validateRequired(s.issueDate, "Дата выдачи")
                    ?: FormValidator.validateDate(formatDateDigits(s.issueDate)))
                "departmentCode" -> (FormValidator.validateRequired(s.departmentCode, "Код подразделения")
                    ?: FormValidator.validateDepartmentCode(formatDepartmentCodeDigits(s.departmentCode)))
                "inn" -> FormValidator.validateInn(s.inn)
                else -> null
            }
            1 -> when (fieldName) {
                "registrationAddress" -> FormValidator.validateRequired(s.registrationAddress, "Адрес")
                "snils" -> FormValidator.validateSnils(s.snils)
                "email" -> if (loanType != LoanType.CREDIT_CARD) FormValidator.validateEmail(s.email) else null
                "phone" -> FormValidator.validatePhone(s.phone)
                "postalIndex" -> if (loanType.requiresPostalIndex) FormValidator.validatePostalIndex(s.postalIndex) else null
                else -> null
            }
            2 -> when (fieldName) {
                "organizationName" -> FormValidator.validateRequired(s.organizationName, "Организация")
                "organizationInn" -> FormValidator.validateInn(s.organizationInn)
                "monthlyIncome" -> FormValidator.validatePositiveNumber(s.monthlyIncome, "Доход")
                "loanAmount" -> if (loanType.requiresLoanAmount) FormValidator.validatePositiveNumber(s.loanAmount, "Сумма кредита") else null
                "termMonths" -> if (loanType.requiresTerm) FormValidator.validateTerm(s.termMonths) else null
                "propertyAddress" -> if (loanType.requiresPropertyAddress) FormValidator.validateRequired(s.propertyAddress, "Адрес объекта") else null
                "carBrand" -> if (loanType.requiresCarBrand) FormValidator.validateRequired(s.carBrand, "Марка автомобиля") else null
                else -> null
            }
            else -> null
        }
        val newErrors = if (err != null) s.errors + (fieldName to err) else s.errors - fieldName
        if (newErrors != s.errors) _state.value = s.copy(errors = newErrors)
    }

    fun updateCurrency(field: String, currency: Currency) {
        _state.value = _state.value.copy(
            monthlyIncomeCurrency = if (field == "income") currency else _state.value.monthlyIncomeCurrency,
            loanAmountCurrency = if (field == "loan") currency else _state.value.loanAmountCurrency
        )
    }

    fun isCurrentStepComplete(): Boolean {
        val s = _state.value
        return hasAllRequiredFilled(s, loanType) && validateFormStep(s, loanType).isEmpty()
    }

    fun nextStep(): Boolean {
        val s = _state.value
        if (!hasAllRequiredFilled(s, loanType)) return false

        val errors = validateFormStep(s, loanType)
        if (errors.isNotEmpty()) {
            _state.value = s.copy(errors = errors)
            return false
        }

        if (s.currentStep < totalSteps - 1) {
            _state.value = s.copy(currentStep = s.currentStep + 1, errors = emptyMap())
            return true
        }
        return false
    }

    fun prevStep() {
        val s = _state.value
        if (s.currentStep > 0) {
            _state.value = s.copy(currentStep = s.currentStep - 1, errors = emptyMap())
        }
    }

    fun buildApplication(): LoanApplication {
        val s = _state.value
        return LoanApplication(
            id = applicationId ?: java.util.UUID.randomUUID().toString(),
            loanType = loanType,
            fullName = if (loanType.requiresFullName) s.fullName.takeIf { it.isNotBlank() } else null,
            lastName = if (loanType.requiresSeparateFio) s.lastName.takeIf { it.isNotBlank() } else null,
            firstName = if (loanType.requiresSeparateFio) s.firstName.takeIf { it.isNotBlank() } else null,
            middleName = if (loanType.requiresSeparateFio) s.middleName.takeIf { it.isNotBlank() } else null,
            passportSeries = s.passportSeries.takeIf { it.isNotBlank() },
            passportNumber = s.passportNumber.takeIf { it.isNotBlank() },
            issuedBy = s.issuedBy.takeIf { it.isNotBlank() },
            issueDate = formatDateDigits(s.issueDate).takeIf { s.issueDate.isNotBlank() },
            departmentCode = formatDepartmentCodeDigits(s.departmentCode).takeIf { s.departmentCode.isNotBlank() },
            inn = s.inn.takeIf { it.isNotBlank() },
            registrationAddress = s.registrationAddress.takeIf { it.isNotBlank() },
            snils = s.snils.takeIf { it.isNotBlank() },
            email = s.email.takeIf { it.isNotBlank() },
            phone = s.phone.takeIf { it.isNotBlank() },
            postalIndex = s.postalIndex.takeIf { it.isNotBlank() },
            organizationName = s.organizationName.takeIf { it.isNotBlank() },
            organizationInn = s.organizationInn.takeIf { it.isNotBlank() },
            monthlyIncome = s.monthlyIncome.replace(",", ".").toDoubleOrNull(),
            monthlyIncomeCurrency = s.monthlyIncomeCurrency,
            loanAmount = s.loanAmount.replace(",", ".").toDoubleOrNull(),
            loanAmountCurrency = s.loanAmountCurrency,
            termMonths = s.termMonths.toIntOrNull(),
            propertyAddress = s.propertyAddress.takeIf { it.isNotBlank() },
            carBrand = s.carBrand.takeIf { it.isNotBlank() }
        )
    }
}

