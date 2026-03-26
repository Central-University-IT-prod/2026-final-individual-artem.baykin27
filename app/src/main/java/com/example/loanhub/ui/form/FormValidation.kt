package com.example.loanhub.ui.form

import com.example.loanhub.domain.model.LoanType
import com.example.loanhub.domain.validation.FormValidator
import com.example.loanhub.ui.components.formatDateDigits
import com.example.loanhub.ui.components.formatDepartmentCodeDigits

/**
 * Returns format/validity errors only. Empty fields are not highlighted — only invalid data.
 * Visible for testing.
 */
internal fun validateFormStep(s: FormState, loanType: LoanType): Map<String, String> {
    val errors = mutableMapOf<String, String>()
    fun addErr(field: String, err: String?) {
        if (err != null) errors[field] = err
    }
    when (s.currentStep) {
        0 -> {
            if (loanType.requiresSeparateFio) {
                if (s.lastName.isNotBlank()) FormValidator.validateRequired(s.lastName, "Фамилия")?.let { addErr("lastName", it) }
                if (s.firstName.isNotBlank()) FormValidator.validateRequired(s.firstName, "Имя")?.let { addErr("firstName", it) }
                if (s.middleName.isNotBlank()) FormValidator.validateRequired(s.middleName, "Отчество")?.let { addErr("middleName", it) }
            } else {
                if (s.fullName.isNotBlank()) FormValidator.validateFullNameThreeWords(s.fullName)?.let { addErr("fullName", it) }
            }
            if (s.passportSeries.isNotBlank()) FormValidator.validatePassportSeries(s.passportSeries)?.let { addErr("passportSeries", it) }
            if (s.passportNumber.isNotBlank()) FormValidator.validatePassportNumber(s.passportNumber)?.let { addErr("passportNumber", it) }
            if (s.issuedBy.isNotBlank()) FormValidator.validateRequired(s.issuedBy, "Кем выдан")?.let { addErr("issuedBy", it) }
            if (s.issueDate.isNotBlank()) (FormValidator.validateRequired(s.issueDate, "Дата выдачи")
                ?: FormValidator.validateDate(formatDateDigits(s.issueDate)))?.let { addErr("issueDate", it) }
            if (s.departmentCode.isNotBlank()) (FormValidator.validateRequired(s.departmentCode, "Код подразделения")
                ?: FormValidator.validateDepartmentCode(formatDepartmentCodeDigits(s.departmentCode)))?.let { addErr("departmentCode", it) }
            if (s.inn.isNotBlank()) FormValidator.validateInn(s.inn)?.let { addErr("inn", it) }
        }
        1 -> {
            if (s.registrationAddress.isNotBlank()) FormValidator.validateRequired(s.registrationAddress, "Адрес")?.let { addErr("registrationAddress", it) }
            if (s.snils.isNotBlank()) FormValidator.validateSnils(s.snils)?.let { addErr("snils", it) }
            if (loanType != LoanType.CREDIT_CARD && s.email.isNotBlank()) FormValidator.validateEmail(s.email)?.let { addErr("email", it) }
            if (s.phone.isNotBlank()) FormValidator.validatePhone(s.phone)?.let { addErr("phone", it) }
            if (loanType.requiresPostalIndex && s.postalIndex.isNotBlank()) FormValidator.validatePostalIndex(s.postalIndex)?.let { addErr("postalIndex", it) }
        }
        2 -> {
            if (s.organizationName.isNotBlank()) FormValidator.validateRequired(s.organizationName, "Организация")?.let { addErr("organizationName", it) }
            if (s.organizationInn.isNotBlank()) FormValidator.validateInn(s.organizationInn)?.let { addErr("organizationInn", it) }
            if (s.monthlyIncome.isNotBlank()) FormValidator.validatePositiveNumber(s.monthlyIncome, "Доход")?.let { addErr("monthlyIncome", it) }
            if (loanType.requiresLoanAmount && s.loanAmount.isNotBlank()) FormValidator.validatePositiveNumber(s.loanAmount, "Сумма кредита")?.let { addErr("loanAmount", it) }
            if (loanType.requiresTerm && s.termMonths.isNotBlank()) FormValidator.validateTerm(s.termMonths)?.let { addErr("termMonths", it) }
            if (loanType.requiresPropertyAddress && s.propertyAddress.isNotBlank()) FormValidator.validateRequired(s.propertyAddress, "Адрес объекта")?.let { addErr("propertyAddress", it) }
            if (loanType.requiresCarBrand && s.carBrand.isNotBlank()) FormValidator.validateRequired(s.carBrand, "Марка автомобиля")?.let { addErr("carBrand", it) }
        }
    }
    return errors
}

/** Returns true if all required fields for current step are filled. Visible for testing. */
internal fun hasAllRequiredFilled(s: FormState, loanType: LoanType): Boolean {
    return when (s.currentStep) {
        0 -> {
            val fioOk = if (loanType.requiresSeparateFio) {
                s.lastName.isNotBlank() && s.firstName.isNotBlank() && s.middleName.isNotBlank()
            } else {
                s.fullName.isNotBlank()
            }
            fioOk && s.passportSeries.isNotBlank() && s.passportNumber.isNotBlank() &&
                s.issuedBy.isNotBlank() && s.issueDate.isNotBlank() && s.departmentCode.isNotBlank() && s.inn.isNotBlank()
        }
        1 -> {
            var ok = s.registrationAddress.isNotBlank() && s.snils.isNotBlank() && s.phone.isNotBlank()
            if (loanType != LoanType.CREDIT_CARD) ok = ok && s.email.isNotBlank()
            if (loanType.requiresPostalIndex) ok = ok && s.postalIndex.isNotBlank()
            ok
        }
        2 -> {
            var ok = s.organizationName.isNotBlank() && s.organizationInn.isNotBlank() && s.monthlyIncome.isNotBlank()
            if (loanType.requiresLoanAmount) ok = ok && s.loanAmount.isNotBlank()
            if (loanType.requiresTerm) ok = ok && s.termMonths.isNotBlank()
            if (loanType.requiresPropertyAddress) ok = ok && s.propertyAddress.isNotBlank()
            if (loanType.requiresCarBrand) ok = ok && s.carBrand.isNotBlank()
            ok
        }
        else -> true
    }
}
