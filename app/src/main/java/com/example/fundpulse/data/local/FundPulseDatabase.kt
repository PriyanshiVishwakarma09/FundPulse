package com.example.fundpulse.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.fundpulse.data.local.dao.ExploreCacheDao
import com.example.fundpulse.data.local.dao.WatchlistDao
import com.example.fundpulse.data.local.entities.ExploreCacheEntity
import com.example.fundpulse.data.local.entities.WatchlistEntity
import com.example.fundpulse.data.local.entities.WatchlistFundEntity

@Database(
    entities = [WatchlistEntity::class, WatchlistFundEntity::class, ExploreCacheEntity::class],
    version = 1,
    exportSchema = false
)
abstract class FundPulseDatabase : RoomDatabase() {
    abstract fun watchlistDao(): WatchlistDao
    abstract fun exploreCacheDao(): ExploreCacheDao
}
