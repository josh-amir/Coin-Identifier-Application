package com.example.coinidentifier.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AuthManager(private val context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)

    private val _isSignedIn = MutableStateFlow(isSignedIn())
    val isSignedIn: StateFlow<Boolean> = _isSignedIn.asStateFlow()

    private val _currentUserId = MutableStateFlow(getUserId())
    val currentUserId: StateFlow<String?> = _currentUserId.asStateFlow()

    fun saveUserData(userId: String, email: String) {
        prefs.edit()
            .putString("user_id", userId)
            .putString("user_email", email)
            .apply()

        _isSignedIn.value = true
        _currentUserId.value = userId
    }

    fun getUserId(): String? {
        return prefs.getString("user_id", null)
    }

    fun getUserEmail(): String? {
        return prefs.getString("user_email", null)
    }

    fun isSignedIn(): Boolean {
        return getUserId() != null
    }

    fun signOut() {
        prefs.edit().clear().apply()
        _isSignedIn.value = false
        _currentUserId.value = null
    }
}