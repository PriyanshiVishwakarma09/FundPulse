package com.example.fundpulse.presentation.explore

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fundpulse.model.FundCategory
import com.example.fundpulse.model.FundSearchResult
import com.example.fundpulse.repository.MutualFundRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ViewAllUiState(
    val funds: List<FundSearchResult> = emptyList(),
    val displayedFunds: List<FundSearchResult> = emptyList(),
    val isLoading: Boolean = true,
    val isLoadingMore: Boolean = false,
    val error: String? = null,
    val hasMore: Boolean = false,
    val pageSize: Int = 20,
    val currentPage: Int = 0,
    val categoryName: String = ""
)

@HiltViewModel
class ViewAllViewModel @Inject constructor(
    private val repository: MutualFundRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val category: FundCategory

    private val _uiState = MutableStateFlow(ViewAllUiState())
    val uiState: StateFlow<ViewAllUiState> = _uiState.asStateFlow()

    init {
        val categoryName = savedStateHandle.get<String>("category") ?: ""
        category = FundCategory.valueOf(categoryName)
        _uiState.value = _uiState.value.copy(categoryName = category.displayName)
        loadFunds()
    }

    private fun loadFunds() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            repository.getFundsByCategory(category).fold(
                onSuccess = { funds ->
                    val page = funds.take(_uiState.value.pageSize)
                    _uiState.value = _uiState.value.copy(
                        funds = funds,
                        displayedFunds = page,
                        isLoading = false,
                        currentPage = 1,
                        hasMore = funds.size > _uiState.value.pageSize
                    )
                },
                onFailure = { e ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = e.message ?: "Failed to load"
                    )
                }
            )
        }
    }

    fun loadMore() {
        val state = _uiState.value
        if (state.isLoadingMore || !state.hasMore) return

        viewModelScope.launch {
            _uiState.value = state.copy(isLoadingMore = true)
            val nextPageStart = state.currentPage * state.pageSize
            val nextPageEnd = minOf(nextPageStart + state.pageSize, state.funds.size)
            val nextPage = state.funds.subList(nextPageStart, nextPageEnd)
            _uiState.value = _uiState.value.copy(
                displayedFunds = state.displayedFunds + nextPage,
                isLoadingMore = false,
                currentPage = state.currentPage + 1,
                hasMore = nextPageEnd < state.funds.size
            )
        }
    }

    fun retry() = loadFunds()
}