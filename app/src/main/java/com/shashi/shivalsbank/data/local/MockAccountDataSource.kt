package com.shashi.shivalsbank.data.local

import com.shashi.shivalsbank.domain.model.AccountType
import com.shashi.shivalsbank.domain.model.BankAccount
import javax.inject.Inject

/** Supplies assessment account data locally, independently of the customer API. */
class MockAccountDataSource @Inject constructor() {
    fun getAccounts(): List<BankAccount> = listOf(
        BankAccount(
            accountId = "mock-current-account-1234",
            accountType = AccountType.CURRENT_ACCOUNT,
            maskedAccountNumber = "**** 1234",
            availableBalancePence = 525_000L
        ),
        BankAccount(
            accountId = "mock-savings-account-5678",
            accountType = AccountType.SAVINGS_ACCOUNT,
            maskedAccountNumber = "**** 5678",
            availableBalancePence = 1_275_000L
        ),
        BankAccount(
            accountId = "mock-credit-card-9012",
            accountType = AccountType.CREDIT_CARD,
            maskedAccountNumber = "**** 9012",
            availableBalancePence = 120_000L
        )
    )
}

