package com.ivnvrmn.dolarapphometask.presentation.exchangecalculator

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.ivnvrmn.dolarapphometask.R
import com.ivnvrmn.dolarapphometask.presentation.exchangecalculator.components.CurrencySelector
import com.ivnvrmn.dolarapphometask.presentation.exchangecalculator.components.CurrencySelectorBottomSheet
import com.ivnvrmn.dolarapphometask.presentation.exchangecalculator.components.ShimmerIndicator
import com.ivnvrmn.dolarapphometask.ui.theme.GreenBrand

@Composable
fun ExchangeCalculatorScreen(
    state: ExchangeCalculatorUiState,
    onUsdcAmountChange: (String) -> Unit,
    onCurrencyAmountChange: (String) -> Unit,
    onSwapClicked: () -> Unit,
    onCurrencyRowClicked: () -> Unit,
    onCurrencySelected: (CurrencyUi) -> Unit,
    onDismissCurrencySheet: () -> Unit,
    onFocusedUSDField: () -> Unit,
    onFocusedCurrencyField: () -> Unit,
    contentPadding: PaddingValues,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .padding(horizontal = 24.dp)
    ) {
        Spacer(Modifier.height(32.dp))

        Text(
            text = stringResource(R.string.exchange_calculator_title),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )

        Spacer(Modifier.height(8.dp))

        if (state.isRatesUpdating) {
            ShimmerIndicator(heightDp = 19.dp)
        } else {
            Text(
                text = state.rateText,
                style = MaterialTheme.typography.bodyMedium,
                color = GreenBrand,
            )
        }

        Spacer(Modifier.height(24.dp))

        CurrencySelector(
            state = state,
            onUsdcAmountChange = onUsdcAmountChange,
            onCurrencyAmountChange = onCurrencyAmountChange,
            onCurrencyRowClicked = onCurrencyRowClicked,
            onSwapClicked = onSwapClicked,
            onFocusedUSDField = onFocusedUSDField,
            onFocusedCurrencyField = onFocusedCurrencyField,
        )
    }

    if (state.isCurrencySheetVisible) {
        CurrencySelectorBottomSheet(
            state = state,
            onDismissCurrencySheet = onDismissCurrencySheet,
            onCurrencySelected = onCurrencySelected
        )
    }
}