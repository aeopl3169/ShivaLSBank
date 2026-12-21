package com.shashi.shivalsbank.domain.model

data class AccountSummary(
    val customer: Customer,
    val accounts: List<BankAccount>
)

