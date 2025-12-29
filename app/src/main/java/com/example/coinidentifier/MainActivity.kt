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
import com.example.coinidentifier.FrontEndUIUX.Screens.auth.AuthScreen
import com.example.coinidentifier.FrontEndUIUX.Screens.collection.CollectionScreen
import com.example.coinidentifier.FrontEndUIUX.Screens.collection.CollectionDetailScreen  // ADD THIS IMPORT
import com.example.coinidentifier.FrontEndUIUX.Screens.collection.Collection  // ADD THIS IMPORT
import com.example.coinidentifier.FrontEndUIUX.Screens.explore.CoinDetailScreen
import com.example.coinidentifier.FrontEndUIUX.Screens.explore.ExploreScreen
import com.example.coinidentifier.FrontEndUIUX.Screens.explore.GuideDetailScreen
import com.example.coinidentifier.FrontEndUIUX.Screens.explore.TriviaDetailScreen
import com.example.coinidentifier.FrontEndUIUX.Screens.home.HomeScreenContent
import com.example.coinidentifier.FrontEndUIUX.Screens.info.AudioAssistanceInfoScreen
import com.example.coinidentifier.FrontEndUIUX.Screens.info.HowToUseSinsilyoScreen
import com.example.coinidentifier.FrontEndUIUX.Screens.notifications.NotificationsScreen
import com.example.coinidentifier.FrontEndUIUX.Screens.profile.ProfileScreen
import com.example.coinidentifier.FrontEndUIUX.Screens.scan.CameraScreen
import com.example.coinidentifier.FrontEndUIUX.Screens.settings.DevelopersScreen
import com.example.coinidentifier.FrontEndUIUX.Screens.settings.SettingsScreen
import com.example.coinidentifier.FrontEndUIUX.Screens.splash.SplashScreen
import com.example.coinidentifier.FrontEndUIUX.Screens.support.ContactSupportScreen
import com.example.coinidentifier.FrontEndUIUX.Screens.search.SearchResultsScreen
import com.example.coinidentifier.FrontEndUIUX.Theme.CoinIdentifierTheme
import com.example.coinidentifier.data.CoinArticle
import com.example.coinidentifier.data.GuideArticle
import com.example.coinidentifier.data.TriviaArticle
import android.content.Intent

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val context = LocalContext.current

            val sharedPreferences = remember {
                context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)
            }

            val systemDark = isSystemInDarkTheme()
            var darkTheme by remember {
                mutableStateOf(sharedPreferences.getBoolean("dark_mode_key", systemDark))
            }

            CoinIdentifierTheme(darkTheme = darkTheme, dynamicColor = false) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    MainAppScreen(
                        darkTheme = darkTheme,
                        onDarkThemeChange = { newDetails ->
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

    var selectedGuide by remember { mutableStateOf<GuideArticle?>(null) }
    var selectedCoin by remember { mutableStateOf<CoinArticle?>(null) }
    var selectedTrivia by remember { mutableStateOf<TriviaArticle?>(null) }
    var selectedCollection by remember { mutableStateOf<Collection?>(null) }  // ADD THIS LINE

    var exploreTabIndex by remember { mutableStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var currentCurrency by remember { mutableStateOf("PHP") }

    val navigationHistory = remember { mutableStateListOf<String>() }

    fun navigateTo(destination: String, tabIndex: Int? = null) {
        if (currentScreen != destination) {
            if (currentScreen != "Splash" && currentScreen != "Auth") {
                navigationHistory.add(currentScreen)
            }
            currentScreen = destination

            if (destination == "Explore" && tabIndex != null) {
                exploreTabIndex = tabIndex
            }
        }
    }

    BackHandler(enabled = true) {
        when {
            selectedCollection != null -> selectedCollection = null  // ADD THIS LINE
            selectedGuide != null -> selectedGuide = null
            selectedCoin != null -> selectedCoin = null
            selectedTrivia != null -> selectedTrivia = null

            currentScreen == "Team" -> currentScreen = "Settings"
            currentScreen == "ContactSupport" -> {
                if (navigationHistory.isNotEmpty()) {
                    currentScreen = navigationHistory.removeAt(navigationHistory.lastIndex)
                } else {
                    currentScreen = "Home"
                }
            }
            navigationHistory.isNotEmpty() -> {
                val previousScreen = navigationHistory.removeAt(navigationHistory.lastIndex)
                currentScreen = previousScreen
            }
            currentScreen != "Home" -> currentScreen = "Home"
            else -> { /* Exit App */ }
        }
    }

    val context = LocalContext.current
    val showBottomBar = currentScreen !in listOf("Splash", "Auth", "Login", "SignUp", "ContactSupport", "Search") &&
            selectedGuide == null && selectedCoin == null && selectedTrivia == null && selectedCollection == null  // ADD selectedCollection check

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ) {
                    @Composable fun NavItem(name: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
                        NavigationBarItem(
                            icon = {
                                Icon(
                                    icon,
                                    contentDescription = name,
                                    tint = if (currentScreen == name) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            label = {
                                Text(
                                    name,
                                    color = if (currentScreen == name) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            selected = currentScreen == name,
                            onClick = { navigateTo(name) }
                        )
                    }

                    NavItem("Home", Icons.Filled.Home)
                    NavItem("Collection", Icons.Filled.Collections)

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
                                    "Scan",
                                    tint = MaterialTheme.colorScheme.onPrimary
                                )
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
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            when {
                selectedCollection != null -> {  // ADD THIS BLOCK
                    CollectionDetailScreen(
                        collection = selectedCollection!!,
                        onBack = { selectedCollection = null },
                        onAddCoin = { navigateTo("Scan") }
                    )
                }
                selectedGuide != null -> {
                    GuideDetailScreen(
                        guide = selectedGuide!!,
                        onBack = { selectedGuide = null }
                    )
                }
                selectedCoin != null -> {
                    CoinDetailScreen(
                        coin = selectedCoin!!,
                        onBack = { selectedCoin = null }
                    )
                }
                selectedTrivia != null -> {
                    TriviaDetailScreen(
                        trivia = selectedTrivia!!,
                        onBack = { selectedTrivia = null }
                    )
                }

                else -> {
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

                        "Home" -> HomeScreenContent(
                            onStartScan = { navigateTo("Scan") },
                            onOpenProfile = { navigateTo("Profile") },
                            onOpenNotifications = { navigateTo("Notifications") },
                            onOpenSearch = { query ->
                                searchQuery = query
                                navigateTo("Search")
                            },
                            onShareApp = {
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, """
                                    🪙 Sinsilyo - Peso Coin Identifier
                                    
                                    AI-powered Philippine coin recognition app!
                                    Perfect for tourists, students, and visually impaired users.
                                    
                                    🔥 Coming Soon to Google Play Store!
                                    
                                    Features:
                                    • Instant coin recognition
                                    • Audio assistance
                                    • Daily educational tips
                                """.trimIndent())
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Share Sinsilyo"))
                            },
                            currentCurrency = currentCurrency,
                            onNavigateToAudioInfo = { navigateTo("AudioAssistanceInfo") },
                            onNavigateToHowToUse = { navigateTo("HowToUse") },
                            onNavigateToGuides = { navigateTo("Explore", 0) },
                            onNavigateToHistory = { navigateTo("Explore", 1) },
                            onNavigateToTrivia = { navigateTo("Explore", 2) },
                            onCoinClick = { coin ->
                                selectedCoin = coin
                            },
                            onGuideClick = { guide ->
                                selectedGuide = guide
                            },
                            onTriviaClick = { trivia ->
                                selectedTrivia = trivia
                            }
                        )

                        "Profile" -> ProfileScreen(onBack = {
                            if (navigationHistory.isNotEmpty()) {
                                currentScreen = navigationHistory.removeAt(navigationHistory.lastIndex)
                            } else {
                                currentScreen = "Home"
                            }
                        })

                        "Notifications" -> NotificationsScreen(onBack = {
                            if (navigationHistory.isNotEmpty()) {
                                currentScreen = navigationHistory.removeAt(navigationHistory.lastIndex)
                            } else {
                                currentScreen = "Home"
                            }
                        })

                        "AudioAssistanceInfo" -> AudioAssistanceInfoScreen(
                            onBack = {
                                if (navigationHistory.isNotEmpty()) {
                                    currentScreen = navigationHistory.removeAt(navigationHistory.lastIndex)
                                } else {
                                    currentScreen = "Home"
                                }
                            },
                            onGoToSettings = { navigateTo("Settings") },
                            onStartScan = { navigateTo("Scan") }
                        )

                        "HowToUse" -> HowToUseSinsilyoScreen(
                            onBack = {
                                if (navigationHistory.isNotEmpty()) {
                                    currentScreen = navigationHistory.removeAt(navigationHistory.lastIndex)
                                } else {
                                    currentScreen = "Home"
                                }
                            },
                            onStartScan = { navigateTo("Scan") },
                            onContactSupport = { navigateTo("ContactSupport") }
                        )

                        "ContactSupport" -> ContactSupportScreen(
                            onBack = {
                                if (navigationHistory.isNotEmpty()) {
                                    currentScreen = navigationHistory.removeAt(navigationHistory.lastIndex)
                                } else {
                                    currentScreen = "Home"
                                }
                            }
                        )

                        "Scan" -> CameraScreen()

                        "Settings" -> SettingsScreen(
                            onOpenTeam = {
                                navigationHistory.add("Settings")
                                currentScreen = "Team"
                            },
                            onOpenProfile = {
                                navigationHistory.add("Settings")
                                currentScreen = "Profile"
                            },
                            darkThemeEnabled = darkTheme,
                            onDarkThemeEnabledChange = onDarkThemeChange,
                            currentCurrency = currentCurrency,
                            onCurrencyChange = { newCurrency -> currentCurrency = newCurrency },
                            onContactSupport = { navigateTo("ContactSupport") }
                        )

                        "Team" -> DevelopersScreen()

                        // REPLACE THIS ENTIRE "Collection" CASE
                        "Collection" -> CollectionScreen(
                            onOpenScanner = { navigateTo("Scan") },
                            onOpenCollectionDetail = { collection ->
                                selectedCollection = collection
                            }
                        )

                        "Search" -> {
                            SearchResultsScreen(
                                initialQuery = searchQuery,
                                onBack = {
                                    if (navigationHistory.isNotEmpty()) {
                                        currentScreen = navigationHistory.removeAt(navigationHistory.lastIndex)
                                    } else {
                                        currentScreen = "Home"
                                    }
                                },
                                onGuideClick = { guide -> selectedGuide = guide },
                                onCoinClick = { coin -> selectedCoin = coin },
                                onTriviaClick = { trivia -> selectedTrivia = trivia }
                            )
                        }

                        "Explore" -> {
                            ExploreScreen(
                                onCoinClick = { coin -> selectedCoin = coin },
                                onGuideClick = { guide -> selectedGuide = guide },
                                onTriviaClick = { trivia -> selectedTrivia = trivia },
                                onBack = {
                                    if (navigationHistory.isNotEmpty()) {
                                        currentScreen = navigationHistory.removeAt(navigationHistory.lastIndex)
                                    } else {
                                        currentScreen = "Home"
                                    }
                                },
                                initialTabIndex = exploreTabIndex
                            )
                        }

                        else -> {
                            if (navigationHistory.isNotEmpty()) {
                                currentScreen = navigationHistory.removeAt(navigationHistory.lastIndex)
                            } else {
                                currentScreen = "Home"
                            }
                        }
                    }
                }
            }
        }
    }
}