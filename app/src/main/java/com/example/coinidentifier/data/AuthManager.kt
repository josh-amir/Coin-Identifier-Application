package com.example.coinidentifier.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AuthSession(
    val userId: String,
    val email: String? = null,
    val accessToken: String? = null,
    val refreshToken: String? = null
)

class AuthManager(private val context: Context) {

    companion object {
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
        private const val KEY_SESSION_EXPIRY = "session_expiry"
    }

    private val prefs: SharedPreferences =
        context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)

    private val _isSignedIn = MutableStateFlow(isSignedIn())
    val isSignedIn: StateFlow<Boolean> = _isSignedIn.asStateFlow()

    private val _currentUserId = MutableStateFlow(getUserId())
    val currentUserId: StateFlow<String?> = _currentUserId.asStateFlow()

    /**
     * Save user session data
     */
    fun saveSession(
        userId: String,
        email: String? = null,
        accessToken: String? = null,
        refreshToken: String? = null,
        expiresIn: Long? = null
    ) {
        val editor = prefs.edit()
            .putString(KEY_USER_ID, userId)

        email?.let { editor.putString(KEY_USER_EMAIL, it) }
        accessToken?.let { editor.putString(KEY_ACCESS_TOKEN, it) }
        refreshToken?.let { editor.putString(KEY_REFRESH_TOKEN, it) }

        expiresIn?.let {
            val expiryTime = System.currentTimeMillis() + (it * 1000)
            editor.putLong(KEY_SESSION_EXPIRY, expiryTime)
        }

        editor.apply()

        setLoggedIn(true)
        _currentUserId.value = userId
    }

    /**
     * Get current session including access token
     */
    fun getCurrentSession(): AuthSession? {
        val userId = prefs.getString(KEY_USER_ID, null) ?: return null

        // Check if session is expired
        val expiryTime = prefs.getLong(KEY_SESSION_EXPIRY, 0L)
        if (expiryTime > 0 && System.currentTimeMillis() > expiryTime) {
            // Session expired, clear tokens
            clearTokens()
            return null
        }

        return AuthSession(
            userId = userId,
            email = prefs.getString(KEY_USER_EMAIL, null),
            accessToken = prefs.getString(KEY_ACCESS_TOKEN, null),
            refreshToken = prefs.getString(KEY_REFRESH_TOKEN, null)
        )
    }

    /**
     * Update access token
     */
    fun updateAccessToken(newAccessToken: String, expiresIn: Long? = null) {
        prefs.edit()
            .putString(KEY_ACCESS_TOKEN, newAccessToken)
            .apply()

        expiresIn?.let {
            val expiryTime = System.currentTimeMillis() + (it * 1000)
            prefs.edit()
                .putLong(KEY_SESSION_EXPIRY, expiryTime)
                .apply()
        }
    }

    /**
     * Clear only tokens while keeping user ID and email
     */
    fun clearTokens() {
        prefs.edit()
            .remove(KEY_ACCESS_TOKEN)
            .remove(KEY_REFRESH_TOKEN)
            .remove(KEY_SESSION_EXPIRY)
            .apply()
    }

    /**
     * Check if user has a valid session (has userId AND accessToken)
     */
    fun hasValidSession(): Boolean {
        return getCurrentSession()?.accessToken != null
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

        saveSession(
            userId = demoUserId,
            email = demoEmail,
            accessToken = "demo_access_token_${System.currentTimeMillis()}"
        )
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
        return prefs.getString(KEY_USER_ID, null)
    }

    /**
     * Get stored user email
     */
    fun getUserEmail(): String? {
        return prefs.getString(KEY_USER_EMAIL, null)
    }

    /**
     * Get stored access token
     */
    fun getAccessToken(): String? {
        return prefs.getString(KEY_ACCESS_TOKEN, null)
    }

    /**
     * Get all user data as a map
     */
    fun getUserData(): Map<String, String?> {
        return mapOf(
            KEY_USER_ID to getUserId(),
            KEY_USER_EMAIL to getUserEmail(),
            KEY_ACCESS_TOKEN to getAccessToken()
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
            .putString(KEY_USER_ID, newUserId)
            .apply()

        _currentUserId.value = newUserId
    }

    /**
     * Update just the user email
     */
    fun updateUserEmail(newEmail: String) {
        prefs.edit()
            .putString(KEY_USER_EMAIL, newEmail)
            .apply()
    }
}