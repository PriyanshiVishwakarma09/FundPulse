package com.example.fundpulse.model


data class MutualFund(
    val schemeCode: Int,
    val schemeName: String,
    val fundHouse: String = "",
    val schemeType: String = "",
    val schemeCategory: String = "",
    val schemeNavData: List<NavData> = emptyList(),
    val latestNav: String = "",
    val latestNavDate: String = ""
)

data class NavData(
    val date: String,
    val nav: Float
)

data class FundSearchResult(
    val schemeCode: Int,
    val schemeName: String,
    val fundHouse: String,
    val schemeType: String,
    val schemeCategory: String,
    val latestNav: String = "N/A",
    val isinGrowth: String = "",
    val isinDivReinvestment: String = ""
)

data class Watchlist(
    val id: Long = 0,
    val name: String,
    val funds: List<FundSearchResult> = emptyList(),
    val createdAt: Long = System.currentTimeMillis()
)

enum class FundCategory(val displayName: String, val query: String) {
    INDEX_FUNDS("Index Funds", "index"),
    BLUECHIP_FUNDS("Bluechip Funds", "bluechip"),
    TAX_SAVER("Tax Saver (ELSS)", "ELSS tax saver"),
    LARGE_CAP("Large Cap Funds", "large cap")
}
