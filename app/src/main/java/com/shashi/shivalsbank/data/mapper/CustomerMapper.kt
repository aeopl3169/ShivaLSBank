package com.shashi.shivalsbank.data.mapper

import com.shashi.shivalsbank.data.remote.dto.CustomerDto
import com.shashi.shivalsbank.domain.model.Customer

object CustomerMapper {
    fun toDomain(dto: CustomerDto): Customer = Customer(
        id = dto.id,
        name = dto.name,
        username = dto.username,
        email = dto.email
    )
}

