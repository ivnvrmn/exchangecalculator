package com.ivnvrmn.dolarapphometask.data.repository

import com.ivnvrmn.dolarapphometask.data.local.dao.CurrencyDao
import com.ivnvrmn.dolarapphometask.data.local.entity.CurrencyEntity
import com.ivnvrmn.dolarapphometask.data.remote.ExchangeRateApi
import com.ivnvrmn.dolarapphometask.domain.model.Currency
import com.ivnvrmn.dolarapphometask.domain.model.CurrencyCode
import com.ivnvrmn.dolarapphometask.domain.model.Ticker
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import java.math.BigDecimal
import java.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class CurrencyRepositoryImplTest {

    private val dao: CurrencyDao = mockk(relaxed = true)
    private val api: ExchangeRateApi = mockk(relaxed = true)

    private val repo = CurrencyRepositoryImpl(
        dao = dao,
        exchangeRateApi = api
    )

    @Test
    fun `syncAvailableCurrencies preserves local selection and rates when remote succeeds`() = runTest {
        // given local DB has MXN selected with some rates
        val localMxn = CurrencyEntity(
            code = "MXN",
            isSelected = true,
            lastAsk = BigDecimal("18.50"),
            lastBid = BigDecimal("18.40"),
            lastUpdated = Instant.parse("2025-10-21T09:44:18.000000000Z")
        )
        coEvery { dao.getAllOnce() } returns listOf(localMxn)

        // remote returns MXN + ARS
        coEvery { api.getAvailableCurrencies() } returns listOf("MXN", "ARS")

        val upsertSlot = slot<List<CurrencyEntity>>()
        coEvery { dao.upsertAll(capture(upsertSlot)) } returns Unit

        // when
        repo.syncAvailableCurrencies()

        // then
        coVerify(exactly = 1) { dao.getAllOnce() }
        coVerify(exactly = 1) { api.getAvailableCurrencies() }
        coVerify(exactly = 1) { dao.upsertAll(any()) }

        val merged = upsertSlot.captured
        assertEquals(2, merged.size)

        val mxn = merged.first { it.code == "MXN" }
        val ars = merged.first { it.code == "ARS" }

        // MXN should preserve selection and rates
        assertEquals(true, mxn.isSelected)
        assertEquals(BigDecimal("18.50"), mxn.lastAsk)
        assertEquals(BigDecimal("18.40"), mxn.lastBid)
        assertEquals(localMxn.lastUpdated, mxn.lastUpdated)

        // ARS is new: not selected, no rates
        assertEquals(false, ars.isSelected)
        assertEquals(null, ars.lastAsk)
        assertEquals(null, ars.lastBid)
        assertEquals(null, ars.lastUpdated)

        confirmVerified(dao, api)
    }

    @Test
    fun `syncAvailableCurrencies uses fallback codes when remote fails`() = runTest {
        // given
        coEvery { dao.getAllOnce() } returns emptyList()
        coEvery { api.getAvailableCurrencies() } throws RuntimeException("boom")

        val upsertSlot = slot<List<CurrencyEntity>>()
        coEvery { dao.upsertAll(capture(upsertSlot)) } returns Unit

        // when
        repo.syncAvailableCurrencies()

        // then
        coVerify(exactly = 1) { dao.getAllOnce() }
        coVerify(exactly = 1) { api.getAvailableCurrencies() }
        coVerify(exactly = 1) { dao.upsertAll(any()) }

        val merged = upsertSlot.captured
        // default fallbackCodes = [MXN, ARS, COP, BRL]
        val codes = merged.map { it.code }
        assertEquals(listOf("MXN", "ARS", "COP", "BRL"), codes)

        // none are selected, no rates
        merged.forEach { entity ->
            assertEquals(false, entity.isSelected)
            assertEquals(null, entity.lastAsk)
            assertEquals(null, entity.lastBid)
            assertEquals(null, entity.lastUpdated)
        }

        confirmVerified(dao, api)
    }

    @Test
    fun `updateRatesFromTickers updates matching currencies by code`() = runTest {
        // given local DB has MXN and COP
        val mxnEntity = CurrencyEntity(
            code = "MXN",
            isSelected = true,
            lastAsk = null,
            lastBid = null,
            lastUpdated = null
        )
        val copEntity = CurrencyEntity(
            code = "COP",
            isSelected = false,
            lastAsk = null,
            lastBid = null,
            lastUpdated = null
        )
        coEvery { dao.getAllOnce() } returns listOf(mxnEntity, copEntity)

        val now = Instant.parse("2025-10-21T09:44:18.000000000Z")

        // Tickers: usdc_mxn and usdc_cop
        val mxnTicker = Ticker(
            ask = BigDecimal("18.4105"),
            bid = BigDecimal("18.40697"),
            book = "usdc_mxn",
            date = now
        )
        val copTicker = Ticker(
            ask = BigDecimal("4200.00"),
            bid = BigDecimal("4150.00"),
            book = "usdc_cop",
            date = now
        )

        val upsertSlot = slot<List<CurrencyEntity>>()
        coEvery { dao.upsertAll(capture(upsertSlot)) } returns Unit

        // when
        repo.updateRatesFromTickers(listOf(mxnTicker, copTicker))

        // then
        coVerify(exactly = 1) { dao.getAllOnce() }
        coVerify(exactly = 1) { dao.upsertAll(any()) }

        val updated = upsertSlot.captured
        assertEquals(2, updated.size)

        val updatedMxn = updated.first { it.code == "MXN" }
        val updatedCop = updated.first { it.code == "COP" }

        // MXN updated with mxnTicker
        assertEquals(mxnTicker.ask, updatedMxn.lastAsk)
        assertEquals(mxnTicker.bid, updatedMxn.lastBid)
        assertEquals(mxnTicker.date, updatedMxn.lastUpdated)

        // COP updated with copTicker
        assertEquals(copTicker.ask, updatedCop.lastAsk)
        assertEquals(copTicker.bid, updatedCop.lastBid)
        assertEquals(copTicker.date, updatedCop.lastUpdated)

        confirmVerified(dao, api)
    }

    @Test
    fun `setCurrencySelected delegates to dao updateSelection`() = runTest {
        // when
        repo.setCurrencySelected(CurrencyCode("MXN"), true)

        // then
        coVerify(exactly = 1) { dao.updateSelection("MXN", true) }
        confirmVerified(dao, api)
    }

    @Test
    fun `updateSelectedCurrency delegates to dao updateSelectedCurrency`() = runTest {
        // when
        repo.updateSelectedCurrency(CurrencyCode("MXN"))

        // then
        coVerify(exactly = 1) { dao.updateSelectedCurrency("MXN") }
        confirmVerified(dao, api)
    }

    @Test
    fun `getSelectedCurrenciesOnce returns mapped domain currencies`() = runTest {
        // given
        val mxnEntity = CurrencyEntity(
            code = "MXN",
            isSelected = true,
            lastAsk = BigDecimal("18.4105"),
            lastBid = BigDecimal("18.40697"),
            lastUpdated = Instant.parse("2025-10-21T09:44:18.000000000Z")
        )
        coEvery { dao.observeSelectedCurrencies() } returns flowOf(listOf(mxnEntity))

        // when
        val result: List<Currency> = repo.getSelectedCurrenciesOnce()

        // then
        assertEquals(1, result.size)
        val mxn = result.first()
        assertEquals(CurrencyCode("MXN"), mxn.code)
        assertEquals(true, mxn.isSelected)
        assertEquals(BigDecimal("18.4105"), mxn.lastAsk)
        assertEquals(BigDecimal("18.40697"), mxn.lastBid)

        coVerify(exactly = 1) { dao.observeSelectedCurrencies() }
        confirmVerified(dao, api)
    }

    @Test
    fun `getCurrencyByCode returns mapped domain currency when found`() = runTest {
        // given
        val entity = CurrencyEntity(
            code = "MXN",
            isSelected = true,
            lastAsk = BigDecimal("18.4105"),
            lastBid = BigDecimal("18.40697"),
            lastUpdated = Instant.parse("2025-10-21T09:44:18.000000000Z")
        )
        coEvery { dao.getByCode("MXN") } returns entity

        // when
        val result = repo.getCurrencyByCode(CurrencyCode("MXN"))

        // then
        assertNotNull(result)
        assertEquals(CurrencyCode("MXN"), result!!.code)
        assertEquals(true, result.isSelected)
        assertEquals(BigDecimal("18.4105"), result.lastAsk)
        assertEquals(BigDecimal("18.40697"), result.lastBid)

        coVerify(exactly = 1) { dao.getByCode("MXN") }
        confirmVerified(dao, api)
    }

    @Test
    fun `getCurrencyByCode returns null when dao returns null`() = runTest {
        // given
        coEvery { dao.getByCode("MXN") } returns null

        // when
        val result = repo.getCurrencyByCode(CurrencyCode("MXN"))

        // then
        assertEquals(null, result)

        coVerify(exactly = 1) { dao.getByCode("MXN") }
        confirmVerified(dao, api)
    }
}