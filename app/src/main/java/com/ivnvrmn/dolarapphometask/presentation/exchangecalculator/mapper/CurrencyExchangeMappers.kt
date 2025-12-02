package com.ivnvrmn.dolarapphometask.presentation.exchangecalculator.mapper

import com.ivnvrmn.dolarapphometask.domain.model.Currency
import com.ivnvrmn.dolarapphometask.presentation.exchangecalculator.CurrencyUi
import com.ivnvrmn.dolarapphometask.presentation.exchangecalculator.ExchangeCalculatorState
import com.ivnvrmn.dolarapphometask.presentation.exchangecalculator.ExchangeCalculatorUiState

private val usdcCurrency = CurrencyUi("USDc", "🇺🇸", "USDc")

fun Currency.toUi(): CurrencyUi =
    CurrencyUi(
        code = code.code,
        flagEmoji = when (code.code) {
            "USDc" -> "🇺🇸"
            "MXN"  -> "🇲🇽"
            "ARS"  -> "🇦🇷"
            "COP"  -> "🇨🇴"
            "BRL"  -> "🇧🇷"
            else   -> "🏳️"
        },
        displayName = code.code
    )

fun ExchangeCalculatorState.toUiState(): ExchangeCalculatorUiState {
    return ExchangeCalculatorUiState(
        rateText = buildRateText(requireNotNull(selectedCurrency)),
        usdc = usdcCurrency,
        currency = selectedCurrency.toUi(),
        usdcAmount = usdcAmountText,
        currencyAmount = currencyAmountText,
        isUsdOnTop = isUsdOnTop,
        focusedField = focusedField,
        isCurrencySheetVisible = isCurrencySheetVisible,
        availableCurrencies = availableCurrencies.map { it.toUi() },
        isRatesUpdating = isRatesUpdating,
    )
}


private fun buildRateText(selected: Currency): String {
    val code = selected.code.code
    val rate = selected.lastBid
    return "1 USDc = ${rate?.stripTrailingZeros()?.toPlainString()} $code"
}