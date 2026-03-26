package com.example.loanhub.domain.model

import java.util.UUID

/**
 * Черновик незавершённой заявки. Сохраняет состояние формы для последующего продолжения.
 */
data class Draft(
    val id: String = UUID.randomUUID().toString(),
    val loanType: String,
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
    val monthlyIncomeCurrency: String = Currency.RUB.code,
    val loanAmount: String = "",
    val loanAmountCurrency: String = Currency.RUB.code,
    val termMonths: String = "",
    val propertyAddress: String = "",
    val carBrand: String = "",
    val createdAt: Long = System.currentTimeMillis()
) {
    fun hasAnyData(): Boolean =
        fullName.isNotBlank() || lastName.isNotBlank() || firstName.isNotBlank() ||
            passportSeries.isNotBlank() || passportNumber.isNotBlank() ||
            issuedBy.isNotBlank() || issueDate.isNotBlank() || departmentCode.isNotBlank() ||
            inn.isNotBlank() || registrationAddress.isNotBlank() || currentStep > 0
}
