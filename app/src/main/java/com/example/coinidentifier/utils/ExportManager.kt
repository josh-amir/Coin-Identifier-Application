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

    suspend fun exportToCSV(): Uri? = withContext(Dispatchers.IO) {
        try {
            val fileName = "barya_collection_${getTimestamp()}.csv"
            val file = File(context.getExternalFilesDir(null), fileName)

            // Sample CSV data - replace with actual database query
            val csvData = buildString {
                appendLine("Coin Name,Country,Year,Value,Currency,Date Added")
                appendLine("Philippine 1 Peso,Philippines,2020,1.00,PHP,2024-01-15")
                appendLine("US Quarter,United States,1999,0.25,USD,2024-01-20")
                // Add more data from your database here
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
            val fileName = "barya_collection_${getTimestamp()}.json"
            val file = File(context.getExternalFilesDir(null), fileName)

            // Sample JSON data - replace with actual database query
            val jsonArray = JSONArray()
            val coin1 = JSONObject().apply {
                put("name", "Philippine 1 Peso")
                put("country", "Philippines")
                put("year", 2020)
                put("value", 1.00)
                put("currency", "PHP")
                put("dateAdded", "2024-01-15")
            }
            jsonArray.put(coin1)

            val jsonObject = JSONObject().apply {
                put("exportDate", getTimestamp())
                put("totalCoins", 1)
                put("coins", jsonArray)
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
        // For now, export as CSV with .xlsx extension
        // You can add Apache POI library for proper Excel format
        try {
            val fileName = "barya_collection_${getTimestamp()}.xlsx"
            val file = File(context.getExternalFilesDir(null), fileName)

            val csvData = buildString {
                appendLine("Coin Name,Country,Year,Value,Currency,Date Added")
                appendLine("Philippine 1 Peso,Philippines,2020,1.00,PHP,2024-01-15")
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
            val fileName = "barya_backup_${getTimestamp()}.bak"
            val file = File(context.getExternalFilesDir(null), fileName)

            val backupData = JSONObject().apply {
                put("version", "1.0")
                put("backupDate", getTimestamp())
                put("settings", getSettingsBackup())
                put("coins", getCoinsBackup())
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
        val prefs = context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)
        return JSONObject().apply {
            put("soundEnabled", prefs.getBoolean("sound_enabled", true))
            put("autoSaveEnabled", prefs.getBoolean("auto_save_enabled", true))
            put("highQualityCamera", prefs.getBoolean("high_quality_camera", true))
            put("autoIdentify", prefs.getBoolean("auto_identify", false))
            put("showGrid", prefs.getBoolean("show_grid", false))
            put("notificationsEnabled", prefs.getBoolean("notifications_enabled", true))
            put("hapticFeedback", prefs.getBoolean("haptic_feedback", true))
            put("confidenceThreshold", prefs.getFloat("confidence_threshold", 0.7f).toDouble())
        }
    }

    private fun getCoinsBackup(): JSONArray {
        // Replace with actual database query
        return JSONArray()
    }
}

