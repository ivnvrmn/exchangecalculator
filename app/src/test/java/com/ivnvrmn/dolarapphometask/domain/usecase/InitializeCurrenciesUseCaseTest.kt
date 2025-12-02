package com.ivnvrmn.dolarapphometask.domain.usecase

import com.ivnvrmn.dolarapphometask.domain.model.Currency
import com.ivnvrmn.dolarapphometask.domain.model.CurrencyCode
import com.ivnvrmn.dolarapphometask.domain.repository.CurrencyRepository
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
class InitializeCurrenciesUseCaseTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var currencyRepository: CurrencyRepository
    private lateinit var useCase: InitializeCurrenciesUseCase

    @Before
    fun setUp() {
        currencyRepository = mockk(relaxed = true)
        useCase = InitializeCurrenciesUseCase(
            ioDispatcher = testDispatcher,
            currencyRepository = currencyRepository
        )
    }

    @Test
    fun `when there are already selected currencies, it does nothing`() = runTest(testDispatcher) {
        // given
        val selectedCurrency = mockk<Currency> {
            // isSelected already true, but here it's enough that list is non-empty
        }
        coEvery { currencyRepository.getSelectedCurrenciesOnce() } returns listOf(selectedCurrency)

        // when
        useCase()

        // then
        coVerify(exactly = 1) { currencyRepository.getSelectedCurrenciesOnce() }
        coVerify(exactly = 0) { currencyRepository.syncAvailableCurrencies() }
        coVerify(exactly = 0) { currencyRepository.getAllCurrenciesOnce() }
        coVerify(exactly = 0) { currencyRepository.setCurrencySelected(any(), any()) }
        confirmVerified(currencyRepository)
    }

    @Test
    fun `when no selected currencies and all list is empty, it does not select anything`() = runTest(testDispatcher) {
        // given
        coEvery { currencyRepository.getSelectedCurrenciesOnce() } returns emptyList()
        coEvery { currencyRepository.getAllCurrenciesOnce() } returns emptyList()

        // when
        useCase()

        // then
        coVerify(exactly = 1) { currencyRepository.getSelectedCurrenciesOnce() }
        coVerify(exactly = 1) { currencyRepository.syncAvailableCurrencies() }
        coVerify(exactly = 1) { currencyRepository.getAllCurrenciesOnce() }
        coVerify(exactly = 0) { currencyRepository.setCurrencySelected(any(), any()) }
        confirmVerified(currencyRepository)
    }

    @Test
    fun `when no selected currencies but some are already marked selected in all, it does not override selection`() = runTest(testDispatcher) {
        // given
        coEvery { currencyRepository.getSelectedCurrenciesOnce() } returns emptyList()

        val mxn = mockk<Currency> {
            // this one is already selected
            coEvery { isSelected } returns true
            coEvery { code } returns CurrencyCode("MXN")
        }
        val ars = mockk<Currency> {
            coEvery { isSelected } returns false
            coEvery { code } returns CurrencyCode("ARS")
        }

        coEvery { currencyRepository.getAllCurrenciesOnce() } returns listOf(mxn, ars)

        // when
        useCase()

        // then
        coVerify(exactly = 1) { currencyRepository.getSelectedCurrenciesOnce() }
        coVerify(exactly = 1) { currencyRepository.syncAvailableCurrencies() }
        coVerify(exactly = 1) { currencyRepository.getAllCurrenciesOnce() }
        // should NOT change selection since one is already selected
        coVerify(exactly = 0) { currencyRepository.setCurrencySelected(any(), any()) }
        confirmVerified(currencyRepository)
    }

    @Test
    fun `when no selected currencies and none in all are selected, it selects the first`() = runTest(testDispatcher) {
        // given
        coEvery { currencyRepository.getSelectedCurrenciesOnce() } returns emptyList()

        val mxn = mockk<Currency> {
            coEvery { isSelected } returns false
            coEvery { code } returns CurrencyCode("MXN")
        }
        val ars = mockk<Currency> {
            coEvery { isSelected } returns false
            coEvery { code } returns CurrencyCode("ARS")
        }

        coEvery { currencyRepository.getAllCurrenciesOnce() } returns listOf(mxn, ars)

        // when
        useCase()

        // then
        coVerify(exactly = 1) { currencyRepository.getSelectedCurrenciesOnce() }
        coVerify(exactly = 1) { currencyRepository.syncAvailableCurrencies() }
        coVerify(exactly = 1) { currencyRepository.getAllCurrenciesOnce() }
        // must select the FIRST one from the list
        coVerify(exactly = 1) { currencyRepository.setCurrencySelected(CurrencyCode("MXN"), true) }

        confirmVerified(currencyRepository)
    }
}