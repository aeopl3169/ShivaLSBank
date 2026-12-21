package com.shashi.shivalsbank.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.shashi.shivalsbank.presentation.home.HomePlaceholder
import com.shashi.shivalsbank.presentation.login.LoginRoute

private object BankingDestination {
    const val LOGIN = "login"
    const val HOME = "home"
}

@Composable
fun BankingNavHost(
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = BankingDestination.LOGIN,
        modifier = modifier
    ) {
        composable(BankingDestination.LOGIN) {
            LoginRoute(
                onAuthenticated = {
                    navController.navigate(BankingDestination.HOME) {
                        popUpTo(BankingDestination.LOGIN) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }
        composable(BankingDestination.HOME) {
            HomePlaceholder()
        }
    }
}

