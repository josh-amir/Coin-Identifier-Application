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
    }

    fun clear() {
        _currentUser.value = null
    }

    object UserAuthState {
        // true = user clicked "Skip for now"
        var hasSkippedLogin = mutableStateOf(false)
    }
}

