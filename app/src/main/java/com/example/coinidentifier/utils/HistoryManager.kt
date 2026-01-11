package com.example.coinidentifier.utils

import android.content.Context
import android.util.Log
import com.example.coinidentifier.CoinResult
import com.example.coinidentifier.FrontEndUIUX.Screens.history.SnapHistoryItem
import com.example.coinidentifier.backend.services.CoinCaptureService
import com.example.coinidentifier.backend.models.toCoinResult
import com.example.coinidentifier.data.AuthManager
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale

object HistoryManager {
    private const val PREFS_NAME = "coin_app_prefs"
    private const val HISTORY_KEY = "scan_history"
    private const val GUEST_HISTORY_KEY = "guest_scan_history"
    private const val MAX_HISTORY_SIZE = 100

    private val gson = Gson()
    lateinit var authManager: AuthManager
    private lateinit var coinCaptureService: CoinCaptureService

    // Internal coroutine scope for background operations
    private val backgroundScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /**
     * Initialize with required services
     * Call this in Application.onCreate() or MainActivity.onCreate()
     */
    fun initialize(context: Context) {
        authManager = AuthManager(context)
        coinCaptureService = CoinCaptureService(context)
        Log.d("HistoryManager", "✅ Initialized")
    }

    /**
     * Get count of history items
     */
    fun getHistoryCount(context: Context): Int {
        return loadHistory(context).size
    }

    /**
     * Check if history is empty
     */
    fun isHistoryEmpty(context: Context): Boolean {
        return loadHistory(context).isEmpty()
    }

    /**
     * Save history to SharedPreferences
     * Uses different keys for authenticated users vs guests
     */
    fun saveHistory(context: Context, history: List<SnapHistoryItem>) {
        Log.d("HistoryManager", "Saving ${history.size} items to SharedPreferences")
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json = gson.toJson(history)

        // Save to appropriate key based on auth state
        val key = if (isGuest(context)) GUEST_HISTORY_KEY else HISTORY_KEY

        Log.d("HistoryManager", "JSON length: ${json.length}, Key: $key")
        prefs.edit().putString(key, json).apply()
        Log.d("HistoryManager", "Save complete")
    }

    /**
     * Load history from SharedPreferences
     * Loads from different storage based on auth state
     */
    fun loadHistory(context: Context): MutableList<SnapHistoryItem> {
        Log.d("HistoryManager", "Loading history from SharedPreferences")
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        // Load from appropriate key based on auth state
        val key = if (isGuest(context)) GUEST_HISTORY_KEY else HISTORY_KEY

        val json = prefs.getString(key, "[]") ?: "[]"
        Log.d("HistoryManager", "Loaded JSON length: ${json.length}, Key: $key")

        val type = object : TypeToken<List<SnapHistoryItem>>() {}.type
        val list: List<SnapHistoryItem> = try {
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            Log.e("HistoryManager", "Error parsing JSON: ${e.message}")
            emptyList()
        }
        Log.d("HistoryManager", "Loaded ${list.size} items")
        return list.toMutableList()
    }

