package com.shashi.shivalsbank.core.session

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Keeps mock sign-in state in memory only; a process restart creates a signed-out session. */
@Singleton
class SessionManager @Inject constructor() {
    private val _isAuthenticated = MutableStateFlow(false)
    val isAuthenticated = _isAuthenticated.asStateFlow()

    fun startSession() {
        _isAuthenticated.value = true
    }

    fun clearSession() {
        _isAuthenticated.value = false
    }
}

