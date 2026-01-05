package com.example.coinidentifier.data

import android.content.Context
import kotlinx.coroutines.delay

class SupabaseService(context: Context) {

    // Mock upload for testing - remove later
    suspend fun uploadImage(localImagePath: String, userId: String): String {
        delay(1000) // Simulate upload
        return "https://mock-supabase-url.com/coin_${System.currentTimeMillis()}.jpg"
    }

    // Mock connection test
    suspend fun testConnection(): Boolean {
        delay(500)
        return true
    }
}