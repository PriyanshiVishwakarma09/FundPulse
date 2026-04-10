package com.example.fundpulse.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "watchlist_funds",
    foreignKeys = [
        ForeignKey(
            entity = WatchlistEntity::class,
            parentColumns = ["id"],
            childColumns = ["watchlistId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["watchlistId"]),
        Index(value = ["watchlistId", "schemeCode"], unique = true)
    ]
)
data class WatchlistFundEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val watchlistId: Long,
    val schemeCode: Int,
    val schemeName: String,
    val fundHouse: String = "",
    val schemeType: String = "",
    val schemeCategory: String = "",
    val latestNav: String = "N/A",
    val addedAt: Long = System.currentTimeMillis()
)
