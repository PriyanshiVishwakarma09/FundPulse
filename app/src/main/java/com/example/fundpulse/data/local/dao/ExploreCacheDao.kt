package com.example.fundpulse.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.fundpulse.data.local.entities.ExploreCacheEntity

@Dao
interface ExploreCacheDao {
    @Query("SELECT * FROM explore_cache WHERE category = :category")
    suspend fun getCacheForCategory(category: String): ExploreCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCache(cache: ExploreCacheEntity)

    @Query("DELETE FROM explore_cache WHERE category = :category")
    suspend fun deleteCacheForCategory(category: String)
}