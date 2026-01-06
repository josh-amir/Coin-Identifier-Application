package com.example.coinidentifier.FrontEndUIUX.Theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = CoinGold,
    onPrimary = CoinTextDark,
    primaryContainer = CoinGoldContainerDark,
    onPrimaryContainer = CoinGoldContainerLight,

    secondary = PhilBlue,
    onSecondary = Color.White,

    tertiary = CoinBronze,
    onTertiary = Color.White,

    background = CoinDarkOlive,
    onBackground = CoinTextLight,

    surface = CoinSurface,
    onSurface = CoinTextLight,
    surfaceVariant = CoinSurfaceVariant,
    onSurfaceVariant = CoinTextLightSecondary,

    outline = Color.White.copy(alpha = 0.20f),

    error = PhilRed,
    onError = Color.White,
    errorContainer = Color(0xFF5B0A12),
    onErrorContainer = Color(0xFFFFDAD8),
)

private val LightColorScheme = lightColorScheme(
    primary = CoinGold,
    onPrimary = CoinTextDark,
    primaryContainer = CoinGoldContainerLight,
    onPrimaryContainer = CoinTextDark,

    secondary = PhilBlue,
    onSecondary = Color.White,

    tertiary = CoinBronze,
    onTertiary = Color.White,

    background = CoinLightBackground,
    onBackground = CoinTextOnLight,

    surface = CoinLightSurface,
    onSurface = CoinTextOnLight,
    surfaceVariant = CoinLightSurfaceVariant,
    onSurfaceVariant = CoinTextOnLightSecondary,

    outline = Color(0xFF7A7F7B),

    error = PhilRed,
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD8),
    onErrorContainer = Color(0xFF41000A),
)

@Composable
fun CoinIdentifierTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Keep your brand consistent; enable dynamic only if you want the phone wallpaper to change colors.
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
