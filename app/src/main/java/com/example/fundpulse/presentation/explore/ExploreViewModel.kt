package com.example.fundpulse.presentation.explore

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fundpulse.model.FundCategory
import com.example.fundpulse.model.FundSearchResult
import com.example.fundpulse.repository.MutualFundRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CategoryState(
    val funds: List<FundSearchResult> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

data class ExploreUiState(
    val categories: Map<FundCategory, CategoryState> = FundCategory.values().associateWith { CategoryState(isLoading = true) },
    val isRefreshing: Boolean = false
)

@HiltViewModel
class ExploreViewModel @Inject constructor(
    private val repository: MutualFundRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExploreUiState())
    val uiState: StateFlow<ExploreUiState> = _uiState.asStateFlow()

    init {
        loadAllCategories()
    }

    fun loadAllCategories() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isRefreshing = true)

            val deferreds = FundCategory.values().map { category ->
                category to async {
                    repository.getFundsByCategory(category)
                }
            }

            val results = deferreds.map { (category, deferred) ->
                category to deferred.await()
            }

            val newCategories = results.associate { (category, result) ->
                category to result.fold(
                    onSuccess = { funds -> CategoryState(funds = funds.take(4)) },
                    onFailure = { error -> CategoryState(error = error.message ?: "Failed to load") }
                )
            }

            _uiState.value = ExploreUiState(
                categories = newCategories,
                isRefreshing = false
            )
        }
    }

    fun refreshCategory(category: FundCategory) {
        viewModelScope.launch {
            updateCategory(category, CategoryState(isLoading = true))
            val result = repository.getFundsByCategory(category)
            updateCategory(
                category,
                result.fold(
                    onSuccess = { CategoryState(funds = it.take(4)) },
                    onFailure = { CategoryState(error = it.message ?: "Failed to load") }
                )
            )
        }
    }

    private fun updateCategory(category: FundCategory, state: CategoryState) {
        _uiState.value = _uiState.value.copy(
            categories = _uiState.value.categories.toMutableMap().also { it[category] = state }
        )
    }
}