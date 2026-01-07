package com.example.coinidentifier.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ExportManager(private val context: Context) {

    private val prefs = context.getSharedPreferences("coin_app_prefs", Context.MODE_PRIVATE)

    suspend fun exportToCSV(): Uri? = withContext(Dispatchers.IO) {
        try {
            val fileName = "sinsilyo_collection_${getTimestamp()}.csv"
            val file = File(context.getExternalFilesDir(null), fileName)

            val collections = loadCollections()
            val scanHistory = loadScanHistory()

            val csvData = buildString {
                // Header
                appendLine("Collection Name,Coin Name,Country,Year,Value,Currency,Date Added")

                // Export collections
                collections.forEach { collection ->
                    appendLine("${collection.name},${collection.coinCount} coins,,,,Stored,")
                }

                // Export scan history
                scanHistory.forEach { historyItem ->
                    appendLine("Scan History,${historyItem.coinName},,,,${historyItem.referencePrice},${historyItem.timestamp}")
                }

                // If no data, add a message
                if (collections.isEmpty() && scanHistory.isEmpty()) {
                    appendLine("No data,No collections or scan history found,,,,,")
                }
            }

            file.writeText(csvData)
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun exportToJSON(): Uri? = withContext(Dispatchers.IO) {
        try {
            val fileName = "sinsilyo_collection_${getTimestamp()}.json"
            val file = File(context.getExternalFilesDir(null), fileName)

            val collections = loadCollections()
            val scanHistory = loadScanHistory()

            val collectionsArray = JSONArray()
            collections.forEach { collection ->
                collectionsArray.put(JSONObject().apply {
                    put("id", collection.id)
                    put("name", collection.name)
                    put("coinCount", collection.coinCount)
                    put("iconColor", collection.iconColor.toString())
                })
            }

            val scanHistoryArray = JSONArray()
            scanHistory.forEach { historyItem ->
                scanHistoryArray.put(JSONObject().apply {
                    put("id", historyItem.id)
                    put("coinName", historyItem.coinName)
                    put("referencePrice", historyItem.referencePrice)
                    put("timestamp", historyItem.timestamp)
                })
            }

            val jsonObject = JSONObject().apply {
                put("appName", "Sinsilyo")
                put("exportDate", getTimestamp())
                put("totalCollections", collections.size)
                put("totalScans", scanHistory.size)
                put("collections", collectionsArray)
                put("scanHistory", scanHistoryArray)
            }

            file.writeText(jsonObject.toString(2))
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun exportToExcel(): Uri? = withContext(Dispatchers.IO) {
        // Export as CSV with .xlsx extension (can be opened in Excel)
        try {
            val fileName = "sinsilyo_collection_${getTimestamp()}.xlsx"
            val file = File(context.getExternalFilesDir(null), fileName)

            val collections = loadCollections()
            val scanHistory = loadScanHistory()

            val csvData = buildString {
                appendLine("Collection Name,Coin Name,Country,Year,Value,Currency,Date Added")
                collections.forEach { collection ->
                    appendLine("${collection.name},${collection.coinCount} coins,,,,Stored,")
                }
                scanHistory.forEach { historyItem ->
                    appendLine("Scan History,${historyItem.coinName},,,,${historyItem.referencePrice},${historyItem.timestamp}")
                }
                if (collections.isEmpty() && scanHistory.isEmpty()) {
                    appendLine("No data,No collections or scan history found,,,,,")
                }
            }

            file.writeText(csvData)
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun createBackup(): Uri? = withContext(Dispatchers.IO) {
        try {
            val fileName = "sinsilyo_backup_${getTimestamp()}.bak"
            val file = File(context.getExternalFilesDir(null), fileName)

            val backupData = JSONObject().apply {
                put("version", "1.0")
                put("appName", "Sinsilyo")
                put("backupDate", getTimestamp())
                put("settings", getSettingsBackup())
                put("collections", getCollectionsBackup())
                put("scanHistory", getScanHistoryBackup())
            }

            file.writeText(backupData.toString(2))
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun restoreBackup(uri: Uri): Boolean = withContext(Dispatchers.IO) {
        try {
            val inputStream = context.contentResolver.openInputStream(uri)
            val content = inputStream?.bufferedReader()?.use { it.readText() }
            inputStream?.close()

            if (content != null) {
                val backupData = JSONObject(content)
                // Restore settings and data here
                return@withContext true
            }
            false
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun shareFile(uri: Uri, mimeType: String) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share via"))
    }

    private fun getTimestamp(): String {
        return SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
    }

    private fun getSettingsBackup(): JSONObject {
        val settingsPrefs = context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)
        return JSONObject().apply {
            put("soundEnabled", settingsPrefs.getBoolean("sound_enabled", true))
            put("autoSaveEnabled", settingsPrefs.getBoolean("auto_save_enabled", true))
            put("showGrid", settingsPrefs.getBoolean("show_grid", false))
            put("notificationsEnabled", settingsPrefs.getBoolean("notifications_enabled", true))
            put("hapticFeedback", settingsPrefs.getBoolean("haptic_feedback", true))
            put("ttsEnabled", settingsPrefs.getBoolean("tts_enabled", true))
            put("darkMode", settingsPrefs.getBoolean("dark_mode_key", false))
            put("currency", prefs.getString("currency", "PHP") ?: "PHP")
            put("language", settingsPrefs.getString("app_language", "en") ?: "en")
        }
    }

    private fun getCollectionsBackup(): JSONArray {
        val collections = loadCollections()
        val jsonArray = JSONArray()
        collections.forEach { collection ->
            jsonArray.put(JSONObject().apply {
                put("id", collection.id)
                put("name", collection.name)
                put("coinCount", collection.coinCount)
                put("iconColor", collection.iconColor.toString())
            })
        }
        return jsonArray
    }

    private fun getScanHistoryBackup(): JSONArray {
        val scanHistory = loadScanHistory()
        val jsonArray = JSONArray()
        scanHistory.forEach { historyItem ->
            jsonArray.put(JSONObject().apply {
                put("id", historyItem.id)
                put("coinName", historyItem.coinName)
                put("referencePrice", historyItem.referencePrice)
                put("timestamp", historyItem.timestamp)
            })
        }
        return jsonArray
    }

    private fun loadCollections(): List<SimpleCollection> {
        val collectionsJson = prefs.getString("saved_collections", null)
        return if (collectionsJson.isNullOrEmpty()) {
            emptyList()
        } else {
            try {
                collectionsJson.split("|||").mapNotNull { collectionStr ->
                    try {
                        val parts = collectionStr.split(",")
                        SimpleCollection(
                            id = parts[0].toInt(),
                            name = parts[1],
                            coinCount = parts[2].toInt(),
                            iconColor = parts[3]
                        )
                    } catch (e: Exception) {
                        null
                    }
                }
            } catch (e: Exception) {
                emptyList()
            }
        }
    }

    private fun loadScanHistory(): List<SimpleScanHistory> {
        // Load scan history from SharedPreferences
        // For now, return empty list - will be populated when backend adds scan saving
        val historyJson = prefs.getString("scan_history", null)
        return if (historyJson.isNullOrEmpty()) {
            emptyList()
        } else {
            try {
                val historyArray = JSONArray(historyJson)
                List(historyArray.length()) { i ->
                    val item = historyArray.getJSONObject(i)
                    SimpleScanHistory(
                        id = item.getInt("id"),
                        coinName = item.getString("coinName"),
                        referencePrice = item.getString("referencePrice"),
                        timestamp = item.getString("timestamp")
                    )
                }
            } catch (e: Exception) {
                emptyList()
            }
        }
    }

    // Simple data classes for export
    private data class SimpleCollection(
        val id: Int,
        val name: String,
        val coinCount: Int,
        val iconColor: String
    )

    private data class SimpleScanHistory(
        val id: Int,
        val coinName: String,
        val referencePrice: String,
        val timestamp: String
    )
}
