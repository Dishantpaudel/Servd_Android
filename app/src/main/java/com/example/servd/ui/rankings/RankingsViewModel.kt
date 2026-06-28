package com.example.servd.ui.rankings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.servd.data.RankEntry
import com.example.servd.data.ServdRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class RankingsUiState {
    object Loading : RankingsUiState()
    data class Success(val entries: List<RankEntry>) : RankingsUiState()
    data class Error(val message: String) : RankingsUiState()
}

/**
 * Offline-first: the list is driven by the Room cache (so it shows instantly and survives no
 * network), while [load] refreshes from the network in the background. A failed refresh only
 * surfaces an error when there is nothing cached to show.
 */
class RankingsViewModel(
    private val repository: ServdRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<RankingsUiState>(RankingsUiState.Loading)
    val uiState: StateFlow<RankingsUiState> = _uiState.asStateFlow()

    init {
        observeCache()
        load()
    }

    private fun observeCache() {
        viewModelScope.launch {
            repository.observeLeaderboard().collect { cached ->
                if (cached.isNotEmpty()) {
                    _uiState.value = RankingsUiState.Success(cached)
                }
            }
        }
    }

    fun load() {
        viewModelScope.launch {
            if (_uiState.value !is RankingsUiState.Success) {
                _uiState.value = RankingsUiState.Loading
            }
            try {
                repository.refreshLeaderboard()
                // The fresh list arrives through observeCache().
            } catch (e: Exception) {
                if (_uiState.value !is RankingsUiState.Success) {
                    _uiState.value = RankingsUiState.Error(e.message ?: "Network error")
                }
            }
        }
    }
}
