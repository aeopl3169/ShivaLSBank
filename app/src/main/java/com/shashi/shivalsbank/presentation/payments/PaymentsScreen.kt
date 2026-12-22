package com.shashi.shivalsbank.presentation.payments

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.shashi.shivalsbank.R
import com.shashi.shivalsbank.core.ui.components.FeaturePlaceholder

@Composable
fun PaymentsScreen(modifier: Modifier = Modifier) {
    FeaturePlaceholder(
        titleRes = R.string.navigation_payments,
        messageRes = R.string.payments_placeholder,
        iconRes = R.drawable.ic_nav_payments,
        modifier = modifier
    )
}

