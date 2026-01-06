package com.example.coinidentifier

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.coinidentifier.ui.theme.Theme.CoinIdentifierTheme
import com.example.coinidentifier.data.AuthManager

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val systemDark = isSystemInDarkTheme()
            var darkTheme by rememberSaveable { mutableStateOf(systemDark) }

            CoinIdentifierTheme(
                darkTheme = darkTheme,
                dynamicColor = false
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainAppScreen(
                        darkTheme = darkTheme,
                        onDarkThemeChange = { darkTheme = it }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(
    darkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit

) {
    var currentScreen by remember { mutableStateOf("Splash") }
    var selectedCoin by remember { mutableStateOf<CoinEntry?>(null) }
    val context = LocalContext.current

    val authManager = remember { AuthManager(context) }

    val showBottomBar =
        currentScreen !in listOf("Splash", "Auth", "Login", "SignUp") && selectedCoin == null

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ) {
                    NavigationBarItem(
                        icon = {
                            Icon(
                                Icons.Filled.Home,
                                contentDescription = "Home",
                                tint = if (currentScreen == "Home") MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        label = {
                            Text(
                                "Home",
                                color = if (currentScreen == "Home") MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        selected = currentScreen == "Home",
                        onClick = { currentScreen = "Home" }
                    )

                    NavigationBarItem(
                        icon = {
                            Icon(
                                Icons.Filled.Collections,
                                contentDescription = "Collection",
                                tint = if (currentScreen == "Collection") MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        label = {
                            Text(
                                "Collection",
                                color = if (currentScreen == "Collection") MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        selected = currentScreen == "Collection",
                        onClick = { currentScreen = "Collection" }
                    )

                    NavigationBarItem(
                        icon = {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Filled.CenterFocusStrong,
                                    contentDescription = "Scan",
                                    tint = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        },
                        label = { },
                        selected = currentScreen == "Scan",
                        onClick = { currentScreen = "Scan" }
                    )

                    NavigationBarItem(
                        icon = {
                            Icon(
                                Icons.Filled.Explore,
                                contentDescription = "Explore",
                                tint = if (currentScreen == "Explore") MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        label = {
                            Text(
                                "Explore",
                                color = if (currentScreen == "Explore") MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        selected = currentScreen == "Explore",
                        onClick = { currentScreen = "Explore" }
                    )

                    NavigationBarItem(
                        icon = {
                            Icon(
                                Icons.Filled.Settings,
                                contentDescription = "Settings",
                                tint = if (currentScreen == "Settings") MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        label = {
                            Text(
                                "Settings",
                                color = if (currentScreen == "Settings") MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        selected = currentScreen == "Settings",
                        onClick = { currentScreen = "Settings" }
                    )
                }
            }
        }
    ) { paddingValues: PaddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            when (currentScreen) {
                "Splash" -> SplashScreen(onAnimationFinished = { currentScreen = "Auth" })

                "Auth" -> AuthScreen(
                    onLoginSuccess = {
                        Toast.makeText(context, "Welcome back!", Toast.LENGTH_SHORT).show()
                        currentScreen = "Home"
                    },
                    onSkip = { currentScreen = "Home" },
                    authManager = authManager
                )

                "Home" -> HomeScreenContent(onStartScan = { currentScreen = "Scan" })
                "Scan" -> CameraScreen()

                "Settings" -> SettingsScreen(
                    onOpenTeam = { currentScreen = "Team" },
                    darkThemeEnabled = darkTheme,
                    onDarkThemeEnabledChange = onDarkThemeChange
                )

                "Team" -> DevelopersScreen()
                "Collection" -> CollectionScreen(onOpenScanner = { currentScreen = "Scan" })

                "Explore" -> {
                    if (selectedCoin != null) {
                        CoinDetailScreen(
                            coin = selectedCoin!!,
                            onBack = { selectedCoin = null }
                        )
                    } else {
                        ExploreScreen(onCoinClick = { coin -> selectedCoin = coin })
                    }
                }

                else -> PlaceholderScreen(screenName = currentScreen)
            }
        }
    }
}
