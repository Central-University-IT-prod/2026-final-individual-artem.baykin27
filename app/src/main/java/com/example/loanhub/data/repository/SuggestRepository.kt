package com.example.loanhub.data.repository

import com.example.loanhub.data.api.ApiModule
import com.example.loanhub.data.api.DaDataRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val DADATA_BASE = "https://suggestions.dadata.ru/suggestions/api/4_1/rs/suggest/"

object SuggestRepository {

    suspend fun suggestAddress(query: String): List<String> = withContext(Dispatchers.IO) {
        if (query.isBlank() || !ApiModule.isDaDataAvailable) return@withContext emptyList()
        try {
            val response = ApiModule.daDataApi.suggest(
                url = "${DADATA_BASE}address",
                auth = ApiModule.getDaDataAuthHeader(),
                body = DaDataRequest(query = query)
            )
            response.body()?.suggestions?.map { it.value } ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun suggestName(query: String): List<String> = withContext(Dispatchers.IO) {
        if (query.isBlank() || !ApiModule.isDaDataAvailable) return@withContext emptyList()
        try {
            val response = ApiModule.daDataApi.suggest(
                url = "${DADATA_BASE}name",
                auth = ApiModule.getDaDataAuthHeader(),
                body = DaDataRequest(query = query)
            )
            response.body()?.suggestions?.map { it.value } ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun suggestSurname(query: String): List<String> = withContext(Dispatchers.IO) {
        suggestName(query).mapNotNull { fullName ->
            fullName.split(" ").firstOrNull()?.takeIf { it.isNotBlank() }
        }.distinct()
    }

    suspend fun suggestFirstName(query: String): List<String> = withContext(Dispatchers.IO) {
        suggestName(query).mapNotNull { fullName ->
            fullName.split(" ").getOrNull(1)?.takeIf { it.isNotBlank() }
        }.distinct()
    }

    suspend fun suggestMiddleName(query: String): List<String> = withContext(Dispatchers.IO) {
        suggestName(query).mapNotNull { fullName ->
            fullName.split(" ").getOrNull(2)?.takeIf { it.isNotBlank() }
        }.distinct()
    }

    suspend fun suggestEmail(query: String): List<String> = withContext(Dispatchers.IO) {
        if (query.isBlank() || !ApiModule.isDaDataAvailable) return@withContext emptyList()
        try {
            val response = ApiModule.daDataApi.suggest(
                url = "${DADATA_BASE}email",
                auth = ApiModule.getDaDataAuthHeader(),
                body = DaDataRequest(query = query)
            )
            response.body()?.suggestions?.map { it.value } ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun suggestFmsUnit(query: String): List<String> = withContext(Dispatchers.IO) {
        if (query.isBlank() || !ApiModule.isDaDataAvailable) return@withContext emptyList()
        try {
            val response = ApiModule.daDataApi.suggest(
                url = "${DADATA_BASE}fms_unit",
                auth = ApiModule.getDaDataAuthHeader(),
                body = DaDataRequest(query = query)
            )
            response.body()?.suggestions?.map { it.value } ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun suggestParty(query: String): List<String> = withContext(Dispatchers.IO) {
        if (query.isBlank() || !ApiModule.isDaDataAvailable) return@withContext emptyList()
        try {
            val response = ApiModule.daDataApi.suggest(
                url = "${DADATA_BASE}party",
                auth = ApiModule.getDaDataAuthHeader(),
                body = DaDataRequest(query = query)
            )
            response.body()?.suggestions?.map { it.value } ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun suggestCarBrand(query: String): List<String> = withContext(Dispatchers.IO) {
        if (query.isBlank() || !ApiModule.isDaDataAvailable) return@withContext emptyList()
        try {
            val response = ApiModule.daDataApi.suggest(
                url = "${DADATA_BASE}car_brand",
                auth = ApiModule.getDaDataAuthHeader(),
                body = DaDataRequest(query = query)
            )
            response.body()?.suggestions?.map { it.value } ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }
}
