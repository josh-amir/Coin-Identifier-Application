package com.example.coinidentifier.utils

import android.content.Context
import android.util.Log
import com.example.coinidentifier.CoinResult
import com.example.coinidentifier.FrontEndUIUX.Screens.history.SnapHistoryItem
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object HistoryManager {
    private const val PREFS_NAME = "coin_app_prefs"
    private const val HISTORY_KEY = "scan_history"
    private const val MAX_HISTORY_SIZE = 100

    // Save history to SharedPreferences
    fun saveHistory(context: Context, history: List<SnapHistoryItem>) {
        Log.d("HistoryManager", "💾 Saving ${history.size} items to SharedPreferences")
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val gson = Gson()
        val json = gson.toJson(history)
        Log.d("HistoryManager", "📄 JSON length: ${json.length}")
        prefs.edit().putString(HISTORY_KEY, json).apply()
        Log.d("HistoryManager", "✅ Save complete")
    }

    // Load history from SharedPreferences
    fun loadHistory(context: Context): MutableList<SnapHistoryItem> {
        Log.d("HistoryManager", "💾 Loading history from SharedPreferences")
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json = prefs.getString(HISTORY_KEY, "[]") ?: "[]"
        Log.d("HistoryManager", "📄 Loaded JSON length: ${json.length}")
        val gson = Gson()
        val type = object : TypeToken<List<SnapHistoryItem>>() {}.type
        val list: List<SnapHistoryItem> = try {
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            Log.e("HistoryManager", "❌ Error parsing JSON: ${e.message}")
            emptyList()
        }
        Log.d("HistoryManager", "✅ Loaded ${list.size} items")
        return list.toMutableList()
    }

    // ✅ UPDATED: Add new item to history WITH FULL COIN DATA
    fun addToHistory(
        context: Context,
        coinResult: CoinResult,
        imagePath: String
    ): SnapHistoryItem {
        Log.d("HistoryManager", "💾 Adding new item to history")
        Log.d("HistoryManager", "  Coin: ${coinResult.denomination}")

        val history = loadHistory(context)
        val timestamp = System.currentTimeMillis()

        // ✅ NOW STORES ALL COIN DATA
        val newItem = SnapHistoryItem(
            id = (timestamp % Int.MAX_VALUE).toInt(),
            coinName = "${coinResult.denomination}, ${coinResult.country}, ${coinResult.yearsOfMinting}",
            referencePrice = coinResult.referencePrice,
            timestamp = getTimestampLabel(timestamp),
            imageUrl = imagePath,

            // ✅ NEW: Store complete coin data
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

        Log.d("HistoryManager", "📦 Created item: ${newItem.coinName}")
        Log.d("HistoryManager", "   ID: ${newItem.id}")
        Log.d("HistoryManager", "   Price: ${newItem.referencePrice}")
        Log.d("HistoryManager", "   Composition: ${newItem.composition}")
        Log.d("HistoryManager", "   Timestamp: ${newItem.timestamp}")

        // Add to beginning (most recent first)
        history.add(0, newItem)
        Log.d("HistoryManager", "  History size before trim: ${history.size}")

        // Keep only last 100 items
        if (history.size > MAX_HISTORY_SIZE) {
            history.subList(MAX_HISTORY_SIZE, history.size).clear()
            Log.d("HistoryManager", "  Trimmed to $MAX_HISTORY_SIZE items")
        }

        saveHistory(context, history)
        Log.d("HistoryManager", "✅ Item added successfully")
        return newItem
    }

    // Delete items from history
    fun deleteItems(context: Context, itemsToDelete: List<SnapHistoryItem>) {
        Log.d("HistoryManager", "💾 Deleting ${itemsToDelete.size} items")
        val history = loadHistory(context)
        history.removeAll(itemsToDelete)
        saveHistory(context, history)
        Log.d("HistoryManager", "✅ Deletion complete")
    }

    // Clear all history
    fun clearHistory(context: Context) {
        Log.d("HistoryManager", "💾 Clearing all history")
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(HISTORY_KEY, "[]").apply()
        Log.d("HistoryManager", "✅ History cleared")
    }

    // Get timestamp label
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

    // ✅ NEW: Helper function to convert SnapHistoryItem back to CoinResult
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