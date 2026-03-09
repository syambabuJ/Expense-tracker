package com.example.expensetracker.network

import com.example.expensetracker.models.CurrencyResponse
import retrofit2.http.GET
import retrofit2.http.Path

interface CurrencyAPI {

    @GET("latest/{base}")
    suspend fun getLatestRates(
        @Path("base") base: String = "USD"
    ): CurrencyResponse

    @GET("{date}/{base}")
    suspend fun getHistoricalRates(
        @Path("date") date: String,
        @Path("base") base: String = "USD"
    ): CurrencyResponse
}