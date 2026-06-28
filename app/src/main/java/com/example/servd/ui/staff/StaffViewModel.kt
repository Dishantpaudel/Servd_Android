package com.example.servd.ui.staff

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.servd.data.RankEntry
import com.example.servd.data.ServdRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class StaffUiState {
    object Loading : StaffUiState()
    data class Success(val entry: RankEntry) : StaffUiState()
    data class Error(val message: String) : StaffUiState()
}

class StaffViewModel(
    private val repository: ServdRepository,
    private val username: String
) : ViewModel() {

    private val _uiState = MutableStateFlow<StaffUiState>(StaffUiState.Loading)
    val uiState: StateFlow<StaffUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = StaffUiState.Loading
            try {
                val entry = repository.getStaff(username)
                _uiState.value = StaffUiState.Success(entry)
            } catch (e: Exception) {
                _uiState.value = StaffUiState.Error(e.message ?: "Network error")
            }
        }
    }
}
