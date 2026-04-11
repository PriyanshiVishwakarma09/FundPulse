package com.example.fundpulse.repository

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.example.fundpulse.data.local.dao.ExploreCacheDao
import com.example.fundpulse.data.local.entities.ExploreCacheEntity
import com.example.fundpulse.data.remote.FundSearchResponseItem
import com.example.fundpulse.data.remote.api.MFApiService
import com.example.fundpulse.model.FundCategory
import com.example.fundpulse.model.FundSearchResult
import com.example.fundpulse.model.MutualFund
import com.example.fundpulse.model.NavData
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MutualFundRepositoryImpl @Inject constructor(
    private val apiService: MFApiService,
    private val exploreCacheDao: ExploreCacheDao,
    private val gson: Gson
) : MutualFundRepository {

    companion object {
        private const val CACHE_VALIDITY_MS = 30 * 60 * 1000L // 30 minutes
    }

    override suspend fun searchFunds(query: String): Result<List<FundSearchResult>> {
        return runCatching {
            apiService.searchFunds(query)
                .filter { it.schemeCode != null && it.schemeName != null }
                .map { it.toDomain() }
        }
    }

    override suspend fun getFundDetails(schemeCode: Int): Result<MutualFund> {
        return runCatching {
            val response = apiService.getFundDetails(schemeCode)
            val meta = response.meta
            val dataList = response.data ?: emptyList()

            val navHistory = dataList
                .mapNotNull { dto ->
                    val date = dto.date ?: return@mapNotNull null
                    val navFloat = dto.nav?.toFloatOrNull() ?: return@mapNotNull null
                    NavData(date = date, nav = navFloat)
                }
                .reversed() // oldest → newest for chart

            MutualFund(
                schemeCode = meta?.schemeCode ?: schemeCode,
                schemeName = meta?.schemeName.orEmpty(),
                fundHouse = meta?.fundHouse.orEmpty(),
                schemeType = meta?.schemeType.orEmpty(),
                schemeCategory = meta?.schemeCategory.orEmpty(),
                schemeNavData = navHistory,
                latestNav = dataList.firstOrNull()?.nav.orEmpty().ifEmpty { "N/A" },
                latestNavDate = dataList.firstOrNull()?.date.orEmpty()
            )
        }
    }

    override suspend fun getFundsByCategory(category: FundCategory): Result<List<FundSearchResult>> {
        // 1. Try cache first
        val cached = exploreCacheDao.getCacheForCategory(category.name)
        if (cached != null && System.currentTimeMillis() - cached.cachedAt < CACHE_VALIDITY_MS) {
            return runCatching {
                val type = object : TypeToken<List<FundSearchResult>>() {}.type
                gson.fromJson(cached.fundsJson, type)
            }
        }

        // 2. Fetch from network
        val networkResult = runCatching {
            apiService.searchFunds(category.query)
                .filter { it.schemeCode != null && it.schemeName != null }
                .map { it.toDomain() }
        }

        // 3. Cache on success
        networkResult.onSuccess { funds ->
            val json = gson.toJson(funds)
            exploreCacheDao.insertCache(
                ExploreCacheEntity(category = category.name, fundsJson = json)
            )
        }

        // 4. On failure, serve stale cache rather than error
        if (networkResult.isFailure && cached != null) {
            return runCatching {
                val type = object : TypeToken<List<FundSearchResult>>() {}.type
                gson.fromJson(cached.fundsJson, type)
            }
        }

        return networkResult
    }

    // Safe mapping — every nullable field falls back to empty string
    private fun FundSearchResponseItem.toDomain() = FundSearchResult(
        schemeCode = schemeCode ?: 0,
        schemeName = schemeName.orEmpty(),
        fundHouse = fundHouse.orEmpty(),
        schemeType = schemeType.orEmpty(),
        schemeCategory = schemeCategory.orEmpty(),
        latestNav = "N/A",
        isinGrowth = isinGrowth.orEmpty(),
        isinDivReinvestment = isinDivReinvestment.orEmpty()
    )
}