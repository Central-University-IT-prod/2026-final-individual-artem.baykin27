package com.example.loanhub.data.repository

import com.example.loanhub.BuildConfig
import com.example.loanhub.data.api.ApiModule
import com.example.loanhub.data.api.UniRateApi
import com.example.loanhub.domain.model.Currency
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object CurrencyRepository {

    suspend fun convertToRub(amount: Double, from: Currency): Double = withContext(Dispatchers.IO) {
        if (from == Currency.RUB) return@withContext amount
        try {
            val response = ApiModule.uniRateApi.convert(
                apiKey = BuildConfig.UNIRATE_API_KEY,
                from = from.code,
                to = "RUB",
                amount = amount
            )
            response.body()?.result ?: amount
        } catch (_: Exception) {
            amount
        }
    }
}
