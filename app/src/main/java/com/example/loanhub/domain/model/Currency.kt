package com.example.loanhub.domain.model

/**
 * Поддерживаемые валюты для дохода и суммы кредита.
 */
enum class Currency(val code: String, val displayName: String) {
    RUB("RUB", "Рубли"),
    USD("USD", "Доллары"),
    EUR("EUR", "Евро"),
    CNY("CNY", "Юани"),
    USDT("USDT", "USDT");
}
