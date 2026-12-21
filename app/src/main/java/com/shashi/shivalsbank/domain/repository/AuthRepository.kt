package com.shashi.shivalsbank.domain.repository

/** Provides credential authentication without depending on Android APIs. */
interface AuthRepository {
    suspend fun authenticate(username: String, password: String): Boolean
}

