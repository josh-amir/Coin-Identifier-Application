package com.example.coinidentifier.backend.auth

import androidx.compose.runtime.mutableStateOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

object AuthState {
    // Simplified AuthUser for local state
    data class AuthUser(
        val id: String,
        val email: String? = null
    )

    private val _currentUser = MutableStateFlow<AuthUser?>(null)
    val currentUser: StateFlow<AuthUser?> = _currentUser

    fun setUser(user: AuthUser?) {
        _currentUser.value = user
        if (user != null) {
            UserAuthState.isLoggedIn.value = true
        }
    }

    fun clear() {
        _currentUser.value = null
        UserAuthState.reset()
    }

    object UserAuthState {
        var hasSkippedLogin = mutableStateOf(false)
        var isLoggedIn = mutableStateOf(false)

        fun isAuthenticated(): Boolean {
            return isLoggedIn.value || hasSkippedLogin.value
        }

        fun reset() {
            hasSkippedLogin.value = false
            isLoggedIn.value = false
        }
    }
}