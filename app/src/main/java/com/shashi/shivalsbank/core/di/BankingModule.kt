package com.shashi.shivalsbank.core.di

import com.shashi.shivalsbank.data.repository.BankingRepositoryImpl
import com.shashi.shivalsbank.domain.repository.BankingRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class BankingModule {
    @Binds
    @Singleton
    abstract fun bindBankingRepository(
        implementation: BankingRepositoryImpl
    ): BankingRepository
}

