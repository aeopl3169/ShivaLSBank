package com.shashi.shivalsbank

import com.shashi.shivalsbank.core.session.SessionManager
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionManagerTest {
    @Test
    fun newSessionStartsUnauthenticated() {
        assertFalse(SessionManager().isAuthenticated.value)
    }

    @Test
    fun startingSessionUpdatesAuthenticationState() {
        val sessionManager = SessionManager()

        sessionManager.startSession()

        assertTrue(sessionManager.isAuthenticated.value)
    }

    @Test
    fun clearingSessionResetsAuthenticationState() {
        val sessionManager = SessionManager()
        sessionManager.startSession()

        sessionManager.clearSession()

        assertFalse(sessionManager.isAuthenticated.value)
    }
}

