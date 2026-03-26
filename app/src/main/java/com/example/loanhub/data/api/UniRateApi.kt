package com.example.loanhub.data.api

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

data class ConvertResponse(val result: Double)

interface UniRateApi {
    @GET("api/convert")
    suspend fun convert(
        @Query("api_key") apiKey: String,
        @Query("from") from: String,
        @Query("to") to: String,
        @Query("amount") amount: Double
    ): Response<ConvertResponse>
}
