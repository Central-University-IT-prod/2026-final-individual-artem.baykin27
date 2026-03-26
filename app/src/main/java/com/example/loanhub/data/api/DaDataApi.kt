package com.example.loanhub.data.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Url

data class DaDataRequest(val query: String)

data class DaDataSuggestion(
    val value: String,
    val unrestricted_value: String? = null,
    val data: Map<String, Any>? = null
)

data class DaDataResponse(val suggestions: List<DaDataSuggestion>)

interface DaDataApi {
    @POST
    suspend fun suggest(
        @Url url: String,
        @Header("Authorization") auth: String,
        @Body body: DaDataRequest
    ): Response<DaDataResponse>
}
