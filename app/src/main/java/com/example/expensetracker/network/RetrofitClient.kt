package com.example.expensetracker.network

import com.example.expensetracker.BuildConfig
import com.example.expensetracker.utils.Constants
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) {
            HttpLoggingInterceptor.Level.BODY
        } else {
            HttpLoggingInterceptor.Level.NONE
        }
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val retrofitBuilder = Retrofit.Builder()
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())

    val currencyApi: CurrencyAPI by lazy {
        retrofitBuilder
            .baseUrl(Constants.CURRENCY_BASE_URL)
            .build()
            .create(CurrencyAPI::class.java)
    }

    val geminiApi: GeminiAPI by lazy {
        retrofitBuilder
            .baseUrl(Constants.GEMINI_BASE_URL)
            .build()
            .create(GeminiAPI::class.java)
    }
}