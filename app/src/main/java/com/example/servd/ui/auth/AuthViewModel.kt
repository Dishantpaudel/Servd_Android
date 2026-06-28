package com.example.servd.ui.auth

import androidx.lifecycle.ViewModel
import com.example.servd.utils.Validators
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed class AuthUiState {
    object SignedOut : AuthUiState()
    object Loading : AuthUiState()
    object Authenticated : AuthUiState()
    data class Error(val message: String) : AuthUiState()
}

/**
 * Email/password authentication via Firebase. Starts in [AuthUiState.Authenticated] when a session
 * already exists, so a returning user skips the login screen.
 */
class AuthViewModel(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) : ViewModel() {

    private val _state = MutableStateFlow<AuthUiState>(
        if (auth.currentUser != null) AuthUiState.Authenticated else AuthUiState.SignedOut
    )
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    val currentEmail: String?
        get() = auth.currentUser?.email

    fun register(email: String, password: String) {
        val trimmed = email.trim()
        if (!validate(trimmed, password)) return
        _state.value = AuthUiState.Loading
        auth.createUserWithEmailAndPassword(trimmed, password)
            .addOnSuccessListener { _state.value = AuthUiState.Authenticated }
            .addOnFailureListener { _state.value = AuthUiState.Error(it.message ?: "Registration failed") }
    }

    fun login(email: String, password: String) {
        val trimmed = email.trim()
        if (!validate(trimmed, password)) return
        _state.value = AuthUiState.Loading
        auth.signInWithEmailAndPassword(trimmed, password)
            .addOnSuccessListener { _state.value = AuthUiState.Authenticated }
            .addOnFailureListener { _state.value = AuthUiState.Error(it.message ?: "Login failed") }
    }

    fun signOut() {
        auth.signOut()
        _state.value = AuthUiState.SignedOut
    }

    private fun validate(email: String, password: String): Boolean {
        if (!Validators.isValidEmail(email)) {
            _state.value = AuthUiState.Error("Enter a valid email address")
            return false
        }
        if (!Validators.isValidPassword(password)) {
            _state.value = AuthUiState.Error("Password must be at least ${Validators.MIN_PASSWORD_LENGTH} characters")
            return false
        }
        return true
    }
}
