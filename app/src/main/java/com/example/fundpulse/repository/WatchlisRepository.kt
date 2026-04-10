package com.example.fundpulse.repository

import com.example.fundpulse.model.FundSearchResult
import com.example.fundpulse.model.Watchlist
import kotlinx.coroutines.flow.Flow

interface WatchlistRepository {
    fun getAllWatchlists(): Flow<List<Watchlist>>
    fun getWatchlistById(id: Long): Flow<Watchlist?>
    fun getFundsInWatchlist(watchlistId: Long): Flow<List<FundSearchResult>>
    fun isFundInAnyWatchlist(schemeCode: Int): Flow<Boolean>
    fun getWatchlistsContainingFund(schemeCode: Int): Flow<List<Long>>
    suspend fun createWatchlist(name: String): Long
    suspend fun deleteWatchlist(watchlistId: Long)
    suspend fun addFundToWatchlist(watchlistId: Long, fund: FundSearchResult)
    suspend fun removeFundFromWatchlist(watchlistId: Long, schemeCode: Int)
    suspend fun updateWatchlistsForFund(schemeCode: Int, selectedWatchlistIds: List<Long>, fund: FundSearchResult)
}
