package com.shashi.shivalsbank.presentation.accountdetails

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shashi.shivalsbank.R
import com.shashi.shivalsbank.domain.model.AccountType
import com.shashi.shivalsbank.domain.model.BankAccount
import com.shashi.shivalsbank.presentation.home.HomeErrorContent
import com.shashi.shivalsbank.presentation.home.HomeLoadingContent
import com.shashi.shivalsbank.presentation.home.HomeUiState
import com.shashi.shivalsbank.presentation.home.HomeViewModel
import com.shashi.shivalsbank.presentation.home.formatGbp

@Composable
fun AccountDetailsRoute(
    accountId: String,
    viewModel: HomeViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(modifier = modifier.fillMaxSize()) {
        AccountDetailsTopBar(onBack)
        when (val state = uiState) {
            HomeUiState.Loading -> HomeLoadingContent(Modifier.weight(1f))
            is HomeUiState.Error -> HomeErrorContent(
                error = state.error,
                onRetry = viewModel::retry,
                modifier = Modifier.weight(1f)
            )

            is HomeUiState.Content -> {
                val account = state.summary.accountById(accountId)
                if (account == null) {
                    AccountNotFoundContent(onBack, Modifier.weight(1f))
                } else {
                    AccountDetailsScreen(account, Modifier.weight(1f))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AccountDetailsTopBar(onBack: () -> Unit) {
    TopAppBar(
        title = { Text(stringResource(R.string.account_details_title)) },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(
                    painter = painterResource(R.drawable.ic_nav_back),
                    contentDescription = stringResource(R.string.account_details_back_description)
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            navigationIconContentColor = MaterialTheme.colorScheme.onSurface
        )
    )
}

@Composable
fun AccountDetailsScreen(
    account: BankAccount,
    modifier: Modifier = Modifier
) {
    val accountTypeName = stringResource(
        when (account.accountType) {
            AccountType.CURRENT_ACCOUNT -> R.string.home_current_account
            AccountType.SAVINGS_ACCOUNT -> R.string.home_savings_account
            AccountType.CREDIT_CARD -> R.string.home_credit_card
        }
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "account-details-heading") {
            Text(
                text = accountTypeName,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.semantics { heading() }
            )
        }
        item(key = "account-details-card") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    AccountDetailRow(
                        label = stringResource(R.string.account_details_number_label),
                        value = account.maskedAccountNumber
                    )
                    AccountDetailRow(
                        label = stringResource(R.string.home_balance_label),
                        value = formatGbp(account.availableBalancePence)
                    )
                }
            }
        }
    }
}

@Composable
private fun AccountDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun AccountNotFoundContent(
    onBack: () -> Unit,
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
            text = stringResource(R.string.account_details_not_found),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        TextButton(onClick = onBack, modifier = Modifier.padding(top = 12.dp)) {
            Text(stringResource(R.string.account_details_back_action))
        }
    }
}