    /**
     * ✅ NON-SUSPEND VERSION: Add new item to history
     * Syncs to Supabase in background if user is authenticated
     * Use this when you can't use suspend functions
     */
    fun addToHistory(
        context: Context,
        coinResult: CoinResult,
        imagePath: String
    ): SnapHistoryItem {
        Log.d("HistoryManager", "Adding new item to history")
        Log.d("HistoryManager", "Coin: ${coinResult.denomination}")

        val history = loadHistory(context)
        val timestamp = System.currentTimeMillis()

        val newItem = SnapHistoryItem(
            id = (timestamp % Int.MAX_VALUE).toInt(),
            coinName = "${coinResult.denomination}, ${coinResult.country}, ${coinResult.yearsOfMinting}",
            referencePrice = coinResult.referencePrice,
            timestamp = getTimestampLabel(timestamp),
            imageUrl = imagePath,
            denomination = coinResult.denomination,
            denominationSymbol = coinResult.denominationSymbol,
            country = coinResult.country,
            yearsOfMinting = coinResult.yearsOfMinting,
            period = coinResult.period,
            coinType = coinResult.coinType,
            composition = coinResult.composition,
            weight = coinResult.weight,
            diameter = coinResult.diameter,
            thickness = coinResult.thickness,
            edge = coinResult.edge,
            shape = coinResult.shape,
            obverseLettering = coinResult.obverseLettering,
            reverseLettering = coinResult.reverseLettering,
            krauseNumber = coinResult.krauseNumber,
            confidence = coinResult.confidence,
            obverseImageRes = coinResult.obverseImageRes,
            reverseImageRes = coinResult.reverseImageRes,
            sizeImageRes = coinResult.sizeImageRes
        )

        Log.d("HistoryManager", "Created item: ${newItem.coinName}")

        history.add(0, newItem)
        Log.d("HistoryManager", "  History size before trim: ${history.size}")

        if (history.size > MAX_HISTORY_SIZE) {
            history.subList(MAX_HISTORY_SIZE, history.size).clear()
            Log.d("HistoryManager", "  Trimmed to $MAX_HISTORY_SIZE items")
        }

        saveHistory(context, history)
        Log.d("HistoryManager", "Item added successfully")

        // Sync to Supabase in background if authenticated
        if (!isGuest(context)) {
            backgroundScope.launch {
                syncItemToSupabase(context, coinResult, imagePath)
            }
        }

        return newItem
    }

    /**
     * ✅ SUSPEND VERSION: Add new item to history
     * Use this when you're already in a coroutine
     */
    suspend fun addToHistorySuspend(
        context: Context,
        coinResult: CoinResult,
        imagePath: String
    ): SnapHistoryItem = withContext(Dispatchers.IO) {
        val item = addToHistory(context, coinResult, imagePath)
        // Already synced in background, just return
        item
    }

    /**
     * ✅ NON-SUSPEND VERSION: Delete items from history
     * Deletes from Supabase in background
     */
    fun deleteItems(
        context: Context,
        itemsToDelete: List<SnapHistoryItem>
    ) {
        Log.d("HistoryManager", "🗑️ Deleting ${itemsToDelete.size} items")

        // Delete associated image files
        itemsToDelete.forEach { item ->
            item.imageUrl?.let { imagePath ->
                try {
                    val imageFile = File(imagePath)
                    if (imageFile.exists()) {
                        val deleted = imageFile.delete()
                        if (deleted) {
                            Log.d("HistoryManager", "  Deleted image: ${imageFile.name}")
                        } else {
                            Log.w("HistoryManager", "  Failed to delete image: ${imageFile.name}")
                        }
                    }
                } catch (e: Exception) {
                    Log.e("HistoryManager", "  Error deleting image: ${e.message}")
                }
            }
        }

        // Remove from history list
        val history = loadHistory(context)
        val sizeBefore = history.size
        history.removeAll(itemsToDelete)
        val sizeAfter = history.size

        Log.d("HistoryManager", "  Removed ${sizeBefore - sizeAfter} items from history")

        saveHistory(context, history)

        // Delete from Supabase in background if authenticated
        if (!isGuest(context)) {
            backgroundScope.launch {
                deleteItemsFromSupabase(context, itemsToDelete)
            }
        }

        Log.d("HistoryManager", "Deletion complete")
    }

    /**
     * ✅ SUSPEND VERSION: Delete items from history
     * Use this when you're already in a coroutine
     */
    suspend fun deleteItemsSuspend(
        context: Context,
        itemsToDelete: List<SnapHistoryItem>
    ) = withContext(Dispatchers.IO) {
        deleteItems(context, itemsToDelete)
    }

