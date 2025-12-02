package com.ivnvrmn.dolarapphometask.domain.usecase

import com.ivnvrmn.dolarapphometask.data.di.IODispatcher
import com.ivnvrmn.dolarapphometask.domain.model.CurrencyCode
import com.ivnvrmn.dolarapphometask.domain.repository.CurrencyRepository
import com.ivnvrmn.dolarapphometask.domain.repository.ExchangeRateRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

class RefreshRatesForAllCurrenciesUseCase @Inject constructor(
    @IODispatcher private val ioDispatcher: CoroutineDispatcher,
    private val currencyRepository: CurrencyRepository,
    private val exchangeRateRepository: ExchangeRateRepository,
) {
    suspend operator fun invoke() = withContext(ioDispatcher) {
        val allCurrencies = currencyRepository.getAllCurrenciesOnce()
        if (allCurrencies.isEmpty()) return@withContext

        val codes: List<CurrencyCode> = allCurrencies.map { it.code }
        val tickers = exchangeRateRepository.fetchTickersForCurrencies(codes)

        currencyRepository.updateRatesFromTickers(tickers)
    }
}