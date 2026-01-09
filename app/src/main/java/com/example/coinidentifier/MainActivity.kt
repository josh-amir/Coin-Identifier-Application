package com.example.coinidentifier

import android.content.Context
import android.content.Intent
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
import androidx.compose.material.icons.filled.History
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
import androidx.compose.runtime.internal.composableLambda
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.edit
import androidx.navigation.NavController
import androidx.navigation.NavHost
import com.example.coinidentifier.FrontEndUIUX.Screens.auth.AuthScreen
import com.example.coinidentifier.FrontEndUIUX.Screens.collection.SnapHistoryItem
import com.example.coinidentifier.FrontEndUIUX.Screens.explore.CoinDetailScreen
import com.example.coinidentifier.FrontEndUIUX.Screens.explore.ExploreScreen
import com.example.coinidentifier.FrontEndUIUX.Screens.explore.GuideDetailScreen
import com.example.coinidentifier.FrontEndUIUX.Screens.explore.TriviaDetailScreen
import com.example.coinidentifier.FrontEndUIUX.Screens.history.HistoryScreen
import com.example.coinidentifier.FrontEndUIUX.Screens.home.HomeScreenContent
import com.example.coinidentifier.FrontEndUIUX.Screens.info.AudioAssistanceInfoScreen
import com.example.coinidentifier.FrontEndUIUX.Screens.info.HowToUseSinsilyoScreen
import com.example.coinidentifier.FrontEndUIUX.Screens.notifications.NotificationsScreen
import com.example.coinidentifier.FrontEndUIUX.Screens.profile.ProfileScreen
import com.example.coinidentifier.FrontEndUIUX.Screens.profile.supabaseClient

import com.example.coinidentifier.FrontEndUIUX.Screens.scan.CameraScreen
import com.example.coinidentifier.FrontEndUIUX.Screens.settings.DevelopersScreen
import com.example.coinidentifier.FrontEndUIUX.Screens.settings.SettingsScreen
import com.example.coinidentifier.FrontEndUIUX.Screens.splash.SplashScreen
import com.example.coinidentifier.FrontEndUIUX.Screens.support.ContactSupportScreen
import com.example.coinidentifier.FrontEndUIUX.Screens.search.SearchResultsScreen
import com.example.coinidentifier.FrontEndUIUX.Theme.CoinIdentifierTheme
import com.example.coinidentifier.backend.auth.RedirectScreen
import com.example.coinidentifier.backend.services.AuthManager
import com.example.coinidentifier.data.CoinArticle
import com.example.coinidentifier.data.GuideArticle
import com.example.coinidentifier.data.TriviaArticle
import com.example.coinidentifier.utils.LocaleHelper
import com.example.coinidentifier.utils.SettingsManager
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavHostController

class MainActivity : ComponentActivity() {

