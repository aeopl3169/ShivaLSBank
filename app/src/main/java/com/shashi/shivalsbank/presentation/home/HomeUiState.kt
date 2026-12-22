package com.shashi.shivalsbank.presentation.home

import com.shashi.shivalsbank.domain.model.AccountSummary
import com.shashi.shivalsbank.domain.model.BankingError

/** Screen states that avoid mixing initial loading, content, and initial failure. */
sealed interface HomeUiState {
    data object Loading : HomeUiState

    data class Content(
        val summary: AccountSummary,
        val isRefreshing: Boolean = false,
        val refreshError: BankingError? = null
    ) : HomeUiState

    data class Error(val error: BankingError) : HomeUiState
}

