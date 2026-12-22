package com.shashi.shivalsbank.presentation.login

/** Immutable state rendered by the login screen. */
data class LoginUiState(
    val username: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val isSubmitting: Boolean = false,
    val isUsernameRequiredError: Boolean = false,
    val isPasswordRequiredError: Boolean = false,
    val hasInvalidCredentialsError: Boolean = false,
    val hasLoginRequestError: Boolean = false
)