    override fun attachBaseContext(newBase: Context) {
        val settingsManager = SettingsManager.getInstance(newBase)
        val languageCode = settingsManager.getCurrentLanguage()
        LocaleHelper.setLocale(newBase, languageCode)
        super.attachBaseContext(newBase)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val navController = rememberNavController()
        setContent {
            setContent {
                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = "splash"
                ) {
                    composable("splash") {
                        SplashScreen(
                            onAnimationFinished = { navController.navigate("auth") }
                        )
                    }

                    composable("auth") {
                        AuthScreen(
                            navController = navController,
                            onLoginSuccess = {
                                Toast.makeText(LocalContext.current, "Welcome back!", Toast.LENGTH_SHORT).show()
                                navController.navigate("home") { popUpTo("auth") { inclusive = true } }
                            },
                            onSkip = {
                                navController.navigate("home") { popUpTo("auth") { inclusive = true } }
                            }
                        )
                    }

                    composable("home") {
                        MainAppScreen(navController = navController)
                    }

                    composable("settings") {
                        SettingsScreen(
                            navController = navController,
                            onOpenTeam = { /* handle team */ },
                            onOpenProfile = { /* handle profile */ },
                            darkThemeEnabled = false,
                            onDarkThemeEnabledChange = { /* handle theme change */ }
                        )
                    }

                    composable("redirect_to_auth") {
                        RedirectScreen(navController = navController, targetRoute = "auth")
                    }
                }
            }
        }
    }


    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun MainAppScreen( navController: NavController ,darkTheme: Boolean, onDarkThemeChange: (Boolean) -> Unit) {
        val context = LocalContext.current
        val sharedPreferences = remember {
            context.getSharedPreferences("coin_app_prefs", Context.MODE_PRIVATE)
        }
        val authManager = remember { AuthManager(context) }


        val settingsManager = remember { SettingsManager.getInstance(context) }
        var currentLanguage by remember { mutableStateOf(settingsManager.getCurrentLanguage()) }
        var currentScreen by remember { mutableStateOf("Splash") }

        var selectedGuide by remember { mutableStateOf<GuideArticle?>(null) }
        var selectedCoin by remember { mutableStateOf<CoinArticle?>(null) }
        var selectedTrivia by remember { mutableStateOf<TriviaArticle?>(null) }
        val navController = rememberNavController()

        var exploreTabIndex by remember { mutableStateOf(0) }
        var searchQuery by remember { mutableStateOf("") }
        var currentCurrency by remember { mutableStateOf("PHP") }
        var capturedImagePath by remember { mutableStateOf<String?>(null) }
        var capturedCoinResult by remember { mutableStateOf<CoinResult?>(null) }


        // Snap History for the History screen
        val snapHistory = remember {
            mutableStateListOf(
                SnapHistoryItem(
                    id = 1,
                    coinName = "1 Peso, Philippines, 2017-2019",
                    referencePrice = "≈ $0.86",
                    timestamp = "Today"
                ),
                SnapHistoryItem(
                    id = 2,
                    coinName = "5 Peso, Philippines, 2018-2023",
                    referencePrice = "≈ $1.65",
                    timestamp = "Today"
                ),
                SnapHistoryItem(
                    id = 3,
                    coinName = "10 Peso, Philippines, 2018-2023",
                    referencePrice = "≈ $3.20",
                    timestamp = "Today"
                ),
                SnapHistoryItem(
                    id = 4,
                    coinName = "25 Centavos, Philippines, 2018",
                    referencePrice = "≈ $0.22",
                    timestamp = "Yesterday"
                ),
                SnapHistoryItem(
                    id = 5,
                    coinName = "1 Peso Commemorative, Philippines, 2017",
                    referencePrice = "≈ $1.20",
                    timestamp = "Yesterday"
                ),
                SnapHistoryItem(
                    id = 6,
                    coinName = "5 Centavos, Philippines, 2019",
                    referencePrice = "≈ $0.04",
                    timestamp = "2 days ago"
                ),
                SnapHistoryItem(
                    id = 7,
                    coinName = "20 Peso, Philippines, 2019-2023",
                    referencePrice = "≈ $6.50",
                    timestamp = "2 days ago"
                )
            )
        }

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
                else -> { /* Exit App */
                }
            }
        }

        val showBottomBar = currentScreen !in listOf("Splash", "Auth", "Login", "SignUp", "ContactSupport", "Search") &&
                selectedGuide == null && selectedCoin == null && selectedTrivia == null

        Scaffold(
            bottomBar = {
                if (showBottomBar) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ) {
                        @Composable
                        fun NavItem(name: String, icon: ImageVector) {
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
                                onClick = {
                                    // CLEAR ALL SELECTED ITEMS FIRST
                                    selectedGuide = null
                                    selectedCoin = null
                                    selectedTrivia = null
                                    navigateTo(name)
                                }
                            )
                        }

                        NavItem("Home", Icons.Filled.Home)
                        NavItem("History", Icons.Filled.History)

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
                            onClick = {
                                // CLEAR ALL SELECTED ITEMS FIRST
                                selectedGuide = null
                                selectedCoin = null
                                selectedTrivia = null
                                navigateTo("Scan")
                            }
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
                                navController = navController,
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
                                        putExtra(
                                            Intent.EXTRA_TEXT, """
                                    🪙 Sinsilyo - Peso Coin Identifier
                                    
                                    AI-powered Philippine coin recognition app!
                                    Perfect for tourists, students, and visually impaired users.
                                    
                                    🔥 Coming Soon to Google Play Store!
                                    
                                    Features:
                                    • Instant coin recognition
                                    • Audio assistance
                                    • Daily educational tips
                                """.trimIndent()
                                        )
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "Share Sinsilyo"))
                                },
                                currentCurrency = currentCurrency,
                                onNavigateToAudioInfo = { navigateTo("AudioAssistanceInfo") },
                                onNavigateToHowToUse = { navigateTo("HowToUse") },
                                onNavigateToGuides = { navigateTo("Explore", 0) },
                                onNavigateToHistory = { navigateTo("Explore", 1) },
                                onNavigateToTrivia = { navigateTo("Explore", 2) },
                                onCoinClick = { coin -> selectedCoin = coin },
                                onGuideClick = { guide -> selectedGuide = guide },
                                onTriviaClick = { trivia -> selectedTrivia = trivia },
                                authManager = authManager,          // <-- pass instance here
                                onNavigateToCollection = { navigateTo("History") },
                                viewModel = null
                            )

                            "Profile" -> ProfileScreen(supabaseClient = supabaseClient, onBack = {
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

                            "Scan" -> CameraScreen(
                                onResultReady = { imagePath, coinResult ->
                                    capturedImagePath = imagePath
                                    capturedCoinResult = coinResult
                                    currentScreen = "ScanResult"
                                },
                                onClose = { currentScreen = "Home" }
                            )

                            "Settings" -> SettingsScreen(
                                navController = navController,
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

                            "Team" -> DevelopersScreen(
                                onNavigateBack = {
                                    if (navigationHistory.isNotEmpty()) {
                                        currentScreen = navigationHistory.removeAt(navigationHistory.lastIndex)
                                    } else {
                                        currentScreen = "Settings"
                                    }
                                }
                            )

                            "History" -> HistoryScreen(
                                snapHistory = snapHistory,
                                onOpenScanner = { navigateTo("Scan") },
                                onHistoryItemClick = { historyItem ->
                                    Toast.makeText(
                                        context,
                                        "Viewing: ${historyItem.coinName}",
                                        Toast.LENGTH_SHORT
                                    ).show()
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

                            "ScanResult" -> {
                                val coinResult = capturedCoinResult ?: MockCoinResults.getNotNGC()
                                val imagePath = capturedImagePath

                                val resultType = when {
                                    !coinResult.isNGC -> ResultType.NOT_NGC
                                    coinResult.confidence < 0.5f -> ResultType.NOT_RECOGNIZED
                                    else -> ResultType.SUCCESS
                                }

                                CoinResultScreen(
                                    coinResult = coinResult,
                                    resultType = resultType,
                                    capturedImagePath = imagePath,
                                    showLowConfidenceWarning = coinResult.confidence < 0.7f && resultType == ResultType.SUCCESS,
                                    onScanAgain = {
                                        capturedImagePath = null
                                        capturedCoinResult = null
                                        currentScreen = "Scan"
                                    },
                                    onAddToCollection = {
                                        Toast.makeText(context, "Coin saved!", Toast.LENGTH_SHORT).show()
                                        capturedImagePath = null
                                        capturedCoinResult = null
                                        currentScreen = "Home"
                                    },
                                    onBack = {
                                        capturedImagePath = null
                                        capturedCoinResult = null
                                        currentScreen = "Home"
                                    }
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
}


