package com.shashi.shivalsbank.data.repository

import com.shashi.shivalsbank.domain.repository.AuthRepository
import javax.inject.Inject

/** Local assessment credentials; no credentials are persisted or logged. */
class MockAuthRepositoryImpl @Inject constructor() : AuthRepository {
    override suspend fun authenticate(username: String, password: String): Boolean =
        username == MOCK_USERNAME && password == MOCK_PASSWORD

    private companion object {
        const val MOCK_USERNAME = "testuser"
        const val MOCK_PASSWORD = "Password123"
    }
}

