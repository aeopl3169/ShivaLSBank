package com.shashi.shivalsbank.data.repository

import com.shashi.shivalsbank.data.local.MockAccountDataSource
import com.shashi.shivalsbank.data.mapper.CustomerMapper
import com.shashi.shivalsbank.data.remote.api.CustomerApiService
import com.shashi.shivalsbank.domain.model.AccountSummary
import com.shashi.shivalsbank.domain.model.BankingError
import com.shashi.shivalsbank.domain.model.BankingResult
import com.shashi.shivalsbank.domain.repository.BankingRepository
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import java.io.InterruptedIOException
import javax.inject.Inject

class BankingRepositoryImpl @Inject constructor(
    private val customerApiService: CustomerApiService,
    private val accountDataSource: MockAccountDataSource
) : BankingRepository {
    override suspend fun getAccountSummary(): BankingResult<AccountSummary> {
        return try {
            val firstCustomer = customerApiService.getUsers().firstOrNull()
            if (firstCustomer == null) {
                BankingResult.Failure(BankingError.EmptyCustomerList)
            } else {
                BankingResult.Success(
                    AccountSummary(
                        customer = CustomerMapper.toDomain(firstCustomer),
                        accounts = accountDataSource.getAccounts()
                    )
                )
            }
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (_: InterruptedIOException) {
            BankingResult.Failure(BankingError.RequestTimeout)
        } catch (httpException: HttpException) {
            BankingResult.Failure(BankingError.HttpFailure(httpException.code()))
        } catch (_: SerializationException) {
            BankingResult.Failure(BankingError.InvalidResponse)
        } catch (_: IOException) {
            BankingResult.Failure(BankingError.NetworkUnavailable)
        } catch (_: Exception) {
            BankingResult.Failure(BankingError.UnexpectedFailure)
        }
    }
}

