package com.shashi.shivalsbank

import com.shashi.shivalsbank.core.session.SessionManager
import com.shashi.shivalsbank.domain.repository.AuthRepository
import com.shashi.shivalsbank.domain.usecase.LoginUseCase
import com.shashi.shivalsbank.presentation.login.LoginViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun successfulLoginStartsSession() = runTest(mainDispatcherRule.dispatcher) {
        val sessionManager = SessionManager()
        val viewModel = loginViewModel(sessionManager, authenticated = true)
        viewModel.onUsernameChanged("testuser")
        viewModel.onPasswordChanged("Password123")

        viewModel.onLoginClick()
        runCurrent()

        assertTrue(sessionManager.isAuthenticated.value)
    }

    @Test
    fun invalidLoginDoesNotStartSession() = runTest(mainDispatcherRule.dispatcher) {
        val sessionManager = SessionManager()
        val viewModel = loginViewModel(sessionManager, authenticated = false)
        viewModel.onUsernameChanged("testuser")
        viewModel.onPasswordChanged("wrong")

        viewModel.onLoginClick()
        runCurrent()

        assertFalse(sessionManager.isAuthenticated.value)
    }

    private fun loginViewModel(
        sessionManager: SessionManager,
        authenticated: Boolean
    ): LoginViewModel = LoginViewModel(
        loginUseCase = LoginUseCase(object : AuthRepository {
            override suspend fun authenticate(username: String, password: String): Boolean =
                authenticated
        }),
        sessionManager = sessionManager
    )
}

