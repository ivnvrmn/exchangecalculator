package com.ivnvrmn.dolarapphometask.domain.repository

import com.ivnvrmn.dolarapphometask.domain.model.Currency
import com.ivnvrmn.dolarapphometask.domain.model.CurrencyCode
import com.ivnvrmn.dolarapphometask.domain.model.Ticker
import kotlinx.coroutines.flow.Flow

interface CurrencyRepository {

    fun observeAllCurrencies(): Flow<List<Currency>>

    fun observeSelectedCurrencies(): Flow<List<Currency>>

    suspend fun getAllCurrenciesOnce(): List<Currency>

    suspend fun syncAvailableCurrencies()

    suspend fun setCurrencySelected(code: CurrencyCode, selected: Boolean)

    suspend fun updateRatesFromTickers(tickers: List<Ticker>)

    suspend fun getSelectedCurrenciesOnce(): List<Currency>

    suspend fun getCurrencyByCode(code: CurrencyCode): Currency?

    suspend fun updateSelectedCurrency(code: CurrencyCode)
}