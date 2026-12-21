package com.shashi.shivalsbank.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class CustomerDto(
    val id: Int,
    val name: String,
    val username: String,
    val email: String
)

