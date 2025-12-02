package com.ivnvrmn.dolarapphometask.presentation.exchangecalculator

import com.ivnvrmn.dolarapphometask.domain.model.Currency
import com.ivnvrmn.dolarapphometask.domain.model.CurrencyCode

data class CurrencyUi(
    val code: String,
    val flagEmoji: String,
    val displayName: String,
)

enum class CalculatorFocusedField {
    USDC, CURRENCY
}

enum class ExchangeCalculatorScreenStatus {
    LOADING,
    CONTENT,
    ERROR,
}

data class ExchangeCalculatorState(
    val screenStatus: ExchangeCalculatorScreenStatus = ExchangeCalculatorScreenStatus.LOADING,
    val selectedCurrency: Currency? = null,
    val selectedCurrencyCode: CurrencyCode? = null,
    val usdcAmountText: String = "",
    val currencyAmountText: String = "",
    val isCurrencySheetVisible: Boolean = false,
    val isUsdOnTop: Boolean = true,
    val availableCurrencies: List<Currency> = emptyList(),
    val focusedField: CalculatorFocusedField = CalculatorFocusedField.USDC,
    val errorMessage: String? = null,
    val isRatesUpdating: Boolean = false,
    val hasLocalData: Boolean = false,
)

data class ExchangeCalculatorUiState(
    val rateText: String = "",
    val usdc: CurrencyUi? = null,
    val currency: CurrencyUi? = null,
    val usdcAmount: String = "",
    val currencyAmount: String = "",
    val isUsdOnTop: Boolean = true,
    val focusedField: CalculatorFocusedField = CalculatorFocusedField.USDC,
    val isCurrencySheetVisible: Boolean = false,
    val availableCurrencies: List<CurrencyUi> = emptyList(),
    val isRatesUpdating: Boolean = false,
)

sealed interface ExchangeCalculatorIntent {
    data class UsdcAmountChanged(val text: String) : ExchangeCalculatorIntent
    data class CurrencyAmountChanged(val text: String) : ExchangeCalculatorIntent

    data class SelectCurrency(val code: CurrencyCode) : ExchangeCalculatorIntent
    data object OpenCurrencyPicker : ExchangeCalculatorIntent
    data object CloseCurrencyPicker : ExchangeCalculatorIntent

    data object SwapCurrencies : ExchangeCalculatorIntent
    data object RefreshRates : ExchangeCalculatorIntent

    data class FocusUsdcField(val fromKeyboard: Boolean = true) : ExchangeCalculatorIntent
    data class FocusCurrencyField(val fromKeyboard: Boolean = true) : ExchangeCalculatorIntent

    data object RetryOnError : ExchangeCalculatorIntent
}

sealed interface UiEvent {
    data class ShowSnackbar(val message: String) : UiEvent
}
