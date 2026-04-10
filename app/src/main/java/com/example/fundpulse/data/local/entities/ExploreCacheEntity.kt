package com.example.fundpulse.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "explore_cache")
data class ExploreCacheEntity(
    @PrimaryKey
    val category: String,
    val fundsJson: String,
    val cachedAt: Long = System.currentTimeMillis()
)