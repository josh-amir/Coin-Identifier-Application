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
import androidx.compose.runtime.LaunchedEffect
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
import androidx.core.content.edit
import com.example.coinidentifier.FrontEndUIUX.Screens.auth.AuthScreen
import com.example.coinidentifier.FrontEndUIUX.Screens.collection.CollectionScreen
import com.example.coinidentifier.FrontEndUIUX.Screens.collection.CollectionDetailScreen
import com.example.coinidentifier.FrontEndUIUX.Screens.explore.CoinDetailScreen
import com.example.coinidentifier.FrontEndUIUX.Screens.explore.ExploreScreen
import com.example.coinidentifier.FrontEndUIUX.Screens.explore.GuideDetailScreen
import com.example.coinidentifier.FrontEndUIUX.Screens.explore.TriviaDetailScreen
import com.example.coinidentifier.FrontEndUIUX.Screens.home.HomeScreenContent
import com.example.coinidentifier.FrontEndUIUX.Screens.info.AudioAssistanceInfoScreen
import com.example.coinidentifier.FrontEndUIUX.Screens.info.HowToUseSinsilyoScreen
import com.example.coinidentifier.FrontEndUIUX.Screens.notifications.NotificationsScreen
import com.example.coinidentifier.FrontEndUIUX.Screens.profile.ProfileScreen
import com.example.coinidentifier.FrontEndUIUX.Screens.results.CoinResultScreen
import com.example.coinidentifier.FrontEndUIUX.Screens.results.MockCoinResults
import com.example.coinidentifier.FrontEndUIUX.Screens.results.ResultType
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
import com.example.coinidentifier.utils.LocaleHelper
import com.example.coinidentifier.utils.SettingsManager

class MainActivity : ComponentActivity() {

