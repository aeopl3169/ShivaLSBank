package com.shashi.shivalsbank.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shashi.shivalsbank.domain.model.AccountSummary
import com.shashi.shivalsbank.domain.model.BankingError
import com.shashi.shivalsbank.domain.model.BankingResult
import com.shashi.shivalsbank.domain.usecase.GetAccountSummaryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getAccountSummary: GetAccountSummaryUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState = _uiState.asStateFlow()

    private var requestJob: Job? = null

    init {
        loadSummary()
    }

    fun retry() = loadSummary()

    fun refresh() = loadSummary()

    private fun loadSummary() {
        if (requestJob?.isActive == true) return

        val previousSummary = (_uiState.value as? HomeUiState.Content)?.summary
        _uiState.value = if (previousSummary == null) {
            HomeUiState.Loading
        } else {
            HomeUiState.Content(summary = previousSummary, isRefreshing = true)
        }

        val job = viewModelScope.launch(start = CoroutineStart.LAZY) {
            try {
                when (val result = getAccountSummary()) {
                    is BankingResult.Success -> {
                        _uiState.value = HomeUiState.Content(result.value)
                    }

                    is BankingResult.Failure -> updateFailure(previousSummary, result.error)
                }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                updateFailure(previousSummary, BankingError.UnexpectedFailure)
            }
        }

        requestJob = job
        job.invokeOnCompletion {
            if (requestJob === job) requestJob = null
        }
        job.start()
    }

    private fun updateFailure(previousSummary: AccountSummary?, error: BankingError) {
        _uiState.value = if (previousSummary == null) {
            HomeUiState.Error(error)
        } else {
            HomeUiState.Content(
                summary = previousSummary,
                isRefreshing = false,
                refreshError = error
            )
        }
    }
}

