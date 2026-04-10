package com.example.fundpulse.repository

import com.example.fundpulse.model.FundCategory
import com.example.fundpulse.model.FundSearchResult
import com.example.fundpulse.model.MutualFund


interface MutualFundRepository {
    suspend fun searchFunds(query: String): Result<List<FundSearchResult>>
    suspend fun getFundDetails(schemeCode: Int): Result<MutualFund>
    suspend fun getFundsByCategory(category: FundCategory): Result<List<FundSearchResult>>
}

