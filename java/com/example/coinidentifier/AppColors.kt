package com.example.coinidentifier

import androidx.compose.ui.graphics.Color

// --------------------------------------------
// Brand tokens (Barya)
// --------------------------------------------

// Accent / brand
val CoinGold = Color(0xFFFFCA28)          // Bright gold accent
val CoinGoldContainerLight = Color(0xFFFFE082)
val CoinGoldContainerDark = Color(0xFF5C4500)

val CoinBronze = Color(0xFF705000)        // Warm bronze used for icons/text on gold

// Filipino accents
val PhilRed = Color(0xFFCE1126)
val PhilBlue = Color(0xFF0038A8)

// --------------------------------------------
// Dark palette (current "luxury dark" look)
// --------------------------------------------
val CoinDarkOlive = Color(0xFF1E211F)     // Main background (dark)
val CoinSurface = Color(0xFF2C312E)       // Surface/cards (dark)
val CoinSurfaceVariant = Color(0xFF3A3F3C)

val CoinTextLight = Color(0xFFE3E3E3)     // Primary text on dark
val CoinTextLightSecondary = Color(0xFFB9B9B9)

// Text used on bright gold buttons/chips
val CoinTextDark = Color(0xFF1C1B1F)

// --------------------------------------------
// Light palette (new)
// --------------------------------------------
val CoinLightBackground = Color(0xFFF7F5EF)     // Warm off-white (background)
val CoinLightSurface = Color(0xFFFFFFFF)        // Cards/surfaces
val CoinLightSurfaceVariant = Color(0xFFF1ECE2) // Slightly tinted surface

val CoinTextOnLight = Color(0xFF1E211F)         // Main text on light
val CoinTextOnLightSecondary = Color(0xFF4A4F4C)

// --------------------------------------------
// Legacy aliases (keep for compatibility)
// Prefer MaterialTheme.colorScheme.* going forward
// --------------------------------------------
val AppYellow = CoinGold
val AppBackground = CoinDarkOlive
val CardWhite = CoinSurface
val TextDark = CoinTextLight
