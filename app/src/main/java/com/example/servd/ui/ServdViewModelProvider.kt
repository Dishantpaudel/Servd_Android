package com.example.servd.ui

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.servd.ServdApp
import com.example.servd.ui.auth.AuthViewModel
import com.example.servd.ui.rankings.RankingsViewModel
import com.example.servd.ui.staff.StaffViewModel

/**
 * Single factory that builds every ViewModel from the app's DI container ([ServdApp]).
 * Screens use it via `viewModel(factory = ServdViewModelProvider.Factory)`.
 */
object ServdViewModelProvider {

    val Factory = viewModelFactory {
        initializer {
            RankingsViewModel(servdApp().repository)
        }
        initializer {
            val username: String = checkNotNull(createSavedStateHandle()["username"]) {
                "StaffViewModel requires a 'username' nav argument"
            }
            StaffViewModel(servdApp().repository, username)
        }
        initializer {
            AuthViewModel()
        }
    }
}

private fun androidx.lifecycle.viewmodel.CreationExtras.servdApp(): ServdApp =
    (this[APPLICATION_KEY] as ServdApp)
