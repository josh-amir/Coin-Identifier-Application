package com.example.coinidentifier

import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

// --- CORRECTED IMPORTS (Capital T and S) ---
import com.example.coinidentifier.FrontEndUIUX.Theme.CoinIdentifierTheme
import com.example.coinidentifier.FrontEndUIUX.Screens.auth.AuthScreen
import com.example.coinidentifier.FrontEndUIUX.Screens.collection.CollectionScreen
import com.example.coinidentifier.FrontEndUIUX.Screens.explore.CoinDetailScreen
import com.example.coinidentifier.FrontEndUIUX.Screens.explore.ExploreScreen
// Ensure CoinEntry is 'public' inside ExploreScreen.kt or its own file
import com.example.coinidentifier.FrontEndUIUX.Screens.explore.CoinEntry
import com.example.coinidentifier.FrontEndUIUX.Screens.home.HomeScreenContent
import com.example.coinidentifier.FrontEndUIUX.Screens.scan.CameraScreen
import com.example.coinidentifier.FrontEndUIUX.Screens.settings.DevelopersScreen
import com.example.coinidentifier.FrontEndUIUX.Screens.settings.SettingsScreen
import com.example.coinidentifier.FrontEndUIUX.Screens.splash.SplashScreen
import com.example.coinidentifier.FrontEndUIUX.Screens.PlaceholderScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val context = LocalContext.current

            // 1. PERSISTENCE SETUP
            val sharedPreferences = remember {
                context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)
            }

            // 2. CHECK SETTINGS
            val systemDark = isSystemInDarkTheme()
            var darkTheme by remember {
                mutableStateOf(sharedPreferences.getBoolean("dark_mode_key", systemDark))
            }

            CoinIdentifierTheme(darkTheme = darkTheme, dynamicColor = false) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    MainAppScreen(
                        darkTheme = darkTheme,
                        onDarkThemeChange = { newDetails ->
                            // 3. SAVE SETTINGS
                            darkTheme = newDetails
                            sharedPreferences.edit()
                                .putBoolean("dark_mode_key", newDetails)
                                .apply()
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(darkTheme: Boolean, onDarkThemeChange: (Boolean) -> Unit) {
    var currentScreen by remember { mutableStateOf("Splash") }
    var selectedCoin by remember { mutableStateOf<CoinEntry?>(null) }

    // --- HISTORY STACK ---
    val navigationHistory = remember { mutableStateListOf<String>() }

    // --- NAVIGATION HELPER ---
    fun navigateTo(destination: String) {
        if (currentScreen != destination) {
            if (currentScreen != "Splash" && currentScreen != "Auth") {
                navigationHistory.add(currentScreen)
            }
            currentScreen = destination
        }
    }

    // --- BACK BUTTON LOGIC ---
    BackHandler(enabled = true) {
        when {
            selectedCoin != null -> selectedCoin = null
            currentScreen == "Team" -> currentScreen = "Settings"
            navigationHistory.isNotEmpty() -> {
                val previousScreen = navigationHistory.removeLast()
                currentScreen = previousScreen
            }
            currentScreen != "Home" -> currentScreen = "Home"
            else -> { /* Exit App */ }
        }
    }

    val context = LocalContext.current
    val showBottomBar = currentScreen !in listOf("Splash", "Auth", "Login", "SignUp") && selectedCoin == null

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ) {
                    @Composable fun NavItem(name: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
                        NavigationBarItem(
                            icon = { Icon(icon, contentDescription = name, tint = if (currentScreen == name) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant) },
                            label = { Text(name, color = if (currentScreen == name) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant) },
                            selected = currentScreen == name,
                            onClick = { navigateTo(name) }
                        )
                    }

                    NavItem("Home", Icons.Filled.Home)
                    NavItem("Collection", Icons.Filled.Collections)

                    NavigationBarItem(
                        icon = {
                            Box(modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.primary), contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.CenterFocusStrong, "Scan", tint = MaterialTheme.colorScheme.onPrimary)
                            }
                        },
                        label = { },
                        selected = currentScreen == "Scan",
                        onClick = { navigateTo("Scan") }
                    )

                    NavItem("Explore", Icons.Filled.Explore)
                    NavItem("Settings", Icons.Filled.Settings)
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier.fillMaxSize().padding(paddingValues).background(MaterialTheme.colorScheme.background)
        ) {
            when (currentScreen) {
                "Splash" -> SplashScreen(onAnimationFinished = { currentScreen = "Auth" })
                "Auth" -> AuthScreen(
                    onLoginSuccess = {
                        Toast.makeText(context, "Welcome back!", Toast.LENGTH_SHORT).show()
                        currentScreen = "Home"
                        navigationHistory.clear()
                    },
                    onSkip = {
                        currentScreen = "Home"
                        navigationHistory.clear()
                    }
                )
                "Home" -> HomeScreenContent(onStartScan = { navigateTo("Scan") })
                "Scan" -> CameraScreen()
                "Settings" -> SettingsScreen(
                    onOpenTeam = {
                        navigationHistory.add("Settings")
                        currentScreen = "Team"
                    },
                    darkThemeEnabled = darkTheme,
                    onDarkThemeEnabledChange = onDarkThemeChange
                )
                "Team" -> DevelopersScreen()
                "Collection" -> CollectionScreen(onOpenScanner = { navigateTo("Scan") })
                "Explore" -> {
                    if (selectedCoin != null) {
                        CoinDetailScreen(coin = selectedCoin!!, onBack = { selectedCoin = null })
                    } else {
                        ExploreScreen(onCoinClick = { coin -> selectedCoin = coin })
                    }
                }
                else -> PlaceholderScreen(screenName = currentScreen)
            }
        }
    }
}