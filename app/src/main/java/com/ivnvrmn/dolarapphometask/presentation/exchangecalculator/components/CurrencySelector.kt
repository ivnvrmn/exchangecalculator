package com.ivnvrmn.dolarapphometask.presentation.exchangecalculator.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ivnvrmn.dolarapphometask.presentation.exchangecalculator.CalculatorFocusedField
import com.ivnvrmn.dolarapphometask.presentation.exchangecalculator.ExchangeCalculatorUiState

@Composable
fun CurrencySelector(
    state: ExchangeCalculatorUiState,
    onUsdcAmountChange: (String) -> Unit,
    onCurrencyAmountChange: (String) -> Unit,
    onCurrencyRowClicked: () -> Unit,
    onSwapClicked: () -> Unit,
    onFocusedUSDField: () -> Unit,
    onFocusedCurrencyField: () -> Unit,
) {
    val topCardCurrency = if (state.isUsdOnTop) state.usdc else state.currency
    val bottomCardCurrency = if (state.isUsdOnTop) state.currency else state.usdc

    if (topCardCurrency == null || bottomCardCurrency == null) return

    val topAmount = if (state.isUsdOnTop) state.usdcAmount else state.currencyAmount
    val bottomAmount = if (state.isUsdOnTop) state.currencyAmount else state.usdcAmount

    val onTopAmountChange: (String) -> Unit =
        if (state.isUsdOnTop) onUsdcAmountChange else onCurrencyAmountChange
    val onBottomAmountChange: (String) -> Unit =
        if (state.isUsdOnTop) onCurrencyAmountChange else onUsdcAmountChange

    val topCardFocused =
        if (state.isUsdOnTop) state.focusedField == CalculatorFocusedField.USDC else state.focusedField == CalculatorFocusedField.CURRENCY
    val bottomCardFocused =
        if (state.isUsdOnTop) state.focusedField == CalculatorFocusedField.CURRENCY else state.focusedField == CalculatorFocusedField.USDC

    val topOnFocused = if (state.isUsdOnTop) onFocusedUSDField else onFocusedCurrencyField
    val bottomOnFocused = if (state.isUsdOnTop) onFocusedCurrencyField else onFocusedUSDField

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CurrencyAmountCard(
                currency = topCardCurrency,
                amount = topAmount,
                onAmountChange = onTopAmountChange,
                showDropdown = topCardCurrency != state.usdc,
                onCurrencyClick = {
                    if (topCardCurrency != state.usdc) {
                        onCurrencyRowClicked()
                    }
                },
                focused = topCardFocused,
                onFocused = topOnFocused,
                isUpdating = state.isRatesUpdating,
            )

            CurrencyAmountCard(
                currency = bottomCardCurrency,
                amount = bottomAmount,
                onAmountChange = onBottomAmountChange,
                showDropdown = bottomCardCurrency != state.usdc,
                onCurrencyClick = {
                    if (bottomCardCurrency != state.usdc) {
                        onCurrencyRowClicked()
                    }
                },
                focused = bottomCardFocused,
                onFocused = bottomOnFocused,
                isUpdating = state.isRatesUpdating,
            )
        }

        SwapArrow(onSwapClicked)
    }
}