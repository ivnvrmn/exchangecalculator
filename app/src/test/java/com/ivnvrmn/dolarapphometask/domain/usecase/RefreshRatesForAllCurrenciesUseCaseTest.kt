package com.ivnvrmn.dolarapphometask.domain.usecase

import com.ivnvrmn.dolarapphometask.domain.model.Currency
import com.ivnvrmn.dolarapphometask.domain.model.CurrencyCode
import com.ivnvrmn.dolarapphometask.domain.model.Ticker
import com.ivnvrmn.dolarapphometask.domain.repository.CurrencyRepository
import com.ivnvrmn.dolarapphometask.domain.repository.ExchangeRateRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RefreshRatesForAllCurrenciesUseCaseTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var currencyRepository: CurrencyRepository
    private lateinit var exchangeRateRepository: ExchangeRateRepository
    private lateinit var useCase: RefreshRatesForAllCurrenciesUseCase

    @Before
    fun setUp() {
        currencyRepository = mockk(relaxed = true)
        exchangeRateRepository = mockk(relaxed = true)

        useCase = RefreshRatesForAllCurrenciesUseCase(
            ioDispatcher = testDispatcher,
            currencyRepository = currencyRepository,
            exchangeRateRepository = exchangeRateRepository
        )
    }

    @Test
    fun `when there are no currencies, it does nothing`() = runTest(testDispatcher) {
        // given
        coEvery { currencyRepository.getAllCurrenciesOnce() } returns emptyList()

        // when
        useCase()

        // then
        coVerify(exactly = 1) { currencyRepository.getAllCurrenciesOnce() }
        coVerify(exactly = 0) { exchangeRateRepository.fetchTickersForCurrencies(any()) }
        coVerify(exactly = 0) { currencyRepository.updateRatesFromTickers(any()) }
        confirmVerified(currencyRepository, exchangeRateRepository)
    }

    @Test
    fun `when currencies exist, it fetches tickers and updates rates`() = runTest(testDispatcher) {
        // given
        val mxnCode = CurrencyCode("MXN")
        val arsCode = CurrencyCode("ARS")

        val mxn = mockk<Currency> {
            coEvery { code } returns mxnCode
        }
        val ars = mockk<Currency> {
            coEvery { code } returns arsCode
        }

        val allCurrencies = listOf(mxn, ars)
        coEvery { currencyRepository.getAllCurrenciesOnce() } returns allCurrencies

        val ticker1 = mockk<Ticker>()
        val ticker2 = mockk<Ticker>()
        val tickers = listOf(ticker1, ticker2)

        coEvery {
            exchangeRateRepository.fetchTickersForCurrencies(listOf(mxnCode, arsCode))
        } returns tickers

        // when
        useCase()

        // then
        coVerify(exactly = 1) { currencyRepository.getAllCurrenciesOnce() }

        coVerify(exactly = 1) {
            exchangeRateRepository.fetchTickersForCurrencies(listOf(mxnCode, arsCode))
        }

        coVerify(exactly = 1) {
            currencyRepository.updateRatesFromTickers(tickers)
        }

        confirmVerified(currencyRepository, exchangeRateRepository)
    }

    @Test
    fun `when currencies exist and repository returns empty tickers, it still calls updateRatesFromTickers`() =
        runTest(testDispatcher) {
            // given
            val mxnCode = CurrencyCode("MXN")
            val mxn = mockk<Currency> {
                coEvery { code } returns mxnCode
            }

            coEvery { currencyRepository.getAllCurrenciesOnce() } returns listOf(mxn)
            coEvery {
                exchangeRateRepository.fetchTickersForCurrencies(listOf(mxnCode))
            } returns emptyList()

            // when
            useCase()

            // then
            coVerify(exactly = 1) { currencyRepository.getAllCurrenciesOnce() }

            coVerify(exactly = 1) {
                exchangeRateRepository.fetchTickersForCurrencies(listOf(mxnCode))
            }

            coVerify(exactly = 1) {
                currencyRepository.updateRatesFromTickers(emptyList())
            }

            confirmVerified(currencyRepository, exchangeRateRepository)
        }
}