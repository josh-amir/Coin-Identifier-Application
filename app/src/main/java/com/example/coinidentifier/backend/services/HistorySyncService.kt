package com.example.coinidentifier.backend.services

import android.content.Context
import android.util.Log
import com.example.coinidentifier.data.AuthManager
import com.example.coinidentifier.data.toCoinResult
import com.example.coinidentifier.utils.HistoryManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class HistorySyncService(private val context: Context) {

    private val coinCaptureService = CoinCaptureService(context)
    private val authManager = AuthManager(context)

    /**
     * Sync captures from cloud to local history
     * Call this after successful login
     */
    suspend fun syncFromCloud(): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val session = authManager.getCurrentSession()
            val accessToken = session?.accessToken
            val userId = authManager.getUserId()

            if (accessToken == null || userId == null) {
                Log.w("HistorySync", "No auth session - skipping sync")
                return@withContext Result.failure(Exception("Not authenticated"))
            }

            Log.d("HistorySync", "🔄 Starting cloud sync...")

            // Fetch captures from Supabase
            val result = coinCaptureService.getUserCoinCaptures(accessToken, userId)

            result.fold(
                onSuccess = { captures ->
                    // Get current history
                    val currentHistory = HistoryManager.loadHistory(context)

                    // Merge: Add cloud captures that aren't already in local history
                    var syncedCount = 0

                    captures.forEach { capture ->
                        val coinResult = capture.toCoinResult()
                        val imagePath = capture.local_path ?: capture.image_url ?: ""

                        // Check if this capture already exists in history
                        val exists = currentHistory.any { historyItem ->
                            historyItem.denomination == coinResult.denomination &&
                                    historyItem.confidence == coinResult.confidence &&
                                    historyItem.imageUrl == imagePath
                        }

                        if (!exists) {
                            // Add to history using HistoryManager
                            HistoryManager.addToHistory(context, coinResult, imagePath)
                            syncedCount++
                        }
                    }

                    Log.d("HistorySync", "✅ Synced $syncedCount new captures from cloud")
                    Result.success(syncedCount)
                },
                onFailure = { error ->
                    Log.e("HistorySync", "❌ Sync failed: ${error.message}")
                    Result.failure(error)
                }
            )
        } catch (e: Exception) {
            Log.e("HistorySync", "❌ Sync error: ${e.message}", e)
            Result.failure(e)
        }
    }
}