package com.example.coinidentifier.backend.auth

import android.content.Context
import androidx.compose.runtime.mutableStateOf
import com.example.coinidentifier.utils.HistoryManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

object AuthState {
    data class AuthUser(
        val id: String,
        val email: String? = null
    )

    private val _currentUser = MutableStateFlow<AuthUser?>(null)

    var onHistorySynced: (() -> Unit)? = null
    val currentUser: StateFlow<AuthUser?> = _currentUser

    var onClearAllLocalData: (() -> Unit)? = null

    private var appContext: Context? = null

    // Callback for clearing UI list
    var onClearHistoryList: (() -> Unit)? = null

    /**
     * Initialize AuthState with application context
     */
    fun init(context: Context) {
        appContext = context.applicationContext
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