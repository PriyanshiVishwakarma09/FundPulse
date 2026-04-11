package com.example.fundpulse.presentation.explore

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fundpulse.model.FundSearchResult
import com.example.fundpulse.model.Watchlist
import com.example.fundpulse.repository.WatchlistRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WatchlistViewModel @Inject constructor(
    private val watchlistRepository: WatchlistRepository
) : ViewModel() {

    val watchlists: StateFlow<List<Watchlist>> = watchlistRepository
        .getAllWatchlists()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _showCreateDialog = MutableStateFlow(false)
    val showCreateDialog: StateFlow<Boolean> = _showCreateDialog.asStateFlow()

    private val _newWatchlistName = MutableStateFlow("")
    val newWatchlistName: StateFlow<String> = _newWatchlistName.asStateFlow()

    fun showCreateDialog() { _showCreateDialog.value = true }
    fun hideCreateDialog() {
        _showCreateDialog.value = false
        _newWatchlistName.value = ""
    }

    fun onNameChange(name: String) { _newWatchlistName.value = name }

    fun createWatchlist() {
        val name = _newWatchlistName.value.trim()
        if (name.isBlank()) return
        viewModelScope.launch {
            watchlistRepository.createWatchlist(name)
            hideCreateDialog()
        }
    }

    fun deleteWatchlist(id: Long) {
        viewModelScope.launch { watchlistRepository.deleteWatchlist(id) }
    }
}

@HiltViewModel
class WatchlistDetailViewModel @Inject constructor(
    private val watchlistRepository: WatchlistRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val watchlistId: Long = savedStateHandle["watchlistId"] ?: 0L

    val watchlist: StateFlow<Watchlist?> = watchlistRepository
        .getWatchlistById(watchlistId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val funds: StateFlow<List<FundSearchResult>> = watchlistRepository
        .getFundsInWatchlist(watchlistId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun removeFund(schemeCode: Int) {
        viewModelScope.launch {
            watchlistRepository.removeFundFromWatchlist(watchlistId, schemeCode)
        }
    }
}

@HiltViewModel
class AddToWatchlistViewModel @Inject constructor(
    private val watchlistRepository: WatchlistRepository
) : ViewModel() {

    val watchlists: StateFlow<List<Watchlist>> = watchlistRepository
        .getAllWatchlists()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedIds = MutableStateFlow<Set<Long>>(emptySet())
    val selectedIds: StateFlow<Set<Long>> = _selectedIds.asStateFlow()

    private val _newFolderName = MutableStateFlow("")
    val newFolderName: StateFlow<String> = _newFolderName.asStateFlow()

    private val _isCreatingNew = MutableStateFlow(false)
    val isCreatingNew: StateFlow<Boolean> = _isCreatingNew.asStateFlow()

    fun loadCurrentWatchlists(schemeCode: Int) {
        viewModelScope.launch {
            watchlistRepository.getWatchlistsContainingFund(schemeCode).collect { ids ->
                _selectedIds.value = ids.toSet()
            }
        }
    }

    fun toggleWatchlist(id: Long) {
        _selectedIds.value = if (id in _selectedIds.value) {
            _selectedIds.value - id
        } else {
            _selectedIds.value + id
        }
    }

    fun onNewFolderNameChange(name: String) { _newFolderName.value = name }
    fun setCreatingNew(value: Boolean) { _isCreatingNew.value = value }

    fun saveChanges(fund: FundSearchResult, onDone: () -> Unit) {
        viewModelScope.launch {
            val name = _newFolderName.value.trim()
            var selectedIds = _selectedIds.value.toMutableSet()

            if (_isCreatingNew.value && name.isNotBlank()) {
                val newId = watchlistRepository.createWatchlist(name)
                selectedIds.add(newId)
            }

            watchlistRepository.updateWatchlistsForFund(
                schemeCode = fund.schemeCode,
                selectedWatchlistIds = selectedIds.toList(),
                fund = fund
            )
            onDone()
        }
    }
}