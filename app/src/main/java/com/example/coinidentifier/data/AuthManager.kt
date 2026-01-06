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

    /**
     * Save user data and mark as logged in
     */
    fun saveUserData(userId: String, email: String) {
        prefs.edit()
            .putString("user_id", userId)
            .putString("user_email", email)
            .apply()

        setLoggedIn(true)
        _currentUserId.value = userId
    }

    /**
     * Manually set login status without saving user data
     * Useful for:
     * - Mock logins
     * - Testing
     * - Quick login without credentials
     * - After successful authentication
     */
    fun setLoggedIn(isLoggedIn: Boolean) {
        _isSignedIn.value = isLoggedIn

        // If logging out, clear user ID
        if (!isLoggedIn) {
            _currentUserId.value = null
        }
    }

    /**
     * Set user as logged in with a specific user ID
     */
    fun setLoggedInWithUserId(userId: String) {
        prefs.edit()
            .putString("user_id", userId)
            .apply()

        _isSignedIn.value = true
        _currentUserId.value = userId
    }

    /**
     * Quick login for testing/demo purposes
     */
    fun quickLoginForDemo() {
        val demoUserId = "demo_user_${System.currentTimeMillis()}"
        val demoEmail = "demo@example.com"

        saveUserData(demoUserId, demoEmail)
    }

    /**
     * Check if user is logged in based on stored preferences
     */
    fun isSignedIn(): Boolean {
        return getUserId() != null
    }

    /**
     * Get stored user ID
     */
    fun getUserId(): String? {
        return prefs.getString("user_id", null)
    }

    /**
     * Get stored user email
     */
    fun getUserEmail(): String? {
        return prefs.getString("user_email", null)
    }

    /**
     * Get all user data as a map
     */
    fun getUserData(): Map<String, String?> {
        return mapOf(
            "user_id" to getUserId(),
            "user_email" to getUserEmail()
        )
    }

    /**
     * Sign out and clear all user data
     */
    fun signOut() {
        prefs.edit().clear().apply()
        setLoggedIn(false)
        _currentUserId.value = null
    }

    /**
     * Check if user has any stored data
     */
    fun hasStoredData(): Boolean {
        return getUserId() != null || getUserEmail() != null
    }

    /**
     * Update just the user ID
     */
    fun updateUserId(newUserId: String) {
        prefs.edit()
            .putString("user_id", newUserId)
            .apply()

        _currentUserId.value = newUserId
    }

    /**
     * Update just the user email
     */
    fun updateUserEmail(newEmail: String) {
        prefs.edit()
            .putString("user_email", newEmail)
            .apply()
    }
}