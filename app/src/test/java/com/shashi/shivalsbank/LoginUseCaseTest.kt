package com.shashi.shivalsbank

import com.shashi.shivalsbank.domain.model.CredentialField
import com.shashi.shivalsbank.domain.model.LoginResult
import com.shashi.shivalsbank.domain.repository.AuthRepository
import com.shashi.shivalsbank.domain.usecase.LoginUseCase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class LoginUseCaseTest {
    @Test
    fun emptyUsernameReturnsValidationFailureWithoutCallingRepository() = runTest {
        val repository = FakeAuthRepository()

        val result = LoginUseCase(repository)(username = "", password = "Password123")

        assertEquals(
            LoginResult.ValidationFailure(setOf(CredentialField.USERNAME)),
            result
        )
        assertEquals(0, repository.invocationCount)
    }

    @Test
    fun emptyPasswordReturnsValidationFailureWithoutCallingRepository() = runTest {
        val repository = FakeAuthRepository()

        val result = LoginUseCase(repository)(username = "testuser", password = "")

        assertEquals(
            LoginResult.ValidationFailure(setOf(CredentialField.PASSWORD)),
            result
        )
        assertEquals(0, repository.invocationCount)
    }

    @Test
    fun validCredentialsReturnSuccess() = runTest {
        val repository = FakeAuthRepository(authenticated = true)

        val result = LoginUseCase(repository)(username = "testuser", password = "Password123")

        assertEquals(LoginResult.Success, result)
        assertEquals(1, repository.invocationCount)
    }

    @Test
    fun invalidCredentialsReturnInvalidCredentials() = runTest {
        val repository = FakeAuthRepository(authenticated = false)

        val result = LoginUseCase(repository)(username = "testuser", password = "wrong")

        assertEquals(LoginResult.InvalidCredentials, result)
        assertEquals(1, repository.invocationCount)
    }

    @Test
    fun whitespaceOnlyUsernameReturnsValidationFailureWithoutCallingRepository() = runTest {
        val repository = FakeAuthRepository()

        val result = LoginUseCase(repository)(username = " \t ", password = "Password123")

        assertEquals(
            LoginResult.ValidationFailure(setOf(CredentialField.USERNAME)),
            result
        )
        assertEquals(0, repository.invocationCount)
    }

    private class FakeAuthRepository(
        private val authenticated: Boolean = false
    ) : AuthRepository {
        var invocationCount: Int = 0
            private set

        override suspend fun authenticate(username: String, password: String): Boolean {
            invocationCount += 1
            return authenticated
        }
    }
}

