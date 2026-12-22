package com.shashi.shivalsbank.core.navigation

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.runtime.remember
import androidx.navigation.NavController
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import com.shashi.shivalsbank.R
import com.shashi.shivalsbank.presentation.cards.CardsScreen
import com.shashi.shivalsbank.presentation.home.HomeRoute
import com.shashi.shivalsbank.presentation.home.HomeViewModel
import com.shashi.shivalsbank.presentation.login.LoginRoute
import com.shashi.shivalsbank.presentation.payments.PaymentsScreen
import com.shashi.shivalsbank.presentation.profile.ProfileRoute

@Composable
fun BankingNavHost(
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val isAuthenticated = currentDestination
        ?.hierarchy
        ?.any { it.hasRoute<AuthenticatedGraph>() } == true

    Scaffold(
        modifier = modifier,
        bottomBar = {
            if (isAuthenticated) {
                BankingBottomNavigationBar(navController, currentDestination)
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = LoginDestination,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable<LoginDestination> {
                LoginRoute(
                    onAuthenticated = {
                        navController.navigate(AuthenticatedGraph) {
                            popUpTo<LoginDestination> { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }
            navigation<AuthenticatedGraph>(startDestination = HomeDestination) {
                composable<HomeDestination> { entry ->
                    val graphEntry = remember(entry) {
                        navController.getBackStackEntry<AuthenticatedGraph>()
                    }
                    val homeViewModel: HomeViewModel = hiltViewModel(graphEntry)
                    HomeRoute(viewModel = homeViewModel)
                }
                composable<PaymentsDestination> {
                    PaymentsScreen()
                }
                composable<CardsDestination> {
                    CardsScreen()
                }
                composable<ProfileDestination> { entry ->
                    val graphEntry = remember(entry) {
                        navController.getBackStackEntry<AuthenticatedGraph>()
                    }
                    val homeViewModel: HomeViewModel = hiltViewModel(graphEntry)
                    ProfileRoute(viewModel = homeViewModel)
                }
            }
        }
    }
}

@Composable
fun BankingBottomNavigationBar(
    navController: NavController,
    currentDestination: NavDestination?
) {
    val isAuthenticated = currentDestination
        ?.hierarchy
        ?.any { it.hasRoute<AuthenticatedGraph>() } == true
    if (!isAuthenticated) return

    val navy = colorResource(R.color.bank_navy)
    val gold = colorResource(R.color.bank_gold)
    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
        NavigationBarItem(
            selected = currentDestination.matches<HomeDestination>(),
            onClick = { navController.navigateToTab(HomeDestination) },
            icon = {
                Icon(
                    painter = painterResource(R.drawable.ic_nav_home),
                    contentDescription = null
                )
            },
            label = { Text(stringResource(R.string.navigation_home)) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = navy,
                selectedTextColor = navy,
                indicatorColor = gold,
                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )
        NavigationBarItem(
            selected = currentDestination.matches<PaymentsDestination>(),
            onClick = { navController.navigateToTab(PaymentsDestination) },
            icon = {
                Icon(
                    painter = painterResource(R.drawable.ic_nav_payments),
                    contentDescription = null
                )
            },
            label = { Text(stringResource(R.string.navigation_payments)) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = navy,
                selectedTextColor = navy,
                indicatorColor = gold
            )
        )
        NavigationBarItem(
            selected = currentDestination.matches<CardsDestination>(),
            onClick = { navController.navigateToTab(CardsDestination) },
            icon = {
                Icon(
                    painter = painterResource(R.drawable.ic_nav_cards),
                    contentDescription = null
                )
            },
            label = { Text(stringResource(R.string.navigation_cards)) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = navy,
                selectedTextColor = navy,
                indicatorColor = gold
            )
        )
        NavigationBarItem(
            selected = currentDestination.matches<ProfileDestination>(),
            onClick = { navController.navigateToTab(ProfileDestination) },
            icon = {
                Icon(
                    painter = painterResource(R.drawable.ic_nav_profile),
                    contentDescription = null
                )
            },
            label = { Text(stringResource(R.string.navigation_profile)) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = navy,
                selectedTextColor = navy,
                indicatorColor = gold
            )
        )
    }
}

private inline fun <reified T : Any> NavDestination?.matches(): Boolean =
    this?.hierarchy?.any { it.hasRoute<T>() } == true

/** Preserve each tab's saveable state while keeping Home as the back destination. */
private fun NavController.navigateToTab(route: Any) {
    navigate(route) {
        popUpTo<HomeDestination> { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

