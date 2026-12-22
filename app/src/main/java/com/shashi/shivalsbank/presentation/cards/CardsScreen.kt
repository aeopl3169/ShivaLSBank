package com.shashi.shivalsbank.presentation.cards

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.shashi.shivalsbank.R
import com.shashi.shivalsbank.core.ui.components.FeaturePlaceholder

@Composable
fun CardsScreen(modifier: Modifier = Modifier) {
    FeaturePlaceholder(
        titleRes = R.string.navigation_cards,
        messageRes = R.string.cards_placeholder,
        iconRes = R.drawable.ic_nav_cards,
        modifier = modifier
    )
}

