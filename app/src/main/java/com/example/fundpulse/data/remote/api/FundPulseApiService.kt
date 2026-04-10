package com.example.fundpulse.data.remote.api

import retrofit2.http.Query
import com.example.fundpulse.data.remote.FundDetailResponse
import com.example.fundpulse.data.remote.FundSearchResponseItem
import retrofit2.http.GET
import retrofit2.http.Path

interface MFApiService {
    @GET("mf/search")
    suspend fun searchFunds(@Query("q") query: String): List<FundSearchResponseItem>

    @GET("mf/{schemeCode}")
    suspend fun getFundDetails(@Path("schemeCode") schemeCode: Int): FundDetailResponse
}
