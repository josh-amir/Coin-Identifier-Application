package com.example.coinidentifier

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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

// --- IMPORTS FOR YOUR NEW FOLDER STRUCTURE ---
// If any of these are red, delete them and press Alt+Enter on the errors below
import com.example.coinidentifier.FrontEndUIUX.Theme.CoinIdentifierTheme
import com.example.coinidentifier.FrontEndUIUX.Screens.auth.AuthScreen
import com.example.coinidentifier.FrontEndUIUX.Screens.collection.CollectionScreen
import com.example.coinidentifier.FrontEndUIUX.Screens.explore.CoinDetailScreen
import com.example.coinidentifier.FrontEndUIUX.Screens.explore.ExploreScreen
// Note: CoinEntry is likely inside ExploreScreen.kt. If this import fails,
// make sure CoinEntry is 'public' in that file.
import com.example.coinidentifier.FrontEndUIUX.Screens.explore.CoinEntry
import com.example.coinidentifier.FrontEndUIUX.Screens.home.HomeScreenContent
import com.example.coinidentifier.FrontEndUIUX.Screens.scan.CameraScreen
import com.example.coinidentifier.FrontEndUIUX.Screens.settings.DevelopersScreen
import com.example.coinidentifier.FrontEndUIUX.Screens.settings.SettingsScreen
import com.example.coinidentifier.FrontEndUIUX.Screens.splash.SplashScreen
// If PlaceholderScreen was moved to screens, use this:
import com.example.coinidentifier.FrontEndUIUX.Screens.PlaceholderScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val systemDark = isSystemInDarkTheme()
            var darkTheme by rememberSaveable { mutableStateOf(systemDark) }

            CoinIdentifierTheme(darkTheme = darkTheme, dynamicColor = false) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    MainAppScreen(darkTheme = darkTheme, onDarkThemeChange = { darkTheme = it })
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

    // --- HISTORY STACK: Remembers where you came from ---
    val navigationHistory = remember { mutableStateListOf<String>() }

    // --- HELPER: Saves history before moving ---
    fun navigateTo(destination: String) {
        if (currentScreen != destination) {
            // We don't save Splash or Auth screens to history
            if (currentScreen != "Splash" && currentScreen != "Auth") {
                navigationHistory.add(currentScreen)
            }
            currentScreen = destination
        }
    }

    // --- BACK BUTTON LOGIC ---
    BackHandler(enabled = true) {
        when {
            // 1. If a coin detail popup is open, close it
            selectedCoin != null -> selectedCoin = null

            // 2. If we are in "Team" screen, go back to Settings manually
            currentScreen == "Team" -> currentScreen = "Settings"

            // 3. If there is history, go back to the previous screen
            navigationHistory.isNotEmpty() -> {
                val previousScreen = navigationHistory.removeLast()
                currentScreen = previousScreen
            }

            // 4. If no history left and NOT on Home, go Home
            currentScreen != "Home" -> currentScreen = "Home"

            // 5. If on Home, let the system handle it (Closes App)
            else -> {
                // Do nothing, let Android close the app
            }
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
                    // Helper composable to make the code cleaner
                    @Composable fun NavItem(name: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
                        NavigationBarItem(
                            icon = { Icon(icon, contentDescription = name, tint = if (currentScreen == name) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant) },
                            label = { Text(name, color = if (currentScreen == name) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant) },
                            selected = currentScreen == name,
                            onClick = { navigateTo(name) } // Use our new helper
                        )
                    }

                    NavItem("Home", Icons.Filled.Home)
                    NavItem("Collection", Icons.Filled.Collections)

                    // Special Central Scan Button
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
                        navigationHistory.clear() // Clear history so you can't go back to Login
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
                        // We push "Settings" to history manually here since we are staying in the same "tab"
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