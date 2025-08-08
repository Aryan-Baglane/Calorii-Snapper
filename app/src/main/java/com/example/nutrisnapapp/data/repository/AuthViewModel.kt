package com.example.nutrisnapapp.data.repository



import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nutrisnapapp.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Represents the state of the authentication UI
sealed class AuthState {
    data object Idle : AuthState()
    data object Loading : AuthState()
    data class Success(val email: String) : AuthState()
    data class Error(val message: String) : AuthState()
}

class AuthViewModel : ViewModel() {

    // In a real app, inject this with Hilt/Koin
    private val authRepository = AuthRepository()

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState = _authState.asStateFlow()

    fun signIn(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val result = authRepository.signIn(email, password)
            result.onSuccess { user ->
                _authState.value = AuthState.Success(user.email ?: "Unknown Email")
            }.onFailure {
                _authState.value = AuthState.Error(it.message ?: "An unknown error occurred.")
            }
        }
    }

    fun signUp(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val result = authRepository.signUp(email, password)
            result.onSuccess { user ->
                _authState.value = AuthState.Success(user.email ?: "Unknown Email")
            }.onFailure {
                _authState.value = AuthState.Error(it.message ?: "An unknown error occurred.")
            }
        }
    }

    /**
     * Handles the sign-in process with a Google ID token.
     * It calls the repository to exchange the token for a Firebase credential.
     */
    fun signInWithGoogle(idToken: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val result = authRepository.signInWithGoogle(idToken)
            result.onSuccess { user ->
                _authState.value = AuthState.Success(user.email ?: "Unknown Email")
            }.onFailure {
                _authState.value = AuthState.Error(it.message ?: "An unknown error occurred.")
            }
        }
    }

    // Reset state when the screen is left
    fun resetState() {
        _authState.value = AuthState.Idle
    }
}