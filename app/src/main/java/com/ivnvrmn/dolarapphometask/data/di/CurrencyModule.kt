package com.ivnvrmn.dolarapphometask.data.di

import com.ivnvrmn.dolarapphometask.data.repository.CurrencyRepositoryImpl
import com.ivnvrmn.dolarapphometask.data.repository.ExchangeRateRepositoryImpl
import com.ivnvrmn.dolarapphometask.domain.repository.CurrencyRepository
import com.ivnvrmn.dolarapphometask.domain.repository.ExchangeRateRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class CurrencyModule {

    @Binds
    @Singleton
    abstract fun bindCurrencyRepository(impl: CurrencyRepositoryImpl): CurrencyRepository

    @Binds
    @Singleton
    abstract fun bindExchangeRateRepository(impl: ExchangeRateRepositoryImpl): ExchangeRateRepository
}