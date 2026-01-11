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

    // ✅ NEW: Callback for clearing history
    var onClearHistory: (() -> Unit)? = null

    fun setUser(user: AuthUser?) {
        _currentUser.value = user
        if (user != null) {
            UserAuthState.isLoggedIn.value = true
        }
    }

    fun clear() {
        _currentUser.value = null
        UserAuthState.reset()
        // ✅ Clear history when user signs out
        onClearHistory?.invoke()
    }

    // ✅ Clear user function
    fun clearUser() {
        _currentUser.value = null
        UserAuthState.isLoggedIn.value = false
        // ✅ Clear history when clearing user
        onClearHistory?.invoke()
    }

    object UserAuthState {
        var hasSkippedLogin = mutableStateOf(false)
        var isLoggedIn = mutableStateOf(false)

        fun isAuthenticated(): Boolean {
            return isLoggedIn.value || hasSkippedLogin.value
        }

        // ✅ Set skipped login state
        fun setSkippedLogin(skipped: Boolean) {
            hasSkippedLogin.value = skipped
            // ✅ Clear history when skipping login
            if (skipped) {
                onClearHistory?.invoke()
            }
        }

        // ✅ Clear skipped login state
        fun clearSkippedLogin() {
            hasSkippedLogin.value = false
        }

        fun reset() {
            hasSkippedLogin.value = false
            isLoggedIn.value = false
        }
    }
}