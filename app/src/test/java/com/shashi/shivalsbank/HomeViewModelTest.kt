package com.shashi.shivalsbank

import com.shashi.shivalsbank.domain.model.AccountSummary
import com.shashi.shivalsbank.domain.model.AccountType
import com.shashi.shivalsbank.domain.model.BankAccount
import com.shashi.shivalsbank.domain.model.BankingError
import com.shashi.shivalsbank.domain.model.BankingResult
import com.shashi.shivalsbank.domain.model.Customer
import com.shashi.shivalsbank.domain.usecase.GetAccountSummaryUseCase
import com.shashi.shivalsbank.presentation.home.HomeUiState
import com.shashi.shivalsbank.presentation.home.HomeViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val getAccountSummary = mockk<GetAccountSummaryUseCase>()

    @Test
    fun initialStateIsLoading() = runTest(mainDispatcherRule.dispatcher) {
        val pendingResult = CompletableDeferred<BankingResult<AccountSummary>>()
        coEvery { getAccountSummary() } coAnswers { pendingResult.await() }

        val viewModel = HomeViewModel(getAccountSummary)

        assertEquals(HomeUiState.Loading, viewModel.uiState.value)
        runCurrent()
        coVerify(exactly = 1) { getAccountSummary() }
        pendingResult.complete(BankingResult.Failure(BankingError.NetworkUnavailable))
        runCurrent()
    }

    @Test
    fun successfulRequestEmitsCustomerAndAccounts() = runTest(mainDispatcherRule.dispatcher) {
        val summary = accountSummary()
        coEvery { getAccountSummary() } returns BankingResult.Success(summary)

        val viewModel = HomeViewModel(getAccountSummary)
        runCurrent()

        assertEquals(HomeUiState.Content(summary), viewModel.uiState.value)
    }

    @Test
    fun apiFailureEmitsErrorState() = runTest(mainDispatcherRule.dispatcher) {
        coEvery { getAccountSummary() } returns
            BankingResult.Failure(BankingError.NetworkUnavailable)

        val viewModel = HomeViewModel(getAccountSummary)
        runCurrent()

        assertEquals(
            HomeUiState.Error(BankingError.NetworkUnavailable),
            viewModel.uiState.value
        )
    }

    @Test
    fun retryAfterFailureLoadsAccountSummary() = runTest(mainDispatcherRule.dispatcher) {
        val summary = accountSummary()
        coEvery { getAccountSummary() } returnsMany listOf(
            BankingResult.Failure(BankingError.NetworkUnavailable),
            BankingResult.Success(summary)
        )

        val viewModel = HomeViewModel(getAccountSummary)
        runCurrent()
        assertEquals(HomeUiState.Error(BankingError.NetworkUnavailable), viewModel.uiState.value)

        viewModel.retry()
        runCurrent()

        assertEquals(HomeUiState.Content(summary), viewModel.uiState.value)
    }

    @Test
    fun refreshPreservesLoadedSummaryWhileRequestIsPending() =
        runTest(mainDispatcherRule.dispatcher) {
            val summary = accountSummary()
            val refreshResult = CompletableDeferred<BankingResult<AccountSummary>>()
            var callCount = 0
            coEvery { getAccountSummary() } coAnswers {
                if (callCount++ == 0) {
                    BankingResult.Success(summary)
                } else {
                    refreshResult.await()
                }
            }

            val viewModel = HomeViewModel(getAccountSummary)
            runCurrent()
            viewModel.refresh()
            runCurrent()

            assertEquals(
                HomeUiState.Content(summary = summary, isRefreshing = true),
                viewModel.uiState.value
            )

            refreshResult.complete(BankingResult.Success(summary))
            runCurrent()
        }

    @Test
    fun refreshFailurePreservesExistingSummary() = runTest(mainDispatcherRule.dispatcher) {
        val summary = accountSummary()
        coEvery { getAccountSummary() } returnsMany listOf(
            BankingResult.Success(summary),
            BankingResult.Failure(BankingError.RequestTimeout)
        )

        val viewModel = HomeViewModel(getAccountSummary)
        runCurrent()
        viewModel.refresh()
        runCurrent()

        assertEquals(
            HomeUiState.Content(
                summary = summary,
                isRefreshing = false,
                refreshError = BankingError.RequestTimeout
            ),
            viewModel.uiState.value
        )
    }

    @Test
    fun concurrentRetryAndRefreshDoNotStartDuplicateRequests() =
        runTest(mainDispatcherRule.dispatcher) {
            val summary = accountSummary()
            val pendingResult = CompletableDeferred<BankingResult<AccountSummary>>()
            coEvery { getAccountSummary() } coAnswers { pendingResult.await() }

            val viewModel = HomeViewModel(getAccountSummary)
            runCurrent()
            viewModel.retry()
            viewModel.refresh()
            runCurrent()

            coVerify(exactly = 1) { getAccountSummary() }
            pendingResult.complete(BankingResult.Success(summary))
            runCurrent()
            assertEquals(HomeUiState.Content(summary), viewModel.uiState.value)
        }

    private fun accountSummary() = AccountSummary(
        customer = Customer(
            id = 1,
            name = "Jordan Taylor",
            username = "jtaylor",
            email = "jordan@example.test"
        ),
        accounts = listOf(
            BankAccount(
                accountId = "current-1234",
                accountType = AccountType.CURRENT_ACCOUNT,
                maskedAccountNumber = "**** 1234",
                availableBalancePence = 525_000L
            )
        )
    )
}

