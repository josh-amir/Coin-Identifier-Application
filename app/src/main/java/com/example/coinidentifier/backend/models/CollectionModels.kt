package com.example.coinidentifier.backend.models

import android.graphics.Color

// Renamed from Collection to CollectionCoin to avoid conflict with Kotlin's Collection interface
data class CollectionCoin(
    val id: Int,
    val name: String,
    val coinCount: Int,
    val iconColor: Color
)

// For the detail screen
data class CollectionDetailCoin(
    val id: Int,
    val name: String,
    val value: String,
    val year: String,
    val imageUrl: String? = null
)