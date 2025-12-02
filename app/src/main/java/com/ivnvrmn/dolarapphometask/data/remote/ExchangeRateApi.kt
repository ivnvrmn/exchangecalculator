package com.ivnvrmn.dolarapphometask.data.remote

import com.ivnvrmn.dolarapphometask.data.remote.dto.TickerDto
import retrofit2.http.GET
import retrofit2.http.Query

interface ExchangeRateApi {

    @GET("v1/tickers")
    suspend fun getTickers(
        @Query("currencies") currencies: List<String>
    ): List<TickerDto>

    @GET("v1/tickers-currencies")
    suspend fun getAvailableCurrencies(): List<String>
}