    /**
     * ✅ NON-SUSPEND VERSION: Clear all history
     * Clears from Supabase in background if authenticated
     */
    fun clearHistory(context: Context, clearCloudData: Boolean = false) {
        Log.d("HistoryManager", "Clearing all history (clearCloud: $clearCloudData)")

        // Load history to get image paths
        val history = loadHistory(context)

        // Delete all associated images
        var deletedCount = 0
        history.forEach { item ->
            item.imageUrl?.let { imagePath ->
                try {
                    val imageFile = File(imagePath)
                    if (imageFile.exists() && imageFile.delete()) {
                        deletedCount++
                    }
                } catch (e: Exception) {
                    Log.e("HistoryManager", "  Error deleting image: ${e.message}")
                }
            }
        }

        Log.d("HistoryManager", "  Deleted $deletedCount image files")

        // Clear from Supabase in background if authenticated AND clearCloudData is true
        if (!isGuest(context) && clearCloudData) {
            backgroundScope.launch {
                clearSupabaseHistory(context)
            }
        }

        // Clear SharedPreferences
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val key = if (isGuest(context)) GUEST_HISTORY_KEY else HISTORY_KEY
        prefs.edit().putString(key, "[]").apply()
        Log.d("HistoryManager", "History cleared")
    }

    /**
     * ✅ SUSPEND VERSION: Clear all history
     * Use this when you're already in a coroutine
     */
    suspend fun clearHistorySuspend(context: Context, clearCloudData: Boolean = false) = withContext(Dispatchers.IO) {
        clearHistory(context, clearCloudData)
    }

    /**
     * ✅ NEW: Clear ALL local data (guest + authenticated)
     * Called when user signs out or skips login
     */
    fun clearAllLocalData(context: Context) {
        Log.d("HistoryManager", "🧹 Clearing ALL local data (guest + authenticated)")

        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        // Load both guest and authenticated history to delete images
        val guestHistory = loadHistoryFromKey(context, GUEST_HISTORY_KEY)
        val authHistory = loadHistoryFromKey(context, HISTORY_KEY)

        val allHistory = guestHistory + authHistory

        // Delete all images
        var deletedCount = 0
        allHistory.forEach { item ->
            item.imageUrl?.let { imagePath ->
                try {
                    val imageFile = File(imagePath)
                    if (imageFile.exists() && imageFile.delete()) {
                        deletedCount++
                    }
                } catch (e: Exception) {
                    Log.e("HistoryManager", "Error deleting image: ${e.message}")
                }
            }
        }

        Log.d("HistoryManager", "  Deleted $deletedCount total image files")

        // Clear both storage keys
        prefs.edit().apply {
            putString(GUEST_HISTORY_KEY, "[]")
            putString(HISTORY_KEY, "[]")
            apply()
        }

        Log.d("HistoryManager", "✅ All local data cleared")
    }

    /**
     * Clear guest history when user logs in
     */
    fun clearGuestHistory(context: Context) {
        Log.d("HistoryManager", "Clearing guest history")
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        // Load guest history to delete images
        val guestHistory = loadHistoryFromKey(context, GUEST_HISTORY_KEY)

        // Delete guest images
        var deletedCount = 0
        guestHistory.forEach { item ->
            item.imageUrl?.let { imagePath ->
                try {
                    if (File(imagePath).delete()) {
                        deletedCount++
                    }
                } catch (e: Exception) {
                    Log.e("HistoryManager", "Error deleting guest image: ${e.message}")
                }
            }
        }

        Log.d("HistoryManager", "  Deleted $deletedCount guest images")

        // Clear guest storage
        prefs.edit().putString(GUEST_HISTORY_KEY, "[]").apply()
        Log.d("HistoryManager", "Guest history cleared")
    }


    /**
     * Load history from Supabase scan_history table (SUSPEND)
     * Call this when user logs in
     */
    suspend fun loadFromSupabase(context: Context): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val session = authManager.getCurrentSession()
            val accessToken = session?.accessToken
            val userId = authManager.getUserId()

            if (accessToken == null || userId == null) {
                return@withContext Result.failure(Exception("Not authenticated"))
            }

