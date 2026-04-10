package com.example.fundpulse.di

import android.content.Context
import com.example.fundpulse.data.local.FundPulseDatabase
import com.example.fundpulse.data.local.dao.ExploreCacheDao
import com.example.fundpulse.data.local.dao.WatchlistDao
import dagger.Module
import dagger.Provides
import androidx.room.Room
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): FundPulseDatabase {
        return Room.databaseBuilder(
            context,
            FundPulseDatabase::class.java,
            "FundPulse_db"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    fun provideWatchlistDao(db: FundPulseDatabase): WatchlistDao = db.watchlistDao()

    @Provides
    fun provideExploreCacheDao(db: FundPulseDatabase): ExploreCacheDao = db.exploreCacheDao()
}
