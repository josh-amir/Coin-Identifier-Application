package com.example.coinidentifier


import android.util.Log
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.gotrue.GoTrue
import io.github.jan.supabase.gotrue.user.UserInfo
import io.github.jan.supabase.storage.Storage
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class SupabaseService {

    companion object {
        const val BUCKET_NAME = "coin-images"
    }

    private val client: SupabaseClient by lazy {
        createSupabaseClient(
            supabaseUrl = BuildConfig.SUPABASE_URL,
            supabaseKey = BuildConfig.SUPABASE_ANON_KEY
        ) {
            install(GoTrue)
            install(Storage)
        }
    }

    val storage = client.storage

    // Upload image to Supabase Storage
    suspend fun uploadImage(localImagePath: String, userId: String): String {
        return withContext(Dispatchers.IO) {
            try {
                val localFile = File(localImagePath)
                val fileName = "${userId}_coin_${System.currentTimeMillis()}.jpg"

                // Upload to Supabase
                storage[BUCKET_NAME].upload(
                    path = fileName,
                    file = localFile,
                    upsert = false
                )

                // Get public URL
                return@withContext storage[BUCKET_NAME].publicUrl(fileName)

            } catch (e: Exception) {
                Log.e("SupabaseService", "Upload failed: ${e.message}")
                throw Exception("Upload failed: ${e.localizedMessage}")
            }
        }
    }

    // Sign in user
    suspend fun signIn(email: String, password: String): UserInfo {
        return withContext(Dispatchers.IO) {
            client.gotrue.signInWith(Email) {
                this.email = email
                this.password = password
            }
        }
    }

    // Sign up user
    suspend fun signUp(email: String, password: String): UserInfo {
        return withContext(Dispatchers.IO) {
            client.gotrue.signUpWith(Email) {
                this.email = email
                this.password = password
            }
        }
    }

    // Check connection
    suspend fun testConnection(): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                storage.listBuckets()
                true
            } catch (e: Exception) {
                false
            }
        }
    }
}