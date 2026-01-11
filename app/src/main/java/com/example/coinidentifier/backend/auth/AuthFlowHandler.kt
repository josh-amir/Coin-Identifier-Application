package com.example.coinidentifier.backend.auth

import android.content.Context
import android.util.Log
import com.example.coinidentifier.data.AuthManager
import com.example.coinidentifier.utils.HistoryManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Simplified AuthFlowHandler that manages authentication state changes
 * and history synchronization
 */
class AuthFlowHandler(private val context: Context) {

    private val authManager = AuthManager(context)

    /**
     * Handle user login
     * 1. Clear guest history
     * 2. Load user's history from Supabase
     */
    suspend fun handleLogin(): Result<String> = withContext(Dispatchers.IO) {
        try {
            Log.d("AuthFlow", "📥 Handling login...")

            // Step 1: Clear guest history (and delete guest images)
            HistoryManager.clearGuestHistory(context)
            Log.d("AuthFlow", "✅ Guest history cleared")

            // Step 2: Load user's history from Supabase
            val loadResult = HistoryManager.loadFromSupabase(context)

            loadResult.fold(
                onSuccess = { count ->
                    Log.d("AuthFlow", "✅ Loaded $count items from Supabase")
                    Result.success("Successfully loaded $count items from cloud")
                },
                onFailure = { error ->
                    Log.e("AuthFlow", "⚠️ Failed to load from Supabase: ${error.message}")
                    // Don't fail login if cloud sync fails
                    Result.success("Logged in (cloud sync pending)")
                }
            )
        } catch (e: Exception) {
            Log.e("AuthFlow", "❌ Login flow error: ${e.message}", e)
            Result.failure(e)
        }
    }

    /**
     * Handle user logout
     * 1. Clear local authenticated history
     * (Note: Items are already synced in real-time, so no need to sync again)
     */
    suspend fun handleLogout(): Result<String> = withContext(Dispatchers.IO) {
        try {
            Log.d("AuthFlow", "📤 Handling logout...")

            // Clear local history (authenticated user's data)
            HistoryManager.clearHistory(context)
            Log.d("AuthFlow", "✅ Local history cleared")

            Result.success("Logged out successfully")
        } catch (e: Exception) {
            Log.e("AuthFlow", "❌ Logout flow error: ${e.message}", e)
            Result.failure(e)
        }
    }

    /**
     * Handle guest mode
     * Just ensures HistoryManager is initialized
     */
    fun handleGuestMode() {
        Log.d("AuthFlow", "👤 Entering guest mode")
        // Guest history is automatically loaded from GUEST_HISTORY_KEY
        Log.d("AuthFlow", "✅ Guest mode ready")
    }
}