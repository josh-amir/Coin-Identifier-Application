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
        private const val TABLE_NAME = "coin_images"
    }

    /**
     * Upload image to Supabase Storage
     */
    suspend fun uploadImage(localImagePath: String, userId: String): String {
        return withContext(Dispatchers.IO) {
            try {
                val session = client.auth.currentSessionOrNull()
                if (session == null) {
                    throw Exception("User not authenticated")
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
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 80, baos)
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
                while (attempts < maxAttempts) {
                    attempts++
                    try {
                        client.storage.from(BUCKET_NAME).upload(
                            path = "$userId/$fileName",
                            data = compressedBytes,
                            upsert = true
                        )
                        Log.d(TAG, "✅ Storage upload successful on attempt $attempts")
                        break
                    } catch (e: Exception) {
                        Log.e(TAG, "❌ Storage upload failed (attempt $attempts): ${e.message}", e)
                        if (attempts >= maxAttempts) {
                            throw Exception("Storage upload failed after $attempts attempts: ${e.message}")
                        }
                        delay((attempts * 1000).toLong())
                    }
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
                    client.postgrest.from(TABLE_NAME).select()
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
     * Get user's images
     */
    suspend fun getUserImages(userId: String): List<Map<String, Any>> {
        return withContext(Dispatchers.IO) {
            try {
                val response = client.postgrest
                    .from(TABLE_NAME)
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
     * Delete image from storage and database
     */
    suspend fun deleteImage(userId: String, fileName: String): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                // Delete from storage
                client.storage
                    .from(BUCKET_NAME)
                    .delete("$userId/$fileName")

                // Delete from database
                client.postgrest
                    .from(TABLE_NAME)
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