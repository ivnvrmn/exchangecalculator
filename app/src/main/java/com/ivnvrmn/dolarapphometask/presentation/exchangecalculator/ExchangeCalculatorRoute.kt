package com.ivnvrmn.dolarapphometask.presentation.exchangecalculator

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ivnvrmn.dolarapphometask.domain.model.CurrencyCode
import com.ivnvrmn.dolarapphometask.presentation.exchangecalculator.components.ErrorScreen
import com.ivnvrmn.dolarapphometask.presentation.exchangecalculator.components.LoadingScreen
import com.ivnvrmn.dolarapphometask.presentation.exchangecalculator.mapper.toUiState

@Composable
fun ExchangeCalculatorRoute(
    viewModel: ExchangeCalculatorViewModel = hiltViewModel(),
) {
    val state = viewModel.state.collectAsStateWithLifecycle()
    val events = viewModel.events

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(true) {
        events.collect { event ->
            when (event) {
                is UiEvent.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(event.message)
                }
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.surface,
    ) { contentPadding ->
        when (state.value.screenStatus) {
            ExchangeCalculatorScreenStatus.LOADING -> {
                LoadingScreen(contentPadding)
            }

            ExchangeCalculatorScreenStatus.CONTENT -> {
                PullToRefreshBox(
                    isRefreshing = state.value.isRatesUpdating,
                    onRefresh = {
                        viewModel.handleIntent(ExchangeCalculatorIntent.RefreshRates)
                    },
                ) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        item {
                            ExchangeCalculatorScreen(
                                state = state.value.toUiState(),
                                onUsdcAmountChange = { newText ->
                                    viewModel.handleIntent(
                                        ExchangeCalculatorIntent.UsdcAmountChanged(newText)
                                    )
                                },
                                onCurrencyAmountChange = { newText ->
                                    viewModel.handleIntent(
                                        ExchangeCalculatorIntent.CurrencyAmountChanged(newText)
                                    )
                                },
                                onSwapClicked = {
                                    viewModel.handleIntent(ExchangeCalculatorIntent.SwapCurrencies)
                                },
                                onCurrencyRowClicked = {
                                    viewModel.handleIntent(ExchangeCalculatorIntent.OpenCurrencyPicker)
                                },
                                onCurrencySelected = { currencyUi ->
                                    viewModel.handleIntent(
                                        ExchangeCalculatorIntent.SelectCurrency(
                                            CurrencyCode(currencyUi.code)
                                        )
                                    )
                                },
                                onDismissCurrencySheet = {
                                    viewModel.handleIntent(ExchangeCalculatorIntent.CloseCurrencyPicker)
                                },
                                onFocusedUSDField = {
                                    viewModel.handleIntent(ExchangeCalculatorIntent.FocusUsdcField())
                                },
                                onFocusedCurrencyField = {
                                    viewModel.handleIntent(ExchangeCalculatorIntent.FocusCurrencyField())
                                },
                                contentPadding,
                            )
                        }
                    }
                }
            }

            ExchangeCalculatorScreenStatus.ERROR -> {
                ErrorScreen(state.value.errorMessage, contentPadding) {
                    viewModel.handleIntent(ExchangeCalculatorIntent.RetryOnError)
                }
            }
        }
    }
}