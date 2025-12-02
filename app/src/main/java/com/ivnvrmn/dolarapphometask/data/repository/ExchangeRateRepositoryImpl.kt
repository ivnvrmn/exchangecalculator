package com.ivnvrmn.dolarapphometask.data.repository

import com.ivnvrmn.dolarapphometask.data.mapper.toDomain
import com.ivnvrmn.dolarapphometask.data.remote.ExchangeRateApi
import com.ivnvrmn.dolarapphometask.domain.model.CurrencyCode
import com.ivnvrmn.dolarapphometask.domain.model.Ticker
import com.ivnvrmn.dolarapphometask.domain.repository.ExchangeRateRepository
import javax.inject.Inject

class ExchangeRateRepositoryImpl @Inject constructor(
    private val api: ExchangeRateApi,
) : ExchangeRateRepository {

    override suspend fun fetchTickersForCurrencies(codes: List<CurrencyCode>): List<Ticker> {
        if (codes.isEmpty()) return emptyList()

        val tickerDtos = api.getTickers(codes.map { it.code })
        return tickerDtos.map { it.toDomain() }
    }
}