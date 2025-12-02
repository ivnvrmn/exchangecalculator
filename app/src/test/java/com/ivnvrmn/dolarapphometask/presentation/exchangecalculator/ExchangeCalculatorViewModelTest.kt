package com.ivnvrmn.dolarapphometask.presentation.exchangecalculator

import app.cash.turbine.test
import com.ivnvrmn.dolarapphometask.domain.model.*
import com.ivnvrmn.dolarapphometask.domain.usecase.CalculateExchangeUseCase
import com.ivnvrmn.dolarapphometask.domain.usecase.InitializeCurrenciesUseCase
import com.ivnvrmn.dolarapphometask.domain.usecase.ObserveAllCurrenciesUseCase
import com.ivnvrmn.dolarapphometask.domain.usecase.RefreshRatesForAllCurrenciesUseCase
import com.ivnvrmn.dolarapphometask.domain.usecase.SetCurrencySelectedUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ExchangeCalculatorViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val testDispatcher = StandardTestDispatcher()
    private val testScope = TestScope(testDispatcher)

    private lateinit var calculateExchange: CalculateExchangeUseCase
    private lateinit var observeAllCurrencies: ObserveAllCurrenciesUseCase
    private lateinit var setCurrencySelectedUseCase: SetCurrencySelectedUseCase
    private lateinit var initializeCurrenciesUseCase: InitializeCurrenciesUseCase
    private lateinit var refreshRatesForAllCurrenciesUseCase: RefreshRatesForAllCurrenciesUseCase

    private lateinit var currenciesFlow: MutableSharedFlow<List<Currency>>

    @Before
    fun setUp() {
        calculateExchange = mockk()
        observeAllCurrencies = mockk()
        setCurrencySelectedUseCase = mockk(relaxed = true)
        initializeCurrenciesUseCase = mockk(relaxed = true)
        refreshRatesForAllCurrenciesUseCase = mockk(relaxed = true)

        currenciesFlow = MutableSharedFlow()
        every { observeAllCurrencies() } returns currenciesFlow
    }

    private fun createViewModel(): ExchangeCalculatorViewModel {
        // use positional args to avoid mismatch with parameter names
        return ExchangeCalculatorViewModel(
            calculateExchange,
            observeAllCurrencies,
            setCurrencySelectedUseCase,
            initializeCurrenciesUseCase,
            refreshRatesForAllCurrenciesUseCase
        )
    }

    @Test
    fun `when currencies with selected and valid rates arrive, state becomes CONTENT and triggers background refresh`() =
        testScope.runTest {
            // given
            coEvery { initializeCurrenciesUseCase() } returns Unit
            coEvery { refreshRatesForAllCurrenciesUseCase() } returns Unit

            val vm = createViewModel()

            val mxn = mockk<Currency> {
                every { isSelected } returns true
                every { code } returns CurrencyCode("MXN")
                every { lastAsk } returns "18.50".toBigDecimal()
                every { lastBid } returns "18.40".toBigDecimal()
            }

            // when: emit currencies from observeAllCurrencies
            currenciesFlow.emit(listOf(mxn))
            advanceUntilIdle()

            // then: state reflects content
            val state = vm.state.value
            assertEquals(ExchangeCalculatorScreenStatus.CONTENT, state.screenStatus)
            assertTrue(state.hasLocalData)
            assertEquals(CurrencyCode("MXN"), state.selectedCurrencyCode)
            assertEquals(listOf(mxn), state.availableCurrencies)

            // and background refresh was triggered once after first data
            coVerify(exactly = 1) { initializeCurrenciesUseCase() }
            coVerify(exactly = 1) { refreshRatesForAllCurrenciesUseCase() }
        }

    @Test
    fun `RefreshRates intent toggles loading and calls use case`() = testScope.runTest {
        // given: no special behavior on init, we only care about the intent
        coEvery { initializeCurrenciesUseCase() } returns Unit
        coEvery { refreshRatesForAllCurrenciesUseCase() } returns Unit

        val vm = createViewModel()
        advanceUntilIdle()

        // when
        vm.handleIntent(ExchangeCalculatorIntent.RefreshRates)
        advanceUntilIdle()

        // then
        val state = vm.state.value
        // should end not loading
        assertEquals(false, state.isRatesUpdating)
        // use case called exactly once from the intent
        coVerify(exactly = 1) { refreshRatesForAllCurrenciesUseCase() }
    }

    @Test
    fun `RefreshRates failure emits snackbar`() = testScope.runTest {
        // given: refresh from intent fails
        coEvery { initializeCurrenciesUseCase() } returns Unit
        coEvery { refreshRatesForAllCurrenciesUseCase() } throws RuntimeException("update failed")

        val vm = createViewModel()
        advanceUntilIdle()

        // collect events
        val eventsJob = launch {
            vm.events.test {
                // when
                vm.handleIntent(ExchangeCalculatorIntent.RefreshRates)
                advanceUntilIdle()

                // then
                val event = awaitItem()
                assertTrue(event is UiEvent.ShowSnackbar)
                assertTrue((event as UiEvent.ShowSnackbar).message.contains("update failed"))
                cancelAndIgnoreRemainingEvents()
            }
        }

        advanceUntilIdle()
        eventsJob.join()
    }

    @Test
    fun `UsdcAmountChanged triggers calculation and updates amounts`() = testScope.runTest {
        // given
        coEvery { initializeCurrenciesUseCase() } returns Unit
        coEvery { refreshRatesForAllCurrenciesUseCase() } returns Unit

        val vm = createViewModel()

        val mxn = mockk<Currency> {
            every { isSelected } returns true
            every { code } returns CurrencyCode("MXN")
            every { lastAsk } returns "18.50".toBigDecimal()
            every { lastBid } returns "18.40".toBigDecimal()
        }
        currenciesFlow.emit(listOf(mxn))
        advanceUntilIdle()

        val result = ExchangeCalculationResult(
            usdcAmount = "10.00".toBigDecimal(),
            currencyAmount = "184.00".toBigDecimal(),
            rate = "18.40".toBigDecimal(),
            rateSide = RateSide.BID
        )
        coEvery {
            calculateExchange(
                currencyCode = CurrencyCode("MXN"),
                amount = "10".toBigDecimal(),
                direction = ConversionDirection.USDC_TO_CURRENCY
            )
        } returns Result.success(result)

        // when
        vm.handleIntent(ExchangeCalculatorIntent.UsdcAmountChanged("10"))
        advanceUntilIdle()

        // then
        val state = vm.state.value
        assertEquals("10", state.usdcAmountText)
        assertEquals("184", state.currencyAmountText)
    }

    @Test
    fun `SwapCurrencies flips isUsdOnTop and focusedField`() = testScope.runTest {
        // given
        coEvery { initializeCurrenciesUseCase() } returns Unit
        coEvery { refreshRatesForAllCurrenciesUseCase() } returns Unit

        val vm = createViewModel()
        advanceUntilIdle()

        val initialIsUsdOnTop = vm.state.value.isUsdOnTop
        val initialFocused = vm.state.value.focusedField

        // when
        vm.handleIntent(ExchangeCalculatorIntent.SwapCurrencies)
        advanceUntilIdle()

        // then
        val state = vm.state.value
        assertEquals(!initialIsUsdOnTop, state.isUsdOnTop)
        val expectedFocused = when (initialFocused) {
            CalculatorFocusedField.USDC -> CalculatorFocusedField.CURRENCY
            CalculatorFocusedField.CURRENCY -> CalculatorFocusedField.USDC
        }
        assertEquals(expectedFocused, state.focusedField)
    }
}