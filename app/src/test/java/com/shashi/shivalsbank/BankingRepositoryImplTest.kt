package com.shashi.shivalsbank

import com.shashi.shivalsbank.data.local.MockAccountDataSource
import com.shashi.shivalsbank.data.remote.api.CustomerApiService
import com.shashi.shivalsbank.data.remote.dto.CustomerDto
import com.shashi.shivalsbank.data.repository.BankingRepositoryImpl
import com.shashi.shivalsbank.domain.model.AccountSummary
import com.shashi.shivalsbank.domain.model.BankingError
import com.shashi.shivalsbank.domain.model.BankingResult
import com.shashi.shivalsbank.domain.model.Customer
import io.mockk.coEvery
import io.mockk.mockk
import java.io.IOException
import java.net.SocketTimeoutException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class BankingRepositoryImplTest {
    private val accountDataSource = MockAccountDataSource()

    @Test
    fun successfulApiResponseReturnsCustomerAndMockAccounts() = runTest {
        val firstUser = customerDto(id = 1, name = "Ada Customer")
        val api = mockk<CustomerApiService>()
        coEvery { api.getUsers() } returns listOf(firstUser)

        val result = repository(api).getAccountSummary()

        assertEquals(
            BankingResult.Success(
                AccountSummary(
                    customer = Customer(
                        id = 1,
                        name = "Ada Customer",
                        username = "ada",
                        email = "ada@example.test"
                    ),
                    accounts = accountDataSource.getAccounts()
                )
            ),
            result
        )
    }

    @Test
    fun firstCustomerIsSelectedWhenApiReturnsMultipleUsers() = runTest {
        val api = mockk<CustomerApiService>()
        coEvery { api.getUsers() } returns listOf(
            customerDto(id = 7, name = "First Customer"),
            customerDto(id = 8, name = "Second Customer")
        )

        val result = repository(api).getAccountSummary()

        val summary = (result as BankingResult.Success).value
        assertEquals(7, summary.customer.id)
        assertEquals("First Customer", summary.customer.name)
    }

    @Test
    fun emptyApiResponseReturnsEmptyCustomerListError() = runTest {
        val api = mockk<CustomerApiService>()
        coEvery { api.getUsers() } returns emptyList()

        assertEquals(
            BankingResult.Failure(BankingError.EmptyCustomerList),
            repository(api).getAccountSummary()
        )
    }

    @Test
    fun networkFailureReturnsNetworkUnavailableError() = runTest {
        val api = mockk<CustomerApiService>()
        coEvery { api.getUsers() } throws IOException("offline")

        assertEquals(
            BankingResult.Failure(BankingError.NetworkUnavailable),
            repository(api).getAccountSummary()
        )
    }

    @Test
    fun requestTimeoutReturnsTimeoutError() = runTest {
        val api = mockk<CustomerApiService>()
        coEvery { api.getUsers() } throws SocketTimeoutException()

        assertEquals(
            BankingResult.Failure(BankingError.RequestTimeout),
            repository(api).getAccountSummary()
        )
    }

    @Test
    fun malformedResponseReturnsInvalidResponseError() = runTest {
        val api = mockk<CustomerApiService>()
        coEvery { api.getUsers() } throws SerializationException("invalid payload")

        assertEquals(
            BankingResult.Failure(BankingError.InvalidResponse),
            repository(api).getAccountSummary()
        )
    }

    @Test
    fun httpFailureReturnsStatusCodeWithoutRawMessage() = runTest {
        val api = mockk<CustomerApiService>()
        val response = Response.error<List<CustomerDto>>(
            503,
            "sensitive server detail".toResponseBody()
        )
        coEvery { api.getUsers() } throws HttpException(response)

        assertEquals(
            BankingResult.Failure(BankingError.HttpFailure(503)),
            repository(api).getAccountSummary()
        )
    }

    @Test
    fun coroutineCancellationIsPropagated() = runTest {
        val api = mockk<CustomerApiService>()
        val cancellation = CancellationException("cancel request")
        coEvery { api.getUsers() } throws cancellation

        val thrown = try {
            repository(api).getAccountSummary()
            null
        } catch (exception: CancellationException) {
            exception
        }

        assertSame(cancellation, thrown)
    }

    @Test
    fun mockedAccountsHaveExpectedBalancesAndMaskedNumbers() {
        val accounts = accountDataSource.getAccounts()

        assertEquals(3, accounts.size)
        assertEquals(listOf("**** 1234", "**** 5678", "**** 9012"), accounts.map { it.maskedAccountNumber })
        assertEquals(listOf(525_000L, 1_275_000L, 120_000L), accounts.map { it.availableBalancePence })
    }

    private fun repository(api: CustomerApiService) =
        BankingRepositoryImpl(api, accountDataSource)

    private fun customerDto(id: Int, name: String) = CustomerDto(
        id = id,
        name = name,
        username = "ada",
        email = "ada@example.test"
    )
}


