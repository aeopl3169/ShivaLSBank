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
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val sessionManager: SessionManager
) : ViewModel() {
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState = _uiState.asStateFlow()

    fun onUsernameChanged(username: String) {
        if (_uiState.value.isSubmitting) return
        _uiState.update {
            it.copy(
                username = username,
                isUsernameRequiredError = false,
                hasInvalidCredentialsError = false
            )
        }
    }

    fun onPasswordChanged(password: String) {
        if (_uiState.value.isSubmitting) return
        _uiState.update {
            it.copy(
                password = password,
                isPasswordRequiredError = false,
                hasInvalidCredentialsError = false
            )
        }
    }

    fun onPasswordVisibilityChanged() {
        if (_uiState.value.isSubmitting) return
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun onLoginClick() {
        if (_uiState.value.isSubmitting) return
        val currentState = _uiState.value
        _uiState.update { it.copy(isSubmitting = true, hasLoginRequestError = false) }
        viewModelScope.launch {
            try {
                when (val result = loginUseCase(currentState.username, currentState.password)) {
                    LoginResult.Success -> {
                        sessionManager.startSession()
                        _uiState.update {
                            it.copy(
                                password = "",
                                isPasswordVisible = false,
                                isSubmitting = false,
                                isUsernameRequiredError = false,
                                isPasswordRequiredError = false,
                                hasInvalidCredentialsError = false,
                                hasLoginRequestError = false
                            )
                        }
                    }

                    is LoginResult.ValidationFailure -> _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            isUsernameRequiredError = CredentialField.USERNAME in result.missingFields,
                            isPasswordRequiredError = CredentialField.PASSWORD in result.missingFields,
                            hasInvalidCredentialsError = false,
                            hasLoginRequestError = false
                        )
                    }

                    LoginResult.InvalidCredentials -> _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            isUsernameRequiredError = false,
                            isPasswordRequiredError = false,
                            hasInvalidCredentialsError = true,
                            hasLoginRequestError = false
                        )
                    }
                }
            } catch (cancellation: CancellationException) {
                _uiState.update { it.copy(isSubmitting = false) }
                throw cancellation
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(isSubmitting = false, hasLoginRequestError = true)
                }
            }
        }
    }
}

