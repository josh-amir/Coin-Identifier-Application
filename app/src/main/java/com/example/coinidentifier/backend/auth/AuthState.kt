package com.example.coinidentifier.backend.auth

import android.content.Context
import android.util.Log
import androidx.compose.runtime.mutableStateOf
import com.example.coinidentifier.backend.services.HistorySyncService
import com.example.coinidentifier.utils.HistoryManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

object AuthState {
    private val TAG = "AuthState"

    data class AuthUser(
        val id: String,
        val email: String? = null
    )

    private val _currentUser = MutableStateFlow<AuthUser?>(null)
    val currentUser: StateFlow<AuthUser?> = _currentUser

    var onHistorySynced: (() -> Unit)? = null
    var onClearAllLocalData: (() -> Unit)? = null
    var onClearHistoryList: (() -> Unit)? = null

    private var appContext: Context? = null

    /**
     * Initialize AuthState with application context
     */
    fun init(context: Context) {
        appContext = context.applicationContext
    }

    /**
     * ✅ NEW: Call this when user successfully logs in
     * This will sync history from cloud
     */
    fun onLoginSuccess(context: Context, userId: String, email: String?) {
        setUser(AuthUser(id = userId, email = email))

        Log.d(TAG, "✅ User logged in: $email (ID: $userId)")

        // Sync history from cloud in background
        syncHistoryFromCloud(context)
    }

    /**
     * ✅ NEW: Sync history from cloud after login
     */
    private fun syncHistoryFromCloud(context: Context) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                Log.d(TAG, "🔄 Starting history sync from cloud...")

                val syncService = HistorySyncService(context)
                val result = syncService.syncFromCloud()

                result.fold(
                    onSuccess = { syncedCount ->
                        Log.d(TAG, "✅ History synced: $syncedCount new items added")

                        // Notify UI to reload history
                        onHistorySynced?.invoke()
                    },
                    onFailure = { error ->
                        Log.e(TAG, "❌ History sync failed: ${error.message}")
                        // Don't crash - user can still use the app
                    }
                )
            } catch (e: Exception) {
                Log.e(TAG, "❌ Sync error: ${e.message}", e)
            }
        }
    }

    fun setUser(user: AuthUser?) {
        _currentUser.value = user
        if (user != null) {
            UserAuthState.isLoggedIn.value = true
        }
    }

    /**
     * Clear user session and history (called on sign out)
     */
    fun clear(clearCloudData: Boolean = false) {
        val userId = _currentUser.value?.id
        _currentUser.value = null
        UserAuthState.reset()

        onClearAllLocalData?.invoke()

        // Clear UI list
        onClearHistoryList?.invoke()

        Log.d(TAG, "👋 User logged out (clearCloudData: $clearCloudData)")
    }

    /**
     * Clear user without deleting any data (for app restart)
     */
    fun clearUser() {
        _currentUser.value = null
        UserAuthState.isLoggedIn.value = false
    }

    object UserAuthState {
        var hasSkippedLogin = mutableStateOf(false)
        var isLoggedIn = mutableStateOf(false)

        fun isAuthenticated(): Boolean {
            return isLoggedIn.value || hasSkippedLogin.value
        }

        /**
         * Skip login - clears local data only
         */
        fun setSkippedLogin(skipped: Boolean) {
            hasSkippedLogin.value = skipped
            if (skipped) {
                // Clear all local data when skipping
                onClearAllLocalData?.invoke()
            }
        }

        fun clearSkippedLogin() {
            hasSkippedLogin.value = false
        }

        fun reset() {
            hasSkippedLogin.value = false
            isLoggedIn.value = false
        }
    }
}