package com.example.fundpulse.repository

import com.example.fundpulse.data.local.dao.WatchlistDao
import com.example.fundpulse.data.local.entities.WatchlistEntity
import com.example.fundpulse.data.local.entities.WatchlistFundEntity
import com.example.fundpulse.model.FundSearchResult
import com.example.fundpulse.model.Watchlist
import com.example.fundpulse.repository.WatchlistRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WatchlistRepositoryImpl @Inject constructor(
    private val watchlistDao: WatchlistDao
) : WatchlistRepository {

    override fun getAllWatchlists(): Flow<List<Watchlist>> =
        watchlistDao.getAllWatchlists().map { list ->
            list.map { it.toDomain() }
        }

    override fun getWatchlistById(id: Long): Flow<Watchlist?> =
        watchlistDao.getWatchlistById(id).map { it?.toDomain() }

    override fun getFundsInWatchlist(watchlistId: Long): Flow<List<FundSearchResult>> =
        watchlistDao.getFundsInWatchlist(watchlistId).map { list ->
            list.map { it.toDomain() }
        }

    override fun isFundInAnyWatchlist(schemeCode: Int): Flow<Boolean> =
        watchlistDao.isFundInAnyWatchlist(schemeCode)

    override fun getWatchlistsContainingFund(schemeCode: Int): Flow<List<Long>> =
        watchlistDao.getWatchlistIdsContainingFund(schemeCode)

    override suspend fun createWatchlist(name: String): Long =
        watchlistDao.insertWatchlist(WatchlistEntity(name = name))

    override suspend fun deleteWatchlist(watchlistId: Long) =
        watchlistDao.deleteWatchlist(watchlistId)

    override suspend fun addFundToWatchlist(watchlistId: Long, fund: FundSearchResult) =
        watchlistDao.insertFundToWatchlist(fund.toEntity(watchlistId))

    override suspend fun removeFundFromWatchlist(watchlistId: Long, schemeCode: Int) =
        watchlistDao.removeFundFromWatchlist(watchlistId, schemeCode)

    override suspend fun updateWatchlistsForFund(
        schemeCode: Int,
        selectedWatchlistIds: List<Long>,
        fund: FundSearchResult
    ) {
        val current = watchlistDao.getWatchlistIdsContainingFund(schemeCode).first()
        current.filter { it !in selectedWatchlistIds }
            .forEach { watchlistDao.removeFundFromWatchlist(it, schemeCode) }
        selectedWatchlistIds.filter { it !in current }
            .forEach { watchlistDao.insertFundToWatchlist(fund.toEntity(it)) }
    }


    private fun WatchlistEntity.toDomain() = Watchlist(
        id = id,
        name = name,
        createdAt = createdAt
    )

    private fun WatchlistFundEntity.toDomain() = FundSearchResult(
        schemeCode = schemeCode,
        schemeName = schemeName.orEmpty(),
        fundHouse = fundHouse.orEmpty(),
        schemeType = schemeType.orEmpty(),
        schemeCategory = schemeCategory.orEmpty(),
        latestNav = latestNav.orEmpty().ifEmpty { "N/A" }
    )

    private fun FundSearchResult.toEntity(watchlistId: Long) = WatchlistFundEntity(
        watchlistId = watchlistId,
        schemeCode = schemeCode,
        schemeName = schemeName,
        fundHouse = fundHouse,
        schemeType = schemeType,
        schemeCategory = schemeCategory,
        latestNav = latestNav
    )
}