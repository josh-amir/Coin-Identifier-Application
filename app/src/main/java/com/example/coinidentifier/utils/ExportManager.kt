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
            val fileName = "sinsilyo_history_${getTimestamp()}.csv"
            val file = File(context.getExternalFilesDir(null), fileName)

            val scanHistory = loadScanHistory()

            val csvData = buildString {
                // Header
                appendLine("ID,Coin Name,Reference Price,Timestamp")

                // Export scan history
                scanHistory.forEach { historyItem ->
                    appendLine("${historyItem.id},${historyItem.coinName},${historyItem.referencePrice},${historyItem.timestamp}")
                }

                // If no data, add a message
                if (scanHistory.isEmpty()) {
                    appendLine("0,No scan history found,,")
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
            val fileName = "sinsilyo_history_${getTimestamp()}.json"
            val file = File(context.getExternalFilesDir(null), fileName)

            val scanHistory = loadScanHistory()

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
                put("exportType", "Scan History")
                put("exportDate", getTimestamp())
                put("totalScans", scanHistory.size)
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
            val fileName = "sinsilyo_history_${getTimestamp()}.xlsx"
            val file = File(context.getExternalFilesDir(null), fileName)

            val scanHistory = loadScanHistory()

            val csvData = buildString {
                appendLine("ID,Coin Name,Reference Price,Timestamp")
                scanHistory.forEach { historyItem ->
                    appendLine("${historyItem.id},${historyItem.coinName},${historyItem.referencePrice},${historyItem.timestamp}")
                }
                if (scanHistory.isEmpty()) {
                    appendLine("0,No scan history found,,")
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
        // Collections removed from app - return empty array
        return JSONArray()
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

    private fun loadScanHistory(): List<SimpleScanHistory> {
        // Load scan history from SharedPreferences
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

    // Simple data class for export
    private data class SimpleScanHistory(
        val id: Int,
        val coinName: String,
        val referencePrice: String,
        val timestamp: String
    )
}
