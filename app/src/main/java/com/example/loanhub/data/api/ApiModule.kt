package com.example.loanhub.data.api

import com.example.loanhub.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiModule {

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY
            else HttpLoggingInterceptor.Level.NONE
        })
        .build()

    val daDataApi: DaDataApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://suggestions.dadata.ru/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(DaDataApi::class.java)
    }

    val uniRateApi: UniRateApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.unirateapi.com/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(UniRateApi::class.java)
    }

    fun getDaDataAuthHeader(): String = "Token ${BuildConfig.DADATA_API_KEY}"

    val isDaDataAvailable: Boolean
        get() = BuildConfig.DADATA_API_KEY.isNotBlank()
}
