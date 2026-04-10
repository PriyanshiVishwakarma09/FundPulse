package com.example.fundpulse.repository

import com.example.fundpulse.data.local.dao.WatchlistDao
import com.example.fundpulse.data.local.entities.WatchlistEntity
import com.example.fundpulse.data.local.entities.WatchlistFundEntity
import com.example.fundpulse.model.FundSearchResult
import com.example.fundpulse.model.Watchlist
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class WatchlistRepositoryImpl @Inject constructor(
    private val watchlistDao: WatchlistDao
) : WatchlistRepository {

    override fun getAllWatchlists(): Flow<List<Watchlist>> {
        return watchlistDao.getAllWatchlists().map { entities ->
            entities.map { entity ->
                Watchlist(
                    id = entity.id,
                    name = entity.name,
                    createdAt = entity.createdAt
                )
            }
        }
    }

    override fun getWatchlistById(id: Long): Flow<Watchlist?> {
        return watchlistDao.getWatchlistById(id).map { entity ->
            entity?.let {
                Watchlist(id = it.id, name = it.name, createdAt = it.createdAt)
            }
        }
    }

    override fun getFundsInWatchlist(watchlistId: Long): Flow<List<FundSearchResult>> {
        return watchlistDao.getFundsInWatchlist(watchlistId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun isFundInAnyWatchlist(schemeCode: Int): Flow<Boolean> {
        return watchlistDao.isFundInAnyWatchlist(schemeCode)
    }

    override fun getWatchlistsContainingFund(schemeCode: Int): Flow<List<Long>> {
        return watchlistDao.getWatchlistIdsContainingFund(schemeCode)
    }

    override suspend fun createWatchlist(name: String): Long {
        return watchlistDao.insertWatchlist(WatchlistEntity(name = name))
    }

    override suspend fun deleteWatchlist(watchlistId: Long) {
        watchlistDao.deleteWatchlist(watchlistId)
    }

    override suspend fun addFundToWatchlist(watchlistId: Long, fund: FundSearchResult) {
        watchlistDao.insertFundToWatchlist(fund.toEntity(watchlistId))
    }

    override suspend fun removeFundFromWatchlist(watchlistId: Long, schemeCode: Int) {
        watchlistDao.removeFundFromWatchlist(watchlistId, schemeCode)
    }

    override suspend fun updateWatchlistsForFund(
        schemeCode: Int,
        selectedWatchlistIds: List<Long>,
        fund: FundSearchResult
    ) {
        val currentWatchlists = watchlistDao.getWatchlistIdsContainingFund(schemeCode).first()

        val toRemove = currentWatchlists.filter { it !in selectedWatchlistIds }
        toRemove.forEach { watchlistId ->
            watchlistDao.removeFundFromWatchlist(watchlistId, schemeCode)
        }


        val toAdd = selectedWatchlistIds.filter { it !in currentWatchlists }
        toAdd.forEach { watchlistId ->
            watchlistDao.insertFundToWatchlist(fund.toEntity(watchlistId))
        }
    }

    private fun WatchlistFundEntity.toDomain() = FundSearchResult(
        schemeCode = schemeCode,
        schemeName = schemeName,
        fundHouse = fundHouse,
        schemeType = schemeType,
        schemeCategory = schemeCategory,
        latestNav = latestNav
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
