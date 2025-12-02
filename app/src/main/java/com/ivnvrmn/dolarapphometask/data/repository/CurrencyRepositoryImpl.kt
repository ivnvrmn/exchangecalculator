package com.ivnvrmn.dolarapphometask.data.repository

import com.ivnvrmn.dolarapphometask.data.local.dao.CurrencyDao
import com.ivnvrmn.dolarapphometask.data.local.entity.CurrencyEntity
import com.ivnvrmn.dolarapphometask.data.mapper.toDomain
import com.ivnvrmn.dolarapphometask.data.remote.ExchangeRateApi
import com.ivnvrmn.dolarapphometask.domain.model.Currency
import com.ivnvrmn.dolarapphometask.domain.model.CurrencyCode
import com.ivnvrmn.dolarapphometask.domain.model.Ticker
import com.ivnvrmn.dolarapphometask.domain.repository.CurrencyRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.Locale
import javax.inject.Inject

class CurrencyRepositoryImpl @Inject constructor(
    private val dao: CurrencyDao,
    private val exchangeRateApi: ExchangeRateApi,
) : CurrencyRepository {

    private val fallbackCodes = listOf("MXN", "ARS", "COP", "BRL")

    override fun observeAllCurrencies(): Flow<List<Currency>> =
        dao.observeAllCurrencies().map { list -> list.map { it.toDomain() } }

    override fun observeSelectedCurrencies(): Flow<List<Currency>> =
        dao.observeSelectedCurrencies().map { list -> list.map { it.toDomain() } }

    override suspend fun getAllCurrenciesOnce(): List<Currency> {
        return dao.getAllOnce().map { it.toDomain() }
    }

    override suspend fun syncAvailableCurrencies() {
        val local = dao.getAllOnce()
        val localMap = local.associateBy { it.code }

        val remoteCodes: List<String> = try {
            exchangeRateApi.getAvailableCurrencies()
        } catch (e: Exception) {
            emptyList()
        }

        val finalCodes = remoteCodes.ifEmpty {
            fallbackCodes
        }

        val merged = finalCodes.map { code ->
            val existing = localMap[code]
            CurrencyEntity(
                code = code,
                isSelected = existing?.isSelected ?: false,
                lastAsk = existing?.lastAsk,
                lastBid = existing?.lastBid,
                lastUpdated = existing?.lastUpdated
            )
        }

        dao.upsertAll(merged)
    }

    override suspend fun setCurrencySelected(code: CurrencyCode, selected: Boolean) {
        dao.updateSelection(code.code, selected)
    }

    override suspend fun updateRatesFromTickers(tickers: List<Ticker>) {
        val local = dao.getAllOnce()
        val tickerByCode: Map<String, Ticker> = tickers.associateBy { ticker ->
            ticker.book
                .substringAfter("_")
                .uppercase(Locale.US)
        }

        val updated = local.map { entity ->
            val ticker = tickerByCode[entity.code]
            if (ticker != null) {
                entity.copy(
                    lastAsk = ticker.ask,
                    lastBid = ticker.bid,
                    lastUpdated = ticker.date
                )
            } else {
                entity
            }
        }

        dao.upsertAll(updated)
    }

    override suspend fun getSelectedCurrenciesOnce(): List<Currency> =
        observeSelectedCurrencies().first()

    override suspend fun getCurrencyByCode(code: CurrencyCode): Currency? {
        return dao.getByCode(code.code)?.toDomain()
    }

    override suspend fun updateSelectedCurrency(code: CurrencyCode) {
        dao.updateSelectedCurrency(code.code)
    }
}