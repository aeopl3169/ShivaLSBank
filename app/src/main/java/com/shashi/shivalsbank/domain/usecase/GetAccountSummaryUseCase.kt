package com.shashi.shivalsbank.domain.usecase

import com.shashi.shivalsbank.domain.model.AccountSummary
import com.shashi.shivalsbank.domain.model.BankingResult
import com.shashi.shivalsbank.domain.repository.BankingRepository
import javax.inject.Inject

class GetAccountSummaryUseCase @Inject constructor(
    private val bankingRepository: BankingRepository
) {
    suspend operator fun invoke(): BankingResult<AccountSummary> =
        bankingRepository.getAccountSummary()
}

