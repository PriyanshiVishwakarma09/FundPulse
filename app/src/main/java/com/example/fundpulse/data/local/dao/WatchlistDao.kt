package com.example.fundpulse.data.local.dao

import androidx.room.*
import com.example.fundpulse.data.local.entities.WatchlistEntity
import com.example.fundpulse.data.local.entities.WatchlistFundEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WatchlistDao {

    @Query("SELECT * FROM watchlists ORDER BY createdAt DESC")
    fun getAllWatchlists(): Flow<List<WatchlistEntity>>

    @Query("SELECT * FROM watchlists WHERE id = :id")
    fun getWatchlistById(id: Long): Flow<WatchlistEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWatchlist(watchlist: WatchlistEntity): Long

    @Query("DELETE FROM watchlists WHERE id = :id")
    suspend fun deleteWatchlist(id: Long)

    @Query("SELECT * FROM watchlist_funds WHERE watchlistId = :watchlistId ORDER BY addedAt DESC")
    fun getFundsInWatchlist(watchlistId: Long): Flow<List<WatchlistFundEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertFundToWatchlist(fund: WatchlistFundEntity)

    @Query("DELETE FROM watchlist_funds WHERE watchlistId = :watchlistId AND schemeCode = :schemeCode")
    suspend fun removeFundFromWatchlist(watchlistId: Long, schemeCode: Int)

    @Query("SELECT COUNT(*) > 0 FROM watchlist_funds WHERE schemeCode = :schemeCode")
    fun isFundInAnyWatchlist(schemeCode: Int): Flow<Boolean>

    @Query("SELECT watchlistId FROM watchlist_funds WHERE schemeCode = :schemeCode")
    fun getWatchlistIdsContainingFund(schemeCode: Int): Flow<List<Long>>

    @Query("SELECT COUNT(*) FROM watchlist_funds WHERE watchlistId = :watchlistId")
    fun getFundCountInWatchlist(watchlistId: Long): Flow<Int>
}
