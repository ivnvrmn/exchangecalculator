package com.ivnvrmn.dolarapphometask.presentation.app

import androidx.compose.runtime.Composable
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ivnvrmn.dolarapphometask.presentation.exchangecalculator.ExchangeCalculatorRoute
import com.ivnvrmn.dolarapphometask.presentation.exchangecalculator.ExchangeCalculatorViewModel
import com.ivnvrmn.dolarapphometask.ui.theme.DolarAppTheme

@Composable
fun DolarAppRoot() {
    DolarAppTheme {
        val navController = rememberNavController()
        AppNavHost(navController)
    }
}

@Composable
private fun AppNavHost(
    navController: NavHostController
) {
    NavHost(navController = navController, startDestination = NavRoutes.EXCHANGE_CALCULATOR) {
        composable(NavRoutes.EXCHANGE_CALCULATOR) { backStackEntry ->
            val viewModel = hiltViewModel<ExchangeCalculatorViewModel>(backStackEntry)
            ExchangeCalculatorRoute(viewModel)
        }
    }
}