package com.shashi.shivalsbank.data.remote.api

import com.shashi.shivalsbank.data.remote.dto.CustomerDto
import retrofit2.http.GET

interface CustomerApiService {
    @GET("users")
    suspend fun getUsers(): List<CustomerDto>
}

