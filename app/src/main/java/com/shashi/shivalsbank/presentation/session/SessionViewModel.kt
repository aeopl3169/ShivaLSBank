package com.shashi.shivalsbank.presentation.session

import androidx.lifecycle.ViewModel
import com.shashi.shivalsbank.core.session.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.StateFlow

/** Exposes the in-memory session to the application navigation host. */
@HiltViewModel
class SessionViewModel @Inject constructor(
    private val sessionManager: SessionManager
) : ViewModel() {
    val isAuthenticated: StateFlow<Boolean> = sessionManager.isAuthenticated

    fun clearSession() {
        sessionManager.clearSession()
    }
}

