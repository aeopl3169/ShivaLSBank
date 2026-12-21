package com.shashi.shivalsbank.domain.model

/** Identifies which required credential is missing. */
enum class CredentialField {
    USERNAME,
    PASSWORD
}

/** Result of a credential validation and authentication attempt. */
sealed interface LoginResult {
    data object Success : LoginResult

    data class ValidationFailure(
        val missingFields: Set<CredentialField>
    ) : LoginResult

    data object InvalidCredentials : LoginResult
}

