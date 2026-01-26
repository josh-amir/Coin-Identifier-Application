package com.example.coinidentifier.backend.services

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import com.example.coinidentifier.BuildConfig
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File

class SupabaseService(context: Context) {

    private val TAG = "SupabaseService"

    // Use centralized client
    private val client = SupabaseManager.client

    companion object {
        private const val BUCKET_NAME = BuildConfig.SUPABASE_BUCKET_NAME
        private const val CAPTURES_TABLE = "coin_captures"  // ✅ Use your existing table
        private const val IMAGES_TABLE = "coin_images"      // Keep for backward compatibility
    }

    /**
     * Upload image to Supabase Storage
     */
    suspend fun uploadImage(localImagePath: String, userId: String): String {
        return withContext(Dispatchers.IO) {
            try {
                val session = client.auth.currentSessionOrNull()
                if (session == null) {
                    Log.w(TAG, "⚠️ User not authenticated - attempting anonymous upload")
                }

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

                // Compress image to reduce upload size
                val compressedBytes = try {
                    val bitmap = BitmapFactory.decodeFile(localImagePath)
                    val baos = ByteArrayOutputStream()
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 85, baos)
                    val bytes = baos.toByteArray()
                    Log.d(TAG, "Original size: ${file.length()}, Compressed size: ${bytes.size}")
                    bytes
                } catch (e: Exception) {
                    Log.w(TAG, "Compression failed, using original bytes: ${e.message}")
                    file.readBytes()
                }

                // Upload to Supabase Storage with retries
                Log.d(TAG, "Uploading to storage path: $userId/$fileName")

                var attempts = 0
                val maxAttempts = 3
                var lastError: Exception? = null

                while (attempts < maxAttempts) {
                    attempts++
                    try {
                        client.storage.from(BUCKET_NAME).upload(
                            path = "$userId/$fileName",
                            data = compressedBytes,
                            upsert = true
                        )
                        Log.d(TAG, "✅ Storage upload successful on attempt $attempts")
                        lastError = null
                        break
                    } catch (e: Exception) {
                        lastError = e
                        Log.e(TAG, "❌ Storage upload failed (attempt $attempts): ${e.message}", e)
                        if (attempts < maxAttempts) {
                            val delayMs = attempts * 1500L
                            Log.d(TAG, "⏳ Retrying in ${delayMs}ms...")
                            delay(delayMs)
                        }
                    }
                }

                if (lastError != null) {
                    throw Exception("Storage upload failed after $maxAttempts attempts: ${lastError.message}")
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

                // ✅ OPTIONAL: Save basic metadata to coin_images table
                // (Your CoinCaptureService will save full metadata to coin_captures)
                try {
                    saveBasicImageMetadata(userId, fileName, publicUrl)
                    Log.d(TAG, "✅ Basic metadata saved to coin_images")
                } catch (e: Exception) {
                    Log.w(TAG, "⚠️ Basic metadata save failed (but upload succeeded): ${e.message}")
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
     * Save basic image metadata to coin_images table
     * (Separate from full coin_captures metadata)
     */
    private suspend fun saveBasicImageMetadata(
        userId: String,
        fileName: String,
        imageUrl: String
    ) {
        withContext(Dispatchers.IO) {
            try {
                client.postgrest.from(IMAGES_TABLE).insert(
                    mapOf(
                        "user_id" to userId,
                        "file_name" to fileName,
                        "image_url" to imageUrl,
                        "uploaded_at" to System.currentTimeMillis(),
                        "analyzed" to false
                    )
                )
                Log.d(TAG, "Basic metadata saved to coin_images")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to save basic metadata: ${e.message}", e)
                // Don't throw - this is optional
            }
        }
    }

    /**
     * ✅ NEW: Fetch user's coin captures from coin_captures table
     * Used for history sync
     */
    suspend fun getUserCoinCaptures(userId: String): List<Map<String, Any>> {
        return withContext(Dispatchers.IO) {
            try {
                val response = client.postgrest
                    .from(CAPTURES_TABLE)
                    .select() {
                        filter {
                            eq("user_id", userId)
                        }
                    }
                    .decodeList<Map<String, Any>>()

                Log.d(TAG, "✅ Fetched ${response.size} coin captures for user $userId")
                response
            } catch (e: Exception) {
                Log.e(TAG, "❌ Failed to fetch coin captures: ${e.message}", e)
                emptyList()
            }
        }
    }

    /**
     * ✅ NEW: Delete coin capture from both tables
     */
    suspend fun deleteCoinCapture(captureId: String, userId: String): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                // Delete from coin_captures table
                client.postgrest
                    .from(CAPTURES_TABLE)
                    .delete {
                        filter {
                            eq("id", captureId)
                            eq("user_id", userId)
                        }
                    }

                Log.d(TAG, "✅ Coin capture deleted successfully")
                true
            } catch (e: Exception) {
                Log.e(TAG, "❌ Failed to delete coin capture: ${e.message}", e)
                false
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

                // Test storage connection
                try {
                    val testUrl = client.storage
                        .from(BUCKET_NAME)
                        .publicUrl("connection_test.txt")
                    Log.d(TAG, "✅ Storage connection test passed")
                    return@withContext true
                } catch (e: Exception) {
                    Log.d(TAG, "Storage test failed: ${e.message}")
                }

                // Test database connection
                try {
                    client.postgrest.from(CAPTURES_TABLE).select()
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
     * Get user's images from coin_images table
     */
    suspend fun getUserImages(userId: String): List<Map<String, Any>> {
        return withContext(Dispatchers.IO) {
            try {
                val response = client.postgrest
                    .from(IMAGES_TABLE)
                    .select() {
                        filter {
                            eq("user_id", userId)
                        }
                    }
                    .decodeList<Map<String, Any>>()

                Log.d(TAG, "Fetched ${response.size} images for user $userId")
                response
            } catch (e: Exception) {
                Log.e(TAG, "Failed to fetch images: ${e.message}", e)
                emptyList()
            }
        }
    }

    /**
     * Delete image from storage and coin_images table
     */
    suspend fun deleteImage(userId: String, fileName: String): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                // Delete from storage
                client.storage
                    .from(BUCKET_NAME)
                    .delete("$userId/$fileName")

                // Delete from coin_images table
                client.postgrest
                    .from(IMAGES_TABLE)
                    .delete {
                        filter {
                            eq("user_id", userId)
                            eq("file_name", fileName)
                        }
                    }

                Log.d(TAG, "✅ Image deleted successfully")
                true
            } catch (e: Exception) {
                Log.e(TAG, "Failed to delete image: ${e.message}", e)
                false
            }
        }
    }
}