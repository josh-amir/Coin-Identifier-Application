package com.example.coinidentifier.data

import com.example.coinidentifier.BuildConfig


object SupabaseConfig {
    // These will be populated from BuildConfig
    val SUPABASE_URL: String = BuildConfig.SUPABASE_URL
    val SUPABASE_ANON_KEY: String = BuildConfig.SUPABASE_ANON_KEY
    val STORAGE_BUCKET: String = BuildConfig.SUPABASE_BUCKET_NAME

    // Database tables
    const val TABLE_COIN_IMAGES = "coin_images"
    const val TABLE_USERS = "users"
    const val TABLE_COIN_CATALOG = "coin_catalog"
}