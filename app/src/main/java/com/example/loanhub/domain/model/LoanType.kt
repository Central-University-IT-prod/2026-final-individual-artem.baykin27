package com.example.loanhub.domain.model

/**
 * Тип кредитного продукта.
 */
enum class LoanType(
    val displayName: String,
    val requiresFullName: Boolean,
    val requiresSeparateFio: Boolean,
    val requiresLoanAmount: Boolean,
    val requiresTerm: Boolean,
    val requiresPostalIndex: Boolean,
    val requiresPropertyAddress: Boolean,
    val requiresCarBrand: Boolean,
    val hasApprovalProbability: Boolean
) {
    CONSUMER(
        displayName = "Потребительский кредит",
        requiresFullName = true,
        requiresSeparateFio = false,
        requiresLoanAmount = true,
        requiresTerm = true,
        requiresPostalIndex = false,
        requiresPropertyAddress = false,
        requiresCarBrand = false,
        hasApprovalProbability = true
    ),
    MORTGAGE(
        displayName = "Ипотека",
        requiresFullName = true,
        requiresSeparateFio = false,
        requiresLoanAmount = true,
        requiresTerm = true,
        requiresPostalIndex = false,
        requiresPropertyAddress = true,
        requiresCarBrand = false,
        hasApprovalProbability = true
    ),
    CAR_LOAN(
        displayName = "Автокредит",
        requiresFullName = false,
        requiresSeparateFio = true,
        requiresLoanAmount = true,
        requiresTerm = true,
        requiresPostalIndex = false,
        requiresPropertyAddress = false,
        requiresCarBrand = true,
        hasApprovalProbability = true
    ),
    CREDIT_CARD(
        displayName = "Кредитная карта",
        requiresFullName = true,
        requiresSeparateFio = false,
        requiresLoanAmount = false,
        requiresTerm = false,
        requiresPostalIndex = true,
        requiresPropertyAddress = false,
        requiresCarBrand = false,
        hasApprovalProbability = false
    ),
    LEASING(
        displayName = "Лизинг",
        requiresFullName = true,
        requiresSeparateFio = false,
        requiresLoanAmount = true,
        requiresTerm = true,
        requiresPostalIndex = false,
        requiresPropertyAddress = false,
        requiresCarBrand = true,
        hasApprovalProbability = true
    );
}
