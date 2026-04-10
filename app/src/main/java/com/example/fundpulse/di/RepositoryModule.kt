package com.example.fundpulse.di

import com.example.fundpulse.repository.FundPulseRepositoryImpl
import com.example.fundpulse.repository.MutualFundRepository
import com.example.fundpulse.repository.WatchlistRepository
import com.example.fundpulse.repository.WatchlistRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindMutualFundRepository(
        impl: FundPulseRepositoryImpl
    ): MutualFundRepository

    @Binds
    @Singleton
    abstract fun bindWatchlistRepository(
        impl: WatchlistRepositoryImpl
    ): WatchlistRepository
}