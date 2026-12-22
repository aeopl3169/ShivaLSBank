package com.shashi.shivalsbank

import androidx.activity.ComponentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.shashi.shivalsbank.presentation.login.LoginScreen
import com.shashi.shivalsbank.presentation.login.LoginUiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LoginScreenTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun enteringCredentialsAndClickingLoginInvokesCallbacks() {
        var state by mutableStateOf(LoginUiState())
        var loginClickCount = 0

        composeRule.setContent {
            MaterialTheme {
                LoginScreen(
                    state = state,
                    onUsernameChanged = { state = state.copy(username = it) },
                    onPasswordChanged = { state = state.copy(password = it) },
                    onPasswordVisibilityChanged = {},
                    onLoginClick = { loginClickCount++ }
                )
            }
        }

        composeRule.onNodeWithText("Username").assertIsDisplayed().performTextInput("testuser")
        composeRule.onNodeWithText("Password").assertIsDisplayed().performTextInput("Password123")
        composeRule.onNodeWithText("Sign in").assertIsDisplayed().performClick()

        composeRule.runOnIdle {
            assertEquals("testuser", state.username)
            assertEquals("Password123", state.password)
            assertEquals(1, loginClickCount)
        }
    }

    @Test
    fun suppliedValidationAndRequestErrorsAreDisplayed() {
        composeRule.setContent {
            MaterialTheme {
                LoginScreen(
                    state = LoginUiState(
                        isUsernameRequiredError = true,
                        isPasswordRequiredError = true,
                        hasLoginRequestError = true
                    ),
                    onUsernameChanged = {},
                    onPasswordChanged = {},
                    onPasswordVisibilityChanged = {},
                    onLoginClick = {}
                )
            }
        }

        composeRule.onNodeWithText("Enter your username.").assertIsDisplayed()
        composeRule.onNodeWithText("Enter your password.").assertIsDisplayed()
        composeRule.onNodeWithText("Sign in is temporarily unavailable. Please try again.")
            .assertIsDisplayed()
    }
}