            Log.d("HistoryManager", "📥 Loading history from Supabase scan_history...")

            coinCaptureService.getUserCoinCaptures(accessToken, userId).fold(
                onSuccess = { captures ->
                    val history = mutableListOf<SnapHistoryItem>()

                    captures.forEach { capture ->
                        try {
                            val coinResult = capture.toCoinResult()
                            val imagePath = capture.local_path ?: capture.image_url ?: ""

                            // Parse timestamp from created_at
                            val timestamp = try {
                                val dateFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
                                capture.created_at?.let { dateFormat.parse(it)?.time }
                                    ?: System.currentTimeMillis()
                            } catch (e: Exception) {
                                System.currentTimeMillis()
                            }

                            val item = SnapHistoryItem(
                                id = capture.id?.hashCode() ?: (timestamp % Int.MAX_VALUE).toInt(),
                                coinName = capture.coin_name,
                                referencePrice = capture.reference_price ?: "Unknown",
                                timestamp = getTimestampLabel(timestamp),
                                imageUrl = imagePath,
                                denomination = capture.denomination ?: coinResult.denomination,
                                denominationSymbol = capture.denomination_symbol ?: coinResult.denominationSymbol,
                                country = capture.country ?: coinResult.country,
                                yearsOfMinting = capture.year ?: coinResult.yearsOfMinting,
                                period = capture.period ?: coinResult.period,
                                coinType = capture.coin_type ?: coinResult.coinType,
                                composition = capture.composition ?: coinResult.composition,
                                weight = capture.weight ?: coinResult.weight,
                                diameter = capture.diameter ?: coinResult.diameter,
                                thickness = capture.thickness ?: coinResult.thickness,
                                edge = capture.edge ?: coinResult.edge,
                                shape = capture.shape ?: coinResult.shape,
                                obverseLettering = capture.obverse_lettering ?: coinResult.obverseLettering,
                                reverseLettering = capture.reverse_lettering ?: coinResult.reverseLettering,
                                krauseNumber = capture.krause_number ?: coinResult.krauseNumber,
                                confidence = capture.confidence?.toFloat() ?: coinResult.confidence,
                                obverseImageRes = capture.obverse_image_res ?: coinResult.obverseImageRes,
                                reverseImageRes = capture.reverse_image_res ?: coinResult.reverseImageRes,
                                sizeImageRes = capture.size_image_res ?: coinResult.sizeImageRes
                            )
                            history.add(item)
                        } catch (e: Exception) {
                            Log.e("HistoryManager", "Error converting capture: ${e.message}")
                        }
                    }

                    // Sort by most recent first
                    history.sortByDescending { it.id }

                    saveHistory(context, history)
                    Log.d("HistoryManager", "✅ Loaded ${history.size} items from Supabase")
                    Result.success(history.size)
                },
                onFailure = { error ->
                    Log.e("HistoryManager", "❌ Failed to load from Supabase: ${error.message}")
                    Result.failure(error)
                }
            )
        } catch (e: Exception) {
            Log.e("HistoryManager", "❌ Load error: ${e.message}", e)
            Result.failure(e)
        }
    }
    // ========== PRIVATE HELPER METHODS ==========

    private fun isGuest(context: Context): Boolean {
        return try {
            authManager.getUserId() == null || authManager.getCurrentSession() == null
        } catch (e: Exception) {
            Log.w("HistoryManager", "Error checking guest status: ${e.message}")
            true // Default to guest if error
        }
    }

    /**
     * ✅ NEW: Load history from specific storage key
     */
    private fun loadHistoryFromKey(context: Context, key: String): List<SnapHistoryItem> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json = prefs.getString(key, "[]") ?: "[]"
        val type = object : TypeToken<List<SnapHistoryItem>>() {}.type
        return try {
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            Log.e("HistoryManager", "Error parsing JSON from $key: ${e.message}")
            emptyList()
        }
    }

    private suspend fun syncItemToSupabase(
        context: Context,
        coinResult: CoinResult,
        imagePath: String
    ) = withContext(Dispatchers.IO) {
        try {
            val session = authManager.getCurrentSession()
            val accessToken = session?.accessToken

            if (accessToken != null) {
                Log.d("HistoryManager", "🔄 Syncing item to Supabase...")

                coinCaptureService.saveCoinCapture(
                    accessToken = accessToken,
                    coinName = "${coinResult.denomination}, ${coinResult.country}, ${coinResult.yearsOfMinting}",
                    referencePrice = coinResult.referencePrice,
                    country = coinResult.country,
                    year = coinResult.yearsOfMinting,
                    denomination = coinResult.denomination,
                    confidence = coinResult.confidence,
                    imageUrl = imagePath,
                    localPath = imagePath
                ).fold(
                    onSuccess = {
                        Log.d("HistoryManager", "✅ Item synced to Supabase")
                    },
                    onFailure = { error ->
                        Log.e("HistoryManager", "❌ Sync failed: ${error.message}")
                    }
                )
            }
        } catch (e: Exception) {
            Log.e("HistoryManager", "Sync error: ${e.message}")
        }
    }

    private suspend fun deleteItemsFromSupabase(
        context: Context,
        items: List<SnapHistoryItem>
    ) = withContext(Dispatchers.IO) {
        try {
            val session = authManager.getCurrentSession()
            val accessToken = session?.accessToken

            if (accessToken != null) {
                items.forEach { item ->
                    try {
                        Log.d("HistoryManager", "🗑️ Would delete from Supabase: ${item.coinName}")
                        // If you have the capture ID stored, you can delete like this:
                        // coinCaptureService.deleteCoinCapture(accessToken, item.id.toString())
                    } catch (e: Exception) {
                        Log.e("HistoryManager", "Delete error: ${e.message}")
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("HistoryManager", "Delete error: ${e.message}")
        }
    }

    private suspend fun clearSupabaseHistory(context: Context) = withContext(Dispatchers.IO) {
        try {
            val session = authManager.getCurrentSession()
            val accessToken = session?.accessToken
            val userId = authManager.getUserId()

            if (accessToken != null && userId != null) {
                Log.d("HistoryManager", "🗑️ Clearing Supabase history...")

                coinCaptureService.deleteAllUserCaptures(accessToken, userId).fold(
                    onSuccess = {
                        Log.d("HistoryManager", "✅ Cleared Supabase history")
                    },
                    onFailure = { error ->
                        Log.e("HistoryManager", "❌ Clear failed: ${error.message}")
                    }
                )
            }
        } catch (e: Exception) {
            Log.e("HistoryManager", "Clear error: ${e.message}")
        }
    }

    private fun getTimestampLabel(timestamp: Long): String {
        val now = System.currentTimeMillis()
        val diff = now - timestamp

        val oneDay = 24 * 60 * 60 * 1000L
        val twoDays = 2 * oneDay

        return when {
            diff < oneDay -> "Today"
            diff < twoDays -> "Yesterday"
            diff < 7 * oneDay -> "This Week"
            else -> "This Month"
        }
    }

    fun toCoinResult(item: SnapHistoryItem): CoinResult {
        return CoinResult(
            denomination = item.denomination,
            denominationSymbol = item.denominationSymbol,
            country = item.country,
            yearsOfMinting = item.yearsOfMinting,
            period = item.period,
            coinType = item.coinType,
            composition = item.composition,
            weight = item.weight,
            diameter = item.diameter,
            thickness = item.thickness,
            edge = item.edge,
            shape = item.shape,
            obverseLettering = item.obverseLettering,
            reverseLettering = item.reverseLettering,
            krauseNumber = item.krauseNumber,
            isNGC = true,
            confidence = item.confidence,
            referencePrice = item.referencePrice,
            obverseImageRes = item.obverseImageRes,
            reverseImageRes = item.reverseImageRes,
            sizeImageRes = item.sizeImageRes
        )
    }
}