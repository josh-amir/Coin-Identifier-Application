package com.example.coinidentifier.backend.services

import android.content.Context
import android.util.Log
import com.example.coinidentifier.backend.models.toCoinResult
import com.example.coinidentifier.data.AuthManager
import com.example.coinidentifier.utils.HistoryManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Locale

class HistorySyncService(private val context: Context) {

    private val coinCaptureService = CoinCaptureService(context)
    private val authManager = AuthManager(context)
    private val TAG = "HistorySyncService"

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
                Log.w(TAG, "⚠️ No auth session - skipping sync")
                return@withContext Result.failure(Exception("Not authenticated"))
            }

            Log.d(TAG, "🔄 Starting cloud sync from scan_history table...")

            // Fetch captures from Supabase scan_history table
            val result = coinCaptureService.getUserCoinCaptures(accessToken, userId)

            result.fold(
                onSuccess = { captures ->
                    Log.d(TAG, "📦 Received ${captures.size} records from cloud")

                    // Get current history
                    val currentHistory = HistoryManager.loadHistory(context)
                    Log.d(TAG, "📱 Current local history: ${currentHistory.size} items")

                    // Merge: Add cloud captures that aren't already in local history
                    var syncedCount = 0

                    captures.forEach { capture ->
                        try {
                            val coinResult = capture.toCoinResult()
                            val imagePath = capture.local_path ?: capture.image_url ?: ""

                            // Check if this capture already exists in history
                            // Match by coin name and timestamp to avoid duplicates
                            val exists = currentHistory.any { historyItem ->
                                historyItem.coinName == capture.coin_name &&
                                        historyItem.imageUrl == imagePath
                            }

                            if (!exists) {
                                Log.d(TAG, "  ➕ Adding: ${capture.coin_name}")

                                // Add to history using HistoryManager
                                HistoryManager.addToHistory(context, coinResult, imagePath)
                                syncedCount++
                            } else {
                                Log.d(TAG, "  ⏭️ Skipping duplicate: ${capture.coin_name}")
                            }
                        } catch (e: Exception) {
                            Log.e(TAG, "  ❌ Error processing capture: ${e.message}")
                        }
                    }

                    Log.d(TAG, "✅ Sync complete! Added $syncedCount new items")
                    Log.d(TAG, "📊 Total items now: ${HistoryManager.loadHistory(context).size}")

                    Result.success(syncedCount)
                },
                onFailure = { error ->
                    Log.e(TAG, "❌ Sync failed: ${error.message}")
                    Result.failure(error)
                }
            )
        } catch (e: Exception) {
            Log.e(TAG, "❌ Sync error: ${e.message}", e)
            Result.failure(e)
        }
    }

    /**
     * Push local history to cloud (useful for first-time sync after signup)
     */
    suspend fun pushToCloud(): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val session = authManager.getCurrentSession()
            val accessToken = session?.accessToken
            val userId = authManager.getUserId()

            if (accessToken == null || userId == null) {
                return@withContext Result.failure(Exception("Not authenticated"))
            }

            Log.d(TAG, "📤 Pushing local history to cloud...")

            val localHistory = HistoryManager.loadHistory(context)
            var pushedCount = 0

            localHistory.forEach { item ->
                try {
                    val coinResult = HistoryManager.toCoinResult(item)

                    coinCaptureService.saveCoinCapture(
                        accessToken = accessToken,
                        coinName = item.coinName,
                        referencePrice = item.referencePrice,
                        country = item.country,
                        year = item.yearsOfMinting,
                        denomination = item.denomination,
                        confidence = item.confidence,
                        imageUrl = item.imageUrl ?: "",
                        localPath = item.imageUrl ?: "",
                        coinResult = coinResult
                    ).fold(
                        onSuccess = {
                            pushedCount++
                            Log.d(TAG, "  ✅ Pushed: ${item.coinName}")
                        },
                        onFailure = { error ->
                            Log.e(TAG, "  ❌ Failed to push ${item.coinName}: ${error.message}")
                        }
                    )
                } catch (e: Exception) {
                    Log.e(TAG, "  ❌ Error pushing item: ${e.message}")
                }
            }

            Log.d(TAG, "✅ Push complete! Uploaded $pushedCount items")
            Result.success(pushedCount)

        } catch (e: Exception) {
            Log.e(TAG, "❌ Push error: ${e.message}", e)
            Result.failure(e)
        }
    }
}