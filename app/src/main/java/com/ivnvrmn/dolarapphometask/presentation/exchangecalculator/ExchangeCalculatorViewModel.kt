package com.ivnvrmn.dolarapphometask.presentation.exchangecalculator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ivnvrmn.dolarapphometask.domain.model.ConversionDirection
import com.ivnvrmn.dolarapphometask.domain.model.Currency
import com.ivnvrmn.dolarapphometask.domain.usecase.CalculateExchangeUseCase
import com.ivnvrmn.dolarapphometask.domain.usecase.InitializeCurrenciesUseCase
import com.ivnvrmn.dolarapphometask.domain.usecase.ObserveAllCurrenciesUseCase
import com.ivnvrmn.dolarapphometask.domain.usecase.RefreshRatesForAllCurrenciesUseCase
import com.ivnvrmn.dolarapphometask.domain.usecase.SetCurrencySelectedUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ExchangeCalculatorViewModel @Inject constructor(
    private val calculateExchangeUseCase: CalculateExchangeUseCase,
    private val observeAllCurrenciesUseCase: ObserveAllCurrenciesUseCase,
    private val setCurrencySelectedUseCase: SetCurrencySelectedUseCase,
    private val initializeCurrenciesUseCase: InitializeCurrenciesUseCase,
    private val refreshRatesForAllCurrenciesUseCase: RefreshRatesForAllCurrenciesUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(ExchangeCalculatorState())
    val state = _state.asStateFlow()

    private val _events = MutableSharedFlow<UiEvent>()
    val events = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            observeAllCurrenciesUseCase().collect { currencies ->
                val hadLocalDataBefore = _state.value.hasLocalData
                handleCurrenciesUpdate(currencies)

                val hasLocalDataNow = _state.value.hasLocalData
                if (!hadLocalDataBefore && hasLocalDataNow) {
                    loadInitialData(hadLocalData = true)
                }
            }
        }
    }

    fun handleIntent(intent: ExchangeCalculatorIntent) {
        when (intent) {
            is ExchangeCalculatorIntent.SelectCurrency -> {
                viewModelScope.launch {
                    setCurrencySelectedUseCase(intent.code)
                    _state.update {
                        it.copy(
                            isCurrencySheetVisible = false
                        )
                    }
                }
            }

            is ExchangeCalculatorIntent.UsdcAmountChanged -> {
                _state.update { it.copy(usdcAmountText = intent.text) }
                recalcFromUsdc()
            }

            is ExchangeCalculatorIntent.CurrencyAmountChanged -> {
                _state.update { it.copy(currencyAmountText = intent.text) }
                recalcFromCurrency()
            }

            ExchangeCalculatorIntent.RefreshRates -> {
                viewModelScope.launch {
                    _state.update { it.copy(isRatesUpdating = true) }
                    runCatching { refreshRatesForAllCurrenciesUseCase() }
                        .onFailure { e ->
                            _events.emit(
                                UiEvent.ShowSnackbar(
                                    e.message
                                        ?: "Failed to update rates. Pull to retry"
                                )
                            )
                        }
                    _state.update { it.copy(isRatesUpdating = false) }
                }
            }

            ExchangeCalculatorIntent.OpenCurrencyPicker -> {
                viewModelScope.launch {
                    _state.update {
                        it.copy(isCurrencySheetVisible = true)
                    }
                }
            }

            ExchangeCalculatorIntent.CloseCurrencyPicker -> {
                _state.update {
                    it.copy(
                        isCurrencySheetVisible = false,
                    )
                }
            }

            ExchangeCalculatorIntent.SwapCurrencies -> {
                handleCurrenciesSwap()
            }

            is ExchangeCalculatorIntent.FocusCurrencyField -> {
                _state.update { it.copy(focusedField = CalculatorFocusedField.USDC) }
            }

            is ExchangeCalculatorIntent.FocusUsdcField -> {
                _state.update { it.copy(focusedField = CalculatorFocusedField.CURRENCY) }
            }

            ExchangeCalculatorIntent.RetryOnError -> {
                viewModelScope.launch {
                    loadInitialData()
                }
            }
        }
    }

    private suspend fun loadInitialData(hadLocalData: Boolean = _state.value.hasLocalData) {
        if (hadLocalData) {
            _state.update { it.copy(isRatesUpdating = true) }
        } else {
            _state.update { it.copy(screenStatus = ExchangeCalculatorScreenStatus.LOADING) }
        }

        val result = runCatching {
            initializeCurrenciesUseCase()
            refreshRatesForAllCurrenciesUseCase()
        }

        result
            .onSuccess {
                if (hadLocalData) {
                    _state.update { it.copy(isRatesUpdating = false) }
                }
            }
            .onFailure { throwable ->
                if (hadLocalData) {
                    _state.update { it.copy(isRatesUpdating = false) }
                }
                if (!_state.value.hasLocalData) {
                    _state.update {
                        it.copy(
                            screenStatus = ExchangeCalculatorScreenStatus.ERROR,
                            errorMessage = throwable.message
                        )
                    }
                } else {
                    _events.emit(
                        UiEvent.ShowSnackbar(
                            throwable.message
                                ?: "Failed to update rates. Pull to retry."
                        )
                    )
                }
            }

    }

    private fun handleCurrenciesUpdate(currencies: List<Currency>) {
        if (currencies.isEmpty()) {
            _state.update { it.copy(hasLocalData = false) }
            return
        }

        val selectedCurrency = currencies.firstOrNull { it.isSelected }
        if (selectedCurrency == null) {
            _state.update { it.copy(hasLocalData = false) }
            return
        }

        val selectedCode = selectedCurrency.code

        if (selectedCurrency.lastAsk == null || selectedCurrency.lastBid == null) {
            return
        } else {
            _state.update { old ->
                old.copy(
                    screenStatus = ExchangeCalculatorScreenStatus.CONTENT,
                    selectedCurrency = selectedCurrency,
                    selectedCurrencyCode = selectedCode,
                    availableCurrencies = currencies,
                    hasLocalData = true,
                )
            }

            recalcAfterSelectedCurrencyUpdate()
        }
    }

    private fun recalcAfterSelectedCurrencyUpdate() {
        if (_state.value.usdcAmountText.isNotBlank()) {
            recalcFromUsdc()
        } else if (_state.value.currencyAmountText.isNotBlank()) {
            recalcFromCurrency()
        }
    }

    private fun recalcFromUsdc() {
        val code = state.value.selectedCurrencyCode ?: return
        val text = state.value.usdcAmountText
        val amount = text.toBigDecimalOrNull() ?: run {
            _state.update { it.copy(currencyAmountText = "") }
            return
        }

        viewModelScope.launch {
            val result = calculateExchangeUseCase(
                currencyCode = code,
                amount = amount,
                direction = ConversionDirection.USDC_TO_CURRENCY
            )
            result.onSuccess { calc ->
                _state.update {
                    it.copy(
                        usdcAmountText = calc.usdcAmount.stripTrailingZeros().toPlainString(),
                        currencyAmountText = calc.currencyAmount.stripTrailingZeros()
                            .toPlainString(),
                    )
                }
            }.onFailure { e ->
                _state.update { it.copy(screenStatus = ExchangeCalculatorScreenStatus.ERROR) }
            }
        }
    }

    private fun recalcFromCurrency() {
        val code = state.value.selectedCurrencyCode ?: return
        val text = state.value.currencyAmountText
        val amount = text.toBigDecimalOrNull() ?: run {
            _state.update { it.copy(usdcAmountText = "") }
            return
        }

        viewModelScope.launch {
            val result = calculateExchangeUseCase(
                currencyCode = code,
                amount = amount,
                direction = ConversionDirection.CURRENCY_TO_USDC
            )
            result.onSuccess { calc ->
                _state.update {
                    it.copy(
                        usdcAmountText = calc.usdcAmount.stripTrailingZeros().toPlainString(),
                        currencyAmountText = calc.currencyAmount.stripTrailingZeros()
                            .toPlainString(),
                    )
                }
            }.onFailure { e ->
                _state.update { it.copy(screenStatus = ExchangeCalculatorScreenStatus.ERROR) }
            }
        }
    }

    private fun handleCurrenciesSwap() {
        _state.update { oldState ->
            val newIsUsdOnTop = !oldState.isUsdOnTop

            val newUsdcAmount = oldState.usdcAmountText
            val newCurrencyAmount = oldState.currencyAmountText

            val newFocusedField = when (oldState.focusedField) {
                CalculatorFocusedField.USDC -> CalculatorFocusedField.CURRENCY
                CalculatorFocusedField.CURRENCY -> CalculatorFocusedField.USDC
            }

            oldState.copy(
                isUsdOnTop = newIsUsdOnTop,
                usdcAmountText = newUsdcAmount,
                currencyAmountText = newCurrencyAmount,
                focusedField = newFocusedField
            )
        }
    }
}