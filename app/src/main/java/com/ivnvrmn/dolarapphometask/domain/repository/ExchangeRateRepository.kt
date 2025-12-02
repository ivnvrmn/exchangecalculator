package com.ivnvrmn.dolarapphometask.domain.repository

import com.ivnvrmn.dolarapphometask.domain.model.CurrencyCode
import com.ivnvrmn.dolarapphometask.domain.model.Ticker

interface ExchangeRateRepository {
    suspend fun fetchTickersForCurrencies(codes: List<CurrencyCode>): List<Ticker>
}