package com.shashi.shivalsbank

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.shashi.shivalsbank.core.navigation.AuthenticatedGraph
import com.shashi.shivalsbank.core.navigation.BankingBottomNavigationBar
import com.shashi.shivalsbank.core.navigation.CardsDestination
import com.shashi.shivalsbank.core.navigation.HomeDestination
import com.shashi.shivalsbank.core.navigation.PaymentsDestination
import com.shashi.shivalsbank.core.navigation.ProfileDestination
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AuthenticatedNavigationTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun selectedTabFollowsBackStackAndBackReturnsToHome() {
        composeRule.setContent { NavigationTestHost() }

        composeRule.onNodeWithText("Home").assertIsSelected()
        composeRule.onNodeWithText("Payments").assertIsNotSelected()

        composeRule.onNodeWithText("Payments").performClick()
        composeRule.onNodeWithText("Payments").assertIsSelected()
        composeRule.onNodeWithText("Home").assertIsNotSelected()

        composeRule.onNodeWithText("Cards").performClick()
        composeRule.onNodeWithText("Cards").assertIsSelected()

        composeRule.activity.onBackPressedDispatcher.onBackPressed()
        composeRule.onNodeWithText("Home").assertIsSelected()
    }
}

@Composable
private fun NavigationTestHost() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()

    Column(Modifier.fillMaxSize()) {
        Box(Modifier.weight(1f)) {
            NavHost(
                navController = navController,
                startDestination = AuthenticatedGraph
            ) {
                navigation<AuthenticatedGraph>(startDestination = HomeDestination) {
                    composable<HomeDestination> { Text("Home destination") }
                    composable<PaymentsDestination> { Text("Payments destination") }
                    composable<CardsDestination> { Text("Cards destination") }
                    composable<ProfileDestination> { Text("Profile destination") }
                }
            }
        }
        BankingBottomNavigationBar(
            navController = navController,
            currentDestination = backStackEntry?.destination
        )
    }
}

