package com.example.servd.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.servd.data.RankEntry
import com.example.servd.data.ServdRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Profile state. The logged-in user is matched against the leaderboard by handle
 * (the part of their email before "@"), so the Profile screen shows their *real* stats
 * instead of placeholders.
 */
sealed class ProfileUiState {
    /** Cache is still empty and no refresh has landed yet. */
    object Loading : ProfileUiState()

    /** Logged-in user has a leaderboard entry. [rank] is their live position (1-based). */
    data class Ranked(val entry: RankEntry, val rank: Int) : ProfileUiState()

    /** Logged in, but no matching leaderboard entry yet (a brand-new professional). */
    object Unranked : ProfileUiState()
}

/**
 * Links the Firebase user to their leaderboard row. Observes the offline-first cache, so the
 * match updates automatically whenever a refresh writes new ranks — no manual reload.
 */
class ProfileViewModel(
    private val repository: ServdRepository,
    email: String?
) : ViewModel() {

    /** "marc.sola@servd.app" -> "marc.sola". Used to find this user on the leaderboard. */
    val handle: String = email?.substringBefore("@")?.lowercase().orEmpty()

    private val _uiState = MutableStateFlow<ProfileUiState>(ProfileUiState.Loading)
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        observeMatch()
        refresh()
    }

    private fun observeMatch() = viewModelScope.launch {
        repository.observeLeaderboard().collect { entries ->
            // List is ordered by rank, so the index is the position (sample data has no position field).
            val idx = entries.indexOfFirst { it.username.equals(handle, ignoreCase = true) }
            _uiState.value = when {
                idx >= 0 -> ProfileUiState.Ranked(entries[idx], rank = idx + 1)
                entries.isNotEmpty() -> ProfileUiState.Unranked
                else -> ProfileUiState.Loading
            }
        }
    }

    /** Pull fresh ranks; the cache observer above reacts to whatever lands. */
    private fun refresh() = viewModelScope.launch {
        try {
            repository.refreshLeaderboard()
        } catch (_: Exception) {
            // Offline is fine — the cache (or SampleData fallback) already feeds the observer.
        }
    }
}
