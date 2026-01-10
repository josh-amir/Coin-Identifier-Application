package com.example.coinidentifier.backend.models

data class CoinSummary(
    val name: String,
    val imageUrl: String?,
    val confidence: Float
)