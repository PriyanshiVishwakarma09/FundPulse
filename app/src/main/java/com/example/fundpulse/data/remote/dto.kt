package com.example.fundpulse.data.remote

import com.google.gson.annotations.SerializedName

data class FundSearchResponseItem(
    @SerializedName("schemeCode") val schemeCode: Int,
    @SerializedName("schemeName") val schemeName: String,
    @SerializedName("fundHouse") val fundHouse: String = "",
    @SerializedName("schemeType") val schemeType: String = "",
    @SerializedName("schemeCategory") val schemeCategory: String = "",
    @SerializedName("isinGrowth") val isinGrowth: String = "",
    @SerializedName("isinDivReinvestment") val isinDivReinvestment: String = ""
)

data class FundDetailResponse(
    @SerializedName("meta") val meta: FundMeta,
    @SerializedName("data") val data: List<NavDataDto>,
    @SerializedName("status") val status: String = ""
)

data class FundMeta(
    @SerializedName("fund_house") val fundHouse: String = "",
    @SerializedName("scheme_type") val schemeType: String = "",
    @SerializedName("scheme_category") val schemeCategory: String = "",
    @SerializedName("scheme_code") val schemeCode: Int = 0,
    @SerializedName("scheme_name") val schemeName: String = ""
)

data class NavDataDto(
    @SerializedName("date") val date: String,
    @SerializedName("nav") val nav: String
)
