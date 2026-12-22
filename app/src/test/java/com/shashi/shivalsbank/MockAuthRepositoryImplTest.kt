package com.shashi.shivalsbank

import com.shashi.shivalsbank.data.repository.MockAuthRepositoryImpl
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MockAuthRepositoryImplTest {
    private val repository = MockAuthRepositoryImpl()

    @Test
    fun assessmentCredentialsAreAccepted() = runTest {
        assertTrue(repository.authenticate("testuser", "Password123"))
    }

    @Test
    fun incorrectUsernameOrPasswordIsRejected() = runTest {
        assertFalse(repository.authenticate("unknown", "Password123"))
        assertFalse(repository.authenticate("testuser", "incorrect"))
    }
}
