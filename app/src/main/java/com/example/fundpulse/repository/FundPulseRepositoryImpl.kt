package com.example.fundpulse.repository

import com.example.fundpulse.data.local.dao.ExploreCacheDao
import com.example.fundpulse.data.local.entities.ExploreCacheEntity
import com.example.fundpulse.data.remote.FundSearchResponseItem
import com.example.fundpulse.data.remote.api.MFApiService
import com.example.fundpulse.model.FundCategory
import com.example.fundpulse.model.FundSearchResult
import com.example.fundpulse.model.MutualFund
import com.example.fundpulse.model.NavData
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import javax.inject.Inject

class FundPulseRepositoryImpl @Inject constructor(
    private val apiService: MFApiService,
    private val exploreCacheDao: ExploreCacheDao,
    private val gson: Gson
) : MutualFundRepository {

    companion object {
        private const val CACHE_VALIDITY_MS = 30 * 60 * 1000L
    }

    override suspend fun searchFunds(query: String): Result<List<FundSearchResult>> {
        return runCatching {
            apiService.searchFunds(query).map { it.toDomain() }
        }
    }

    override suspend fun getFundDetails(schemeCode: Int): Result<MutualFund> {
        return runCatching {
            val response = apiService.getFundDetails(schemeCode)
            val navHistory = response.data
                .mapNotNull { dto ->
                    val navFloat = dto.nav.toFloatOrNull() ?: return@mapNotNull null
                    NavData(date = dto.date, nav = navFloat)
                }
                .reversed()

            MutualFund(
                schemeCode = response.meta.schemeCode,
                schemeName = response.meta.schemeName,
                fundHouse = response.meta.fundHouse,
                schemeType = response.meta.schemeType,
                schemeCategory = response.meta.schemeCategory,
                schemeNavData = navHistory,
                latestNav = response.data.firstOrNull()?.nav ?: "N/A",
                latestNavDate = response.data.firstOrNull()?.date ?: ""
            )
        }
    }

    override suspend fun getFundsByCategory(category: FundCategory): Result<List<FundSearchResult>> {
        val cached = exploreCacheDao.getCacheForCategory(category.name)
        if (cached != null && System.currentTimeMillis() - cached.cachedAt < CACHE_VALIDITY_MS) {
            return runCatching {
                val type = object : TypeToken<List<FundSearchResult>>() {}.type
                gson.fromJson(cached.fundsJson, type)
            }
        }

        return runCatching {
            val results = apiService.searchFunds(category.query).map { it.toDomain() }
            val json = gson.toJson(results)
            exploreCacheDao.insertCache(
                ExploreCacheEntity(category = category.name, fundsJson = json)
            )
            results
        }.also { result ->
            if (result.isFailure && cached != null) {
                val type = object : TypeToken<List<FundSearchResult>>() {}.type
                return Result.success(gson.fromJson(cached.fundsJson, type))
            }
        }
    }

    private fun FundSearchResponseItem.toDomain() = FundSearchResult(
        schemeCode = schemeCode,
        schemeName = schemeName,
        fundHouse = fundHouse,
        schemeType = schemeType,
        schemeCategory = schemeCategory,
        isinGrowth = isinGrowth,
        isinDivReinvestment = isinDivReinvestment
    )
}
