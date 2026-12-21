package com.shashi.shivalsbank.domain.usecase

import com.shashi.shivalsbank.domain.model.CredentialField
import com.shashi.shivalsbank.domain.model.LoginResult
import com.shashi.shivalsbank.domain.repository.AuthRepository
import javax.inject.Inject

/** Validates required credentials before delegating authentication. */
class LoginUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(username: String, password: String): LoginResult {
        val missingFields = buildSet {
            if (username.isBlank()) add(CredentialField.USERNAME)
            if (password.isBlank()) add(CredentialField.PASSWORD)
        }

        if (missingFields.isNotEmpty()) {
            return LoginResult.ValidationFailure(missingFields)
        }

        return if (authRepository.authenticate(username, password)) {
            LoginResult.Success
        } else {
            LoginResult.InvalidCredentials
        }
    }
}

