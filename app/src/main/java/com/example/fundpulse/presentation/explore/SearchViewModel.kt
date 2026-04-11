package com.example.fundpulse.presentation.explore

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fundpulse.model.FundSearchResult
import com.example.fundpulse.repository.MutualFundRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class SearchUiState {
    object Idle : SearchUiState()
    object Loading : SearchUiState()
    data class Success(val results: List<FundSearchResult>) : SearchUiState()
    data class Empty(val query: String) : SearchUiState()
    data class Error(val message: String) : SearchUiState()
}

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val repository: MutualFundRepository
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _uiState = MutableStateFlow<SearchUiState>(SearchUiState.Idle)
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private var debounceJob: Job? = null

    fun onQueryChange(newQuery: String) {
        _query.value = newQuery
        debounceJob?.cancel()

        if (newQuery.isBlank()) {
            _uiState.value = SearchUiState.Idle
            return
        }

        debounceJob = viewModelScope.launch {
            delay(300) // 300ms debounce
            search(newQuery.trim())
        }
    }

    private suspend fun search(query: String) {
        _uiState.value = SearchUiState.Loading
        val result = repository.searchFunds(query)
        _uiState.value = result.fold(
            onSuccess = { funds ->
                if (funds.isEmpty()) SearchUiState.Empty(query)
                else SearchUiState.Success(funds)
            },
            onFailure = { SearchUiState.Error(it.message ?: "Search failed") }
        )
    }

    fun clearQuery() {
        _query.value = ""
        _uiState.value = SearchUiState.Idle
        debounceJob?.cancel()
    }
}