package com.shashi.shivalsbank.domain.model

/** Safe, typed failures that can be handled without exposing transport exceptions. */
sealed interface BankingError {
    data object NetworkUnavailable : BankingError
    data object RequestTimeout : BankingError
    data class HttpFailure(val statusCode: Int) : BankingError
    data object InvalidResponse : BankingError
    data object EmptyCustomerList : BankingError
    data object UnexpectedFailure : BankingError
}

sealed interface BankingResult<out T> {
    data class Success<T>(val value: T) : BankingResult<T>
    data class Failure(val error: BankingError) : BankingResult<Nothing>
}

