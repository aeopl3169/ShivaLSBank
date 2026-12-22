package com.shashi.shivalsbank.presentation.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shashi.shivalsbank.R
import com.shashi.shivalsbank.domain.model.AccountSummary
import com.shashi.shivalsbank.domain.model.AccountType
import com.shashi.shivalsbank.domain.model.BankAccount
import com.shashi.shivalsbank.domain.model.BankingError
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

/** Stateful route that connects Home UI to the shared ViewModel. */
@Composable
fun HomeRoute(
    onAccountSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val refreshError = (uiState as? HomeUiState.Content)?.refreshError
    val refreshErrorMessage = refreshError?.let { error ->
        stringResource(error.toMessageResource())
    }

    LaunchedEffect(refreshErrorMessage) {
        refreshErrorMessage?.let { snackbarHostState.showSnackbar(it) }
    }

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        HomeScreen(
            state = uiState,
            onRetry = viewModel::retry,
            onRefresh = viewModel::refresh,
            onAccountSelected = onAccountSelected,
            modifier = Modifier.fillMaxSize()
        )
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

/** Stateless screen, suitable for previews and UI tests. */
@Composable
fun HomeScreen(
    state: HomeUiState,
    onRetry: () -> Unit,
    onRefresh: () -> Unit,
    onAccountSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    when (state) {
        HomeUiState.Loading -> HomeLoadingContent(modifier)
        is HomeUiState.Error -> HomeErrorContent(state.error, onRetry, modifier)
        is HomeUiState.Content -> AccountSummaryContent(
            summary = state.summary,
            isRefreshing = state.isRefreshing,
            onRefresh = onRefresh,
            onAccountSelected = onAccountSelected,
            modifier = modifier
        )
    }
}

@Composable
fun HomeLoadingContent(modifier: Modifier = Modifier) {
    val description = stringResource(R.string.home_loading_description)
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(
            color = colorResource(R.color.bank_navy),
            modifier = Modifier.semantics { contentDescription = description }
        )
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.align(Alignment.BottomCenter).padding(24.dp)
        )
    }
}

@Composable
fun HomeErrorContent(
    error: BankingError,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.home_error_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.semantics { heading() }
        )
        Text(
            text = stringResource(error.toMessageResource()),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 12.dp, bottom = 20.dp)
        )
        Button(onClick = onRetry) {
            Text(stringResource(R.string.home_retry))
        }
    }
}

@Composable
private fun AccountSummaryContent(
    summary: AccountSummary,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onAccountSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier.fillMaxSize()
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "bank-brand") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(R.drawable.ic_splash_bank),
                        contentDescription = stringResource(R.string.home_brand_description),
                        modifier = Modifier.size(44.dp)
                    )
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(start = 12.dp)
                    )
                }
            }
            item(key = "customer-summary") {
                Column {
                    Text(
                        text = stringResource(R.string.home_welcome, summary.customer.name),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.semantics { heading() }
                    )
                    Text(
                        text = stringResource(R.string.home_username, summary.customer.username),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    Text(
                        text = stringResource(R.string.home_email, summary.customer.email),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
            item(key = "accounts-heading") {
                Text(
                    text = stringResource(R.string.home_accounts_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.semantics { heading() }
                )
            }
            items(summary.accounts, key = { it.accountId }) { account ->
                AccountCard(
                    account = account,
                    onClick = { onAccountSelected(account.accountId) }
                )
            }
        }
    }
}

/** A reusable card for any supported bank account type. */
@Composable
fun AccountCard(
    account: BankAccount,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = colorResource(
        when (account.accountType) {
            AccountType.CURRENT_ACCOUNT -> R.color.account_current_background
            AccountType.SAVINGS_ACCOUNT -> R.color.account_savings_background
            AccountType.CREDIT_CARD -> R.color.account_credit_background
        }
    )
    val accountName = stringResource(
        when (account.accountType) {
            AccountType.CURRENT_ACCOUNT -> R.string.home_current_account
            AccountType.SAVINGS_ACCOUNT -> R.string.home_savings_account
            AccountType.CREDIT_CARD -> R.string.home_credit_card
        }
    )

    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = backgroundColor,
            contentColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .background(colorResource(R.color.bank_gold))
            )
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = accountName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = account.maskedAccountNumber,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
                Text(
                    text = stringResource(R.string.home_balance_label),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.padding(top = 20.dp)
                )
                Text(
                    text = formatGbp(account.availableBalancePence),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

internal fun formatGbp(amountInPence: Long): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale.UK).apply {
        currency = Currency.getInstance("GBP")
    }
    return formatter.format(BigDecimal.valueOf(amountInPence, 2))
}

private fun BankingError.toMessageResource(): Int = when (this) {
    BankingError.NetworkUnavailable -> R.string.home_error_network
    BankingError.RequestTimeout -> R.string.home_error_timeout
    is BankingError.HttpFailure -> R.string.home_error_http
    BankingError.InvalidResponse -> R.string.home_error_invalid_response
    BankingError.EmptyCustomerList -> R.string.home_error_empty_customer
    BankingError.UnexpectedFailure -> R.string.home_error_unexpected
}



