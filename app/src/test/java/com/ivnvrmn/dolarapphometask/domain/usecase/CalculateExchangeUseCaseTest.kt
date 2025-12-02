package com.ivnvrmn.dolarapphometask.domain.usecase

import com.ivnvrmn.dolarapphometask.domain.model.ConversionDirection
import com.ivnvrmn.dolarapphometask.domain.model.CurrencyCode
import com.ivnvrmn.dolarapphometask.domain.model.ExchangeCalculationResult
import com.ivnvrmn.dolarapphometask.domain.model.RateSide
import com.ivnvrmn.dolarapphometask.domain.model.Currency
import com.ivnvrmn.dolarapphometask.domain.repository.CurrencyRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.math.BigDecimal

@OptIn(ExperimentalCoroutinesApi::class)
class CalculateExchangeUseCaseTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var currencyRepository: CurrencyRepository
    private lateinit var useCase: CalculateExchangeUseCase

    @Before
    fun setUp() {
        currencyRepository = mockk()
        useCase = CalculateExchangeUseCase(
            ioDispatcher = testDispatcher,
            currencyRepository = currencyRepository
        )
    }

    @Test
    fun `USDC_TO_CURRENCY uses bid rate and multiplies amount`() = runTest(testDispatcher) {
        // given
        val code = CurrencyCode("MXN")
        val amount = BigDecimal("10.00")
        val ask = BigDecimal("18.50")
        val bid = BigDecimal("18.40")

        val currency = mockk<Currency>()
        coEvery { currency.lastAsk } returns ask
        coEvery { currency.lastBid } returns bid
        coEvery { currencyRepository.getCurrencyByCode(code) } returns currency

        // when
        val result = useCase(
            currencyCode = code,
            amount = amount,
            direction = ConversionDirection.USDC_TO_CURRENCY
        )

        // then
        assertTrue(result.isSuccess)
        val value: ExchangeCalculationResult = result.getOrThrow()

        // USDC amount unchanged
        assertEquals(BigDecimal("10.00"), value.usdcAmount)
        // 10 * 18.40 = 184.00 (scale 2, HALF_UP)
        assertEquals(BigDecimal("184.00"), value.currencyAmount)
        // Rate and side
        assertEquals(bid, value.rate)
        assertEquals(RateSide.BID, value.rateSide)
    }

    @Test
    fun `CURRENCY_TO_USDC uses ask rate and divides amount`() = runTest(testDispatcher) {
        // given
        val code = CurrencyCode("MXN")
        val amount = BigDecimal("184.00")
        val ask = BigDecimal("18.50")
        val bid = BigDecimal("18.40")

        val currency = mockk<Currency>()
        coEvery { currency.lastAsk } returns ask
        coEvery { currency.lastBid } returns bid
        coEvery { currencyRepository.getCurrencyByCode(code) } returns currency

        // when
        val result = useCase(
            currencyCode = code,
            amount = amount,
            direction = ConversionDirection.CURRENCY_TO_USDC
        )

        // then
        assertTrue(result.isSuccess)
        val value: ExchangeCalculationResult = result.getOrThrow()

        // 184.00 / 18.50 = 9.945945... → scale 6, HALF_UP → 9.945946
        assertEquals(BigDecimal("9.945946"), value.usdcAmount)
        assertEquals(BigDecimal("184.00"), value.currencyAmount)
        assertEquals(ask, value.rate)
        assertEquals(RateSide.ASK, value.rateSide)
    }

    @Test
    fun `returns failure when currency not found`() = runTest(testDispatcher) {
        // given
        val code = CurrencyCode("MXN")
        coEvery { currencyRepository.getCurrencyByCode(code) } returns null

        // when
        val result = useCase(
            currencyCode = code,
            amount = BigDecimal("10.00"),
            direction = ConversionDirection.USDC_TO_CURRENCY
        )

        // then
        assertTrue(result.isFailure)
        val ex = result.exceptionOrNull()
        assertNotNull(ex)
        assertTrue(ex is IllegalStateException)
        assertTrue(ex!!.message!!.contains("Currency not found"))
    }

    @Test
    fun `returns failure when ask is missing`() = runTest(testDispatcher) {
        // given
        val code = CurrencyCode("MXN")
        val currency = mockk<Currency>()

        coEvery { currency.lastAsk } returns null
        coEvery { currency.lastBid } returns BigDecimal("18.40")
        coEvery { currencyRepository.getCurrencyByCode(code) } returns currency

        // when
        val result = useCase(
            currencyCode = code,
            amount = BigDecimal("10.00"),
            direction = ConversionDirection.CURRENCY_TO_USDC
        )

        // then
        assertTrue(result.isFailure)
        val ex = result.exceptionOrNull()
        assertNotNull(ex)
        assertTrue(ex is IllegalStateException)
        assertTrue(ex!!.message!!.contains("Ask not found"))
    }

    @Test
    fun `returns failure when bid is missing`() = runTest(testDispatcher) {
        // given
        val code = CurrencyCode("MXN")
        val currency = mockk<Currency>()

        coEvery { currency.lastAsk } returns BigDecimal("18.50")
        coEvery { currency.lastBid } returns null
        coEvery { currencyRepository.getCurrencyByCode(code) } returns currency

        // when
        val result = useCase(
            currencyCode = code,
            amount = BigDecimal("10.00"),
            direction = ConversionDirection.USDC_TO_CURRENCY
        )

        // then
        assertTrue(result.isFailure)
        val ex = result.exceptionOrNull()
        assertNotNull(ex)
        assertTrue(ex is IllegalStateException)
        assertTrue(ex!!.message!!.contains("Bid not found"))
    }
}