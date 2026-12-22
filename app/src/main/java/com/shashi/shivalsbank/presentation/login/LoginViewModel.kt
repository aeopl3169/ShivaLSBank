package com.shashi.shivalsbank.presentation.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shashi.shivalsbank.core.session.SessionManager
import com.shashi.shivalsbank.domain.model.CredentialField
import com.shashi.shivalsbank.domain.model.LoginResult
import com.shashi.shivalsbank.domain.usecase.LoginUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val sessionManager: SessionManager
) : ViewModel() {
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState = _uiState.asStateFlow()

    fun onUsernameChanged(username: String) {
        _uiState.update {
            it.copy(
                username = username,
                isUsernameRequiredError = false,
                hasInvalidCredentialsError = false
            )
        }
    }

    fun onPasswordChanged(password: String) {
        _uiState.update {
            it.copy(
                password = password,
                isPasswordRequiredError = false,
                hasInvalidCredentialsError = false
            )
        }
    }

    fun onPasswordVisibilityChanged() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun onLoginClick() {
        val currentState = _uiState.value
        viewModelScope.launch {
            when (val result = loginUseCase(currentState.username, currentState.password)) {
                LoginResult.Success -> {
                    sessionManager.startSession()
                    _uiState.update {
                        it.copy(
                            password = "",
                            isPasswordVisible = false,
                            isUsernameRequiredError = false,
                            isPasswordRequiredError = false,
                            hasInvalidCredentialsError = false
                        )
                    }
                }

                is LoginResult.ValidationFailure -> _uiState.update {
                    it.copy(
                        isUsernameRequiredError = CredentialField.USERNAME in result.missingFields,
                        isPasswordRequiredError = CredentialField.PASSWORD in result.missingFields,
                        hasInvalidCredentialsError = false
                    )
                }

                LoginResult.InvalidCredentials -> _uiState.update {
                    it.copy(
                        isUsernameRequiredError = false,
                        isPasswordRequiredError = false,
                        hasInvalidCredentialsError = true
                    )
                }
            }
        }
    }
}

