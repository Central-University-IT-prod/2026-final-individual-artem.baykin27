package com.example.loanhub.domain.model

import java.util.UUID

/**
 * Модель кредитной заявки. Поддерживает все типы кредитов с опциональными полями.
 */
data class LoanApplication(
    val id: String = UUID.randomUUID().toString(),
    val loanType: LoanType,
    val createdAt: Long = System.currentTimeMillis(),

    // ФИО (общее или раздельно)
    val fullName: String? = null,
    val lastName: String? = null,
    val firstName: String? = null,
    val middleName: String? = null,

    // Паспорт
    val passportSeries: String? = null,
    val passportNumber: String? = null,
    val issuedBy: String? = null,
    val issueDate: String? = null,
    val departmentCode: String? = null,

    val inn: String? = null,
    val registrationAddress: String? = null,
    val snils: String? = null,
    val email: String? = null,
    val phone: String? = null,
    val postalIndex: String? = null,

    // Работодатель
    val organizationName: String? = null,
    val organizationInn: String? = null,

    // Финансы
    val monthlyIncome: Double? = null,
    val monthlyIncomeCurrency: Currency = Currency.RUB,
    val loanAmount: Double? = null,
    val loanAmountCurrency: Currency = Currency.RUB,
    val termMonths: Int? = null,

    // Специфичные поля
    val propertyAddress: String? = null,
    val carBrand: String? = null
) {
    val passportFull: String?
        get() = if (!passportSeries.isNullOrBlank() && !passportNumber.isNullOrBlank()) {
            "$passportSeries $passportNumber"
        } else null

    /** ФИО для отображения в списке заявок: fullName или "Фамилия Имя Отчество". */
    val fio: String
        get() = if (loanType.requiresFullName) {
            fullName?.takeIf { it.isNotBlank() } ?: ""
        } else {
            listOfNotNull(lastName, firstName, middleName).joinToString(" ").trim()
        }

    val displayName: String
        get() = when (loanType) {
            LoanType.CONSUMER -> fullName ?: "Потребительский кредит"
            LoanType.MORTGAGE -> fullName ?: "Ипотека"
            LoanType.CAR_LOAN -> listOfNotNull(lastName, firstName, middleName).joinToString(" ").ifBlank { "Автокредит" }
            LoanType.CREDIT_CARD -> fullName ?: "Кредитная карта"
            LoanType.LEASING -> fullName ?: "Лизинг"
        }
}
