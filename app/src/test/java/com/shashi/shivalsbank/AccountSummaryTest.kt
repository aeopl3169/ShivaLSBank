package com.shashi.shivalsbank

import com.shashi.shivalsbank.domain.model.AccountSummary
import com.shashi.shivalsbank.domain.model.AccountType
import com.shashi.shivalsbank.domain.model.BankAccount
import com.shashi.shivalsbank.domain.model.Customer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AccountSummaryTest {
    private val currentAccount = BankAccount(
        accountId = "current-1234",
        accountType = AccountType.CURRENT_ACCOUNT,
        maskedAccountNumber = "**** 1234",
        availableBalancePence = 525_000L
    )
    private val summary = AccountSummary(
        customer = Customer(
            id = 1,
            name = "Jordan Taylor",
            username = "jtaylor",
            email = "jordan@example.test"
        ),
        accounts = listOf(currentAccount)
    )

    @Test
    fun accountByIdReturnsMatchingAccount() {
        assertEquals(currentAccount, summary.accountById("current-1234"))
    }

    @Test
    fun accountByIdReturnsNullForUnknownId() {
        assertNull(summary.accountById("missing-account"))
    }
}

