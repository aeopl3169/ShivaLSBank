package com.shashi.shivalsbank.presentation.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shashi.shivalsbank.R
import com.shashi.shivalsbank.domain.model.Customer
import com.shashi.shivalsbank.presentation.home.HomeErrorContent
import com.shashi.shivalsbank.presentation.home.HomeLoadingContent
import com.shashi.shivalsbank.presentation.home.HomeUiState
import com.shashi.shivalsbank.presentation.home.HomeViewModel

@Composable
fun ProfileRoute(
    viewModel: HomeViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    when (val state = uiState) {
        HomeUiState.Loading -> HomeLoadingContent(modifier)
        is HomeUiState.Error -> HomeErrorContent(
            error = state.error,
            onRetry = viewModel::retry,
            modifier = modifier
        )

        is HomeUiState.Content -> ProfileScreen(
            customer = state.summary.customer,
            modifier = modifier
        )
    }
}

@Composable
fun ProfileScreen(
    customer: Customer,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "profile-heading") {
            Text(
                text = stringResource(R.string.profile_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.semantics { heading() }
            )
        }
        item(key = "profile-customer") {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    ProfileDetail(
                        label = stringResource(R.string.profile_name_label),
                        value = customer.name
                    )
                    ProfileDetail(
                        label = stringResource(R.string.profile_username_label),
                        value = customer.username
                    )
                    ProfileDetail(
                        label = stringResource(R.string.profile_email_label),
                        value = customer.email
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileDetail(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