    override fun attachBaseContext(newBase: Context) {
        val settingsManager = SettingsManager.getInstance(newBase)
        val languageCode = settingsManager.getCurrentLanguage()
        LocaleHelper.setLocale(newBase, languageCode)
        super.attachBaseContext(newBase)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val context = LocalContext.current
            val sharedPreferences = remember {
                context.getSharedPreferences("app_settings", MODE_PRIVATE)
            }
            val systemDark = isSystemInDarkTheme()
            var darkTheme by remember {
                mutableStateOf(sharedPreferences.getBoolean("dark_mode_key", systemDark))
            }

            CoinIdentifierTheme(darkTheme = darkTheme, dynamicColor = false) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    MainAppScreen(
                        darkTheme = darkTheme,
                        onDarkThemeChange = { newTheme ->
                            darkTheme = newTheme
                            sharedPreferences.edit {
                                putBoolean("dark_mode_key", newTheme)
                            }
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
    val context = LocalContext.current
    val sharedPreferences = remember {
        context.getSharedPreferences("coin_app_prefs", Context.MODE_PRIVATE)
    }

    val settingsManager = remember { SettingsManager.getInstance(context) }
    var currentLanguage by remember { mutableStateOf(settingsManager.getCurrentLanguage()) }
    var currentScreen by remember { mutableStateOf("Splash") }

    var selectedGuide by remember { mutableStateOf<GuideArticle?>(null) }
    var selectedCoin by remember { mutableStateOf<CoinArticle?>(null) }
    var selectedTrivia by remember { mutableStateOf<TriviaArticle?>(null) }
    var selectedCollection by remember { mutableStateOf<com.example.coinidentifier.FrontEndUIUX.Screens.collection.Collection?>(null) }

    var exploreTabIndex by remember { mutableStateOf(0) }
    var collectionTabIndex by remember { mutableStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var currentCurrency by remember { mutableStateOf("PHP") }
    var showAddToCollectionDialog by remember { mutableStateOf(false) }

    val collections = remember {
        val savedCollections = loadCollectionsFromPreferences(sharedPreferences)
        mutableStateListOf(*savedCollections.toTypedArray())
    }

    LaunchedEffect(collections.size, collections.toList()) {
        saveCollectionsToPreferences(sharedPreferences, collections)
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
            if (destination == "Collection" && tabIndex != null) {
                collectionTabIndex = tabIndex
            }
        }
    }

    BackHandler(enabled = true) {
        when {
            selectedGuide != null -> selectedGuide = null
            selectedCoin != null -> selectedCoin = null
            selectedTrivia != null -> selectedTrivia = null
            selectedCollection != null -> selectedCollection = null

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

    val showBottomBar = currentScreen !in listOf("Splash", "Auth", "Login", "SignUp", "ContactSupport", "Search") &&
            selectedGuide == null && selectedCoin == null && selectedTrivia == null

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
                            onClick = {
                                // CLEAR ALL SELECTED ITEMS FIRST
                                selectedCollection = null
                                selectedGuide = null
                                selectedCoin = null
                                selectedTrivia = null
                                navigateTo(name)
                            }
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
                        onClick = {
                            // CLEAR ALL SELECTED ITEMS FIRST
                            selectedCollection = null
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
                selectedCollection != null -> {
                    CollectionDetailScreen(
                        collection = selectedCollection!!,
                        onBack = { selectedCollection = null },
                        onAddCoin = {
                            selectedCollection = null
                            navigateTo("Scan")
                        },
                        onNavigateToBottomNavScreen = { destination ->
                            selectedCollection = null
                            navigateTo(destination)
                        }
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
                            onCoinClick = { coin -> selectedCoin = coin },
                            onGuideClick = { guide -> selectedGuide = guide },
                            onTriviaClick = { trivia -> selectedTrivia = trivia }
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

                        "Scan" -> CameraScreen(
                            onResultReady = { _ -> currentScreen = "ScanResult" },
                            onNavigateToSnapHistory = {
                                navigateTo("Collection", tabIndex = 1)
                            },
                            onClose = { currentScreen = "Home" }
                        )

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
                            currentLanguage = currentLanguage,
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

                        "Collection" -> CollectionScreen(
                            collections = collections,
                            onAddCollection = { name, color ->
                                val newCollection = com.example.coinidentifier.FrontEndUIUX.Screens.collection.Collection(
                                    id = collections.maxOfOrNull { it.id }?.plus(1) ?: 1,
                                    name = name,
                                    coinCount = 0,
                                    iconColor = color
                                )
                                collections.add(newCollection)
                                saveCollectionsToPreferences(sharedPreferences, collections)
                            },
                            onOpenScanner = { navigateTo("Scan") },
                            onOpenCollectionDetail = { collection ->
                                selectedCollection = collection
                            },
                            initialTab = collectionTabIndex,
                            onSnapHistoryItemClick = { historyItem ->
                                Toast.makeText(
                                    context,
                                    "Viewing: ${historyItem.coinName}",
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            onDeleteCollection = { collection ->
                                collections.remove(collection)
                                saveCollectionsToPreferences(sharedPreferences, collections)
                            },
                            onRenameCollection = { collection, newName ->
                                val index = collections.indexOfFirst { it.id == collection.id }
                                if (index != -1) {
                                    collections[index] = collection.copy(name = newName)
                                    saveCollectionsToPreferences(sharedPreferences, collections)
                                }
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
                            CoinResultScreen(
                                coinResult = MockCoinResults.getOnePeso(),
                                resultType = ResultType.SUCCESS,
                                capturedImagePath = null,
                                onScanAgain = { currentScreen = "Scan" },
                                onAddToCollection = {
                                    showAddToCollectionDialog = true
                                },
                                onBack = { currentScreen = "Home" }
                            )

                            if (showAddToCollectionDialog) {
                                AddToCollectionDialog(
                                    onDismiss = { showAddToCollectionDialog = false },
                                    onSelectCollection = { collection: com.example.coinidentifier.FrontEndUIUX.Screens.collection.Collection ->
                                        Toast.makeText(
                                            context,
                                            "Added to ${collection.name}!",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        showAddToCollectionDialog = false
                                    },
                                    onCreateNew = {
                                        showAddToCollectionDialog = false
                                        navigateTo("Collection", tabIndex = 0)
                                        Toast.makeText(
                                            context,
                                            "Create a new collection",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                )
                            }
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

private fun saveCollectionsToPreferences(
    sharedPreferences: android.content.SharedPreferences,
    collections: List<com.example.coinidentifier.FrontEndUIUX.Screens.collection.Collection>
) {
    val collectionsJson = collections.joinToString(separator = "|||") { collection ->
        "${collection.id},${collection.name},${collection.coinCount},${collection.iconColor.value}"
    }
    sharedPreferences.edit {
        putString("saved_collections", collectionsJson)
    }
}

private fun loadCollectionsFromPreferences(
    sharedPreferences: android.content.SharedPreferences
): List<com.example.coinidentifier.FrontEndUIUX.Screens.collection.Collection> {
    val collectionsJson = sharedPreferences.getString("saved_collections", null)

    return if (collectionsJson.isNullOrEmpty()) {
        listOf(
            com.example.coinidentifier.FrontEndUIUX.Screens.collection.Collection(
                1, "Saved", 0, androidx.compose.ui.graphics.Color(0xFFFFCA28)
            )
        )
    } else {
        try {
            collectionsJson.split("|||").map { collectionStr ->
                val parts = collectionStr.split(",")
                com.example.coinidentifier.FrontEndUIUX.Screens.collection.Collection(
                    id = parts[0].toInt(),
                    name = parts[1],
                    coinCount = parts[2].toInt(),
                    iconColor = androidx.compose.ui.graphics.Color(parts[3].toULong())
                )
            }
        } catch (_: Exception) {
            listOf(
                com.example.coinidentifier.FrontEndUIUX.Screens.collection.Collection(
                    1, "Saved", 0, androidx.compose.ui.graphics.Color(0xFFFFCA28)
                )
            )
        }
    }
}