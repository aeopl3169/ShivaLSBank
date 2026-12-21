package com.shashi.shivalsbank.domain.repository

import com.shashi.shivalsbank.domain.model.AccountSummary
import com.shashi.shivalsbank.domain.model.BankingResult

interface BankingRepository {
    suspend fun getAccountSummary(): BankingResult<AccountSummary>
}

