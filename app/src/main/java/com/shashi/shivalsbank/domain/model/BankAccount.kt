package com.shashi.shivalsbank.domain.model

data class BankAccount(
    val accountId: String,
    val accountType: AccountType,
    val maskedAccountNumber: String,
    /** Balance is expressed in minor currency units (pence). */
    val availableBalancePence: Long
)

