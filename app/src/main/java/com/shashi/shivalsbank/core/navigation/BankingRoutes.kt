package com.shashi.shivalsbank.core.navigation

import kotlinx.serialization.Serializable

@Serializable
data object LoginDestination

@Serializable
data object AuthenticatedGraph

@Serializable
data object HomeDestination

@Serializable
data object PaymentsDestination

@Serializable
data object CardsDestination

@Serializable
data object ProfileDestination

@Serializable
data class AccountDetailsDestination(val accountId: String)

