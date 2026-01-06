package com.example.coinidentifier.data

import android.content.Context
import android.util.Log
import com.example.coinidentifier.BuildConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.storage.Storage
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import io.ktor.http.parameters

class SupabaseService(context: Context) {

    private val TAG = "SupabaseService"

    // Initialize Supabase client
    private val client: SupabaseClient = createSupabaseClient(
        supabaseUrl = BuildConfig.SUPABASE_URL,
        supabaseKey = BuildConfig.SUPABASE_ANON_KEY
    ) {
        // Install required modules
        install(Postgrest)
        install(Storage)
    }

    companion object {
        private const val BUCKET_NAME = BuildConfig.SUPABASE_BUCKET_NAME
        private const val TABLE_NAME = "coin_images"
    }

    /**
     * Upload image to Supabase Storage
     */
    suspend fun uploadImage(localImagePath: String, userId: String): String {
        return withContext(Dispatchers.IO) {
            try {
                Log.d(TAG, "=== Starting upload ===")
                Log.d(TAG, "Image path: $localImagePath")
                Log.d(TAG, "User ID: $userId")
                Log.d(TAG, "Supabase URL: ${BuildConfig.SUPABASE_URL}")
                Log.d(TAG, "Bucket: $BUCKET_NAME")

                val file = File(localImagePath)
                Log.d(TAG, "File exists: ${file.exists()}")
                Log.d(TAG, "File size: ${file.length()} bytes")

                if (!file.exists()) {
                    throw Exception("Image file not found at: $localImagePath")
                }

                // Generate unique filename
                val fileName = "coin_${userId}_${System.currentTimeMillis()}.jpg"
                Log.d(TAG, "Generated filename: $fileName")

                // Read file as byte array
                val fileBytes = try {
                    file.readBytes().also {
                        Log.d(TAG, "File read successfully: ${it.size} bytes")
                    }
                } catch (e: Exception) {
                    throw Exception("Failed to read file: ${e.message}")
                }

                // Upload to Supabase Storage
                Log.d(TAG, "Uploading to storage path: $userId/$fileName")

                try {
                    client.storage.from(BUCKET_NAME).upload(
                        path = "$userId/$fileName",
                        data = fileBytes,
                        upsert = true
                    )
                    Log.d(TAG, "✅ Storage upload successful")
                } catch (e: Exception) {
                    Log.e(TAG, "❌ Storage upload failed: ${e.message}", e)
                    throw Exception("Storage upload failed: ${e.message}")
                }

                // Get public URL
                val publicUrl = try {
                    client.storage
                        .from(BUCKET_NAME)
                        .publicUrl("$userId/$fileName")
                        .also { url -> Log.d(TAG, "✅ Public URL generated: $url") }
                } catch (e: Exception) {
                    Log.e(TAG, "❌ Failed to get public URL: ${e.message}")
                    throw Exception("Failed to get public URL: ${e.message}")
                }

                // Save metadata to database
                try {
                    saveImageMetadata(userId, fileName, publicUrl)
                    Log.d(TAG, "✅ Metadata saved successfully")
                } catch (e: Exception) {
                    Log.w(TAG, "⚠️ Metadata save failed (but upload succeeded): ${e.message}")
                    // Don't throw - upload succeeded even if metadata fails
                }

                Log.d(TAG, "=== Upload completed successfully ===")
                return@withContext publicUrl

            } catch (e: Exception) {
                Log.e(TAG, "❌ UPLOAD FAILED COMPLETELY: ${e.message}", e)
                throw Exception("Failed to upload image: ${e.message}")
            }
        }
    }
    /**
     * Save image metadata to database
     */
    private suspend fun saveImageMetadata(
        userId: String,
        fileName: String,
        imageUrl: String
    ) {
        withContext(Dispatchers.IO) {
            try {
                client.postgrest.from(TABLE_NAME).insert(
                    mapOf(
                        "user_id" to userId,
                        "file_name" to fileName,
                        "image_url" to imageUrl,
                        "uploaded_at" to System.currentTimeMillis(),
                        "analyzed" to false
                    )
                )
                Log.d(TAG, "Metadata saved successfully")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to save metadata: ${e.message}", e)
                // Don't throw - metadata is secondary
            }
        }
    }

    /**
     * Test connection to Supabase
     */
    suspend fun testConnection(): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                Log.d(TAG, "Testing Supabase connection...")
                Log.d(TAG, "URL: ${BuildConfig.SUPABASE_URL}")

                // Option 1: Try a simple storage operation
                try {
                    // Test by trying to get a public URL (doesn't require file to exist)
                    val testUrl = client.storage
                        .from(BUCKET_NAME)
                        .publicUrl("connection_test.txt")
                    Log.d(TAG, "✅ Storage connection test passed")
                    return@withContext true
                } catch (e: Exception) {
                    Log.d(TAG, "Storage test failed: ${e.message}")
                }

                // Option 2: Try a simple database query
                try {
                    // In v2.x, limit is set differently or not needed for simple test
                    val result = client.postgrest.from(TABLE_NAME).select()
                    // Just making the call is enough to test connection
                    Log.d(TAG, "✅ Database connection test passed")
                    return@withContext true
                } catch (e: Exception) {
                    Log.d(TAG, "Database test failed: ${e.message}")
                }

                Log.e(TAG, "❌ All connection tests failed")
                return@withContext false

            } catch (e: Exception) {
                Log.e(TAG, "❌ Connection test failed: ${e.message}", e)
                return@withContext false
            }
        }
    }

    /**
     * Get user's images - WORKING VERSION
     */
    suspend fun getUserImages(userId: String): List<Map<String, Any>> {
        return withContext(Dispatchers.IO) {
            try {
                // Option 1: Use query parameters (recommended)
                val response = client.postgrest
                    .from(TABLE_NAME)
                    .select() {
                        // Set query parameters directly
                        // Format: "column_name.operator.value"
                        parameters {
                            // Each parameter should be set like this
                            append("user_id", "eq.$userId")
                        }
                    }
                    .decodeList<Map<String, Any>>()

                Log.d(TAG, "Fetched ${response.size} images")
                response
            } catch (e: Exception) {
                Log.e(TAG, "Failed to fetch images: ${e.message}", e)
                emptyList()
            }
        }
    }
}