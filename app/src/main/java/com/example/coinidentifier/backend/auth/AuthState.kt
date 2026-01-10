package com.example.coinidentifier.backend.auth

import androidx.compose.runtime.mutableStateOf
import com.example.coinidentifier.backend.services.SupabaseAuthService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

object AuthState {
    private val _currentUser = MutableStateFlow<SupabaseAuthService.AuthUser?>(null)
    val currentUser: StateFlow<SupabaseAuthService.AuthUser?> = _currentUser

    fun setUser(user: SupabaseAuthService.AuthUser?) {
        _currentUser.value = user
        // When user is set, update the isLoggedIn state
        if (user != null) {
            UserAuthState.isLoggedIn.value = true
        }
    }

    fun clear() {
        _currentUser.value = null
        // When user is cleared, reset all auth states
        UserAuthState.isLoggedIn.value = false
    }

    object UserAuthState {
        // true = user clicked "Skip for now"
        var hasSkippedLogin = mutableStateOf(false)

        // true = user successfully signed in or signed up
        var isLoggedIn = mutableStateOf(false)

        // Helper function to check if user has authenticated in any way
        fun isAuthenticated(): Boolean {
            return isLoggedIn.value || hasSkippedLogin.value
        }

        // Reset all auth states (useful for sign out)
        fun reset() {
            hasSkippedLogin.value = false
            isLoggedIn.value = false
        }
    }
}