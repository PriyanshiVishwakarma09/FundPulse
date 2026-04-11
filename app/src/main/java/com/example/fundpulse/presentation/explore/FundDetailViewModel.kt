package com.example.fundpulse.presentation.explore

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fundpulse.model.FundSearchResult
import com.example.fundpulse.model.MutualFund
import com.example.fundpulse.model.NavData
import com.example.fundpulse.repository.MutualFundRepository
import com.example.fundpulse.repository.WatchlistRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class ChartPeriod(val label: String, val days: Int) {
    ONE_MONTH("1M", 30),
    THREE_MONTHS("3M", 90),
    SIX_MONTHS("6M", 180),
    ONE_YEAR("1Y", 365),
    THREE_YEARS("3Y", 365 * 3),
    ALL("ALL", Int.MAX_VALUE)
}

data class FundDetailUiState(
    val fund: MutualFund? = null,
    val isLoading: Boolean = true,
    val error: String? = null,
    val selectedPeriod: ChartPeriod = ChartPeriod.ONE_YEAR,
    val chartData: List<NavData> = emptyList(),
    val isInWatchlist: Boolean = false,
    val showWatchlistSheet: Boolean = false
)

@HiltViewModel
class FundDetailViewModel @Inject constructor(
    private val mutualFundRepository: MutualFundRepository,
    private val watchlistRepository: WatchlistRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val schemeCode: Int = savedStateHandle["schemeCode"] ?: 0

    private val _uiState = MutableStateFlow(FundDetailUiState())
    val uiState: StateFlow<FundDetailUiState> = _uiState.asStateFlow()

    val isInWatchlist = watchlistRepository
        .isFundInAnyWatchlist(schemeCode)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    init {
        loadFundDetails()
    }

    fun loadFundDetails() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            mutualFundRepository.getFundDetails(schemeCode).fold(
                onSuccess = { fund ->
                    val chartData = filterByPeriod(fund.schemeNavData, _uiState.value.selectedPeriod)
                    _uiState.value = _uiState.value.copy(
                        fund = fund,
                        isLoading = false,
                        chartData = chartData
                    )
                },
                onFailure = { e ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = e.message ?: "Failed to load fund details"
                    )
                }
            )
        }
    }

    fun onPeriodSelected(period: ChartPeriod) {
        val fund = _uiState.value.fund ?: return
        val chartData = filterByPeriod(fund.schemeNavData, period)
        _uiState.value = _uiState.value.copy(
            selectedPeriod = period,
            chartData = chartData
        )
    }

    fun toggleWatchlistSheet() {
        _uiState.value = _uiState.value.copy(
            showWatchlistSheet = !_uiState.value.showWatchlistSheet
        )
    }

    fun dismissWatchlistSheet() {
        _uiState.value = _uiState.value.copy(showWatchlistSheet = false)
    }

    private fun filterByPeriod(data: List<NavData>, period: ChartPeriod): List<NavData> {
        if (period == ChartPeriod.ALL) return data
        return data.takeLast(period.days)
    }

    fun getFundAsSearchResult(): FundSearchResult? {
        val fund = _uiState.value.fund ?: return null
        return FundSearchResult(
            schemeCode = fund.schemeCode,
            schemeName = fund.schemeName,
            fundHouse = fund.fundHouse,
            schemeType = fund.schemeType,
            schemeCategory = fund.schemeCategory,
            latestNav = fund.latestNav
        )
    }
}