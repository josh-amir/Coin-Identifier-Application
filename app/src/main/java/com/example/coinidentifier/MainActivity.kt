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
import androidx.compose.ui.unit.sp
import com.example.coinidentifier.data.AuthManager
import com.example.coinidentifier.data.CoinArticle
import com.example.coinidentifier.data.CoinCaptureService
import com.example.coinidentifier.ui.theme.CoinIdentifierTheme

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
    var collectionInitialTab by remember { mutableStateOf(0) }
    var selectedCoin by remember { mutableStateOf<CoinArticle?>(null) }
    var selectedGuide by remember { mutableStateOf<com.example.coinidentifier.data.GuideArticle?>(null) }
    var selectedTrivia by remember { mutableStateOf<com.example.coinidentifier.data.TriviaArticle?>(null) }

    var coinResultToShow by remember { mutableStateOf<CoinResult?>(null) }
    var capturedImagePath by remember { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    val authManager = remember { AuthManager(context) }
    val coinCaptureService = remember { CoinCaptureService(context) }

    val showBottomBar = when (currentScreen) {
        "Splash", "Auth", "Login", "SignUp", "CoinDetail", "GuideDetail", 
        "TriviaDetail", "CoinResult", "Profile" -> false
        else -> true
    }

    val viewModel = remember {
        HomeViewModel(authManager, coinCaptureService)
    }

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
                                fontSize = 10.sp,
                                color = if (currentScreen == "Collection") MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        selected = currentScreen == "Collection",
                        onClick = {
                            collectionInitialTab = 0
                            currentScreen = "Collection"
                        }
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
                    authManager = authManager,
                )

                "Home" -> {
                    if (selectedCoin != null) {
                        CoinDetailScreen(
                            coin = selectedCoin!!,
                            onBack = { selectedCoin = null }
                        )
                    } else if (selectedGuide != null) {
                        GuideDetailScreen(
                            guide = selectedGuide!!,
                            onBack = { selectedGuide = null }
                        )
                    } else if (selectedTrivia != null) {
                        TriviaDetailScreen(
                            trivia = selectedTrivia!!,
                            onBack = { selectedTrivia = null }
                        )
                    } else {
                        HomeScreenContent(
                            onStartScan = { currentScreen = "Scan" },
                            onOpenProfile = { currentScreen = "Profile" },
                            onOpenNotifications = {
                                Toast.makeText(context, "Notifications", Toast.LENGTH_SHORT).show()
                            },
                            onOpenSearch = { query ->
                                Toast.makeText(context, "Search: $query", Toast.LENGTH_SHORT).show()
                            },
                            onShareApp = {
                                Toast.makeText(context, "Share App", Toast.LENGTH_SHORT).show()
                            },
                            onNavigateToAudioInfo = {
                                Toast.makeText(context, "Audio Info", Toast.LENGTH_SHORT).show()
                            },
                            onNavigateToHowToUse = {
                                Toast.makeText(context, "How to Use", Toast.LENGTH_SHORT).show()
                            },
                            onNavigateToGuides = {
                                Toast.makeText(context, "Guides", Toast.LENGTH_SHORT).show()
                            },
                            onNavigateToHistory = {
                                Toast.makeText(context, "History", Toast.LENGTH_SHORT).show()
                            },
                            onNavigateToTrivia = {
                                Toast.makeText(context, "Trivia", Toast.LENGTH_SHORT).show()
                            },
                            onCoinClick = { coin ->
                                selectedCoin = coin
                                currentScreen = "Home"
                            },
                            onGuideClick = { guide ->
                                selectedGuide = guide
                                currentScreen = "Home"
                            },
                            onTriviaClick = { trivia ->
                                selectedTrivia = trivia
                                currentScreen = "Home"
                            },
                            authManager = authManager,
                            onNavigateToCollection = {
                                collectionInitialTab = 0
                                currentScreen = "Collection"
                            },
                            viewModel = viewModel
                        )
                    }
                }

                "Scan" -> CameraScreen(
                    onNavigateToResult = { imagePath, prediction ->
                        capturedImagePath = imagePath
                        coinResultToShow = prediction.toCoinResult()
                        currentScreen = "CoinResult"
                    },
                    onNavigateToSnapHistory = {
                        collectionInitialTab = 1
                        currentScreen = "Collection"
                    }
                )

                "Settings" -> SettingsScreen(
                    onOpenTeam = { currentScreen = "Team" },
                    onOpenProfile = { currentScreen = "Profile" },
                    darkThemeEnabled = darkTheme,
                    onDarkThemeEnabledChange = onDarkThemeChange,
                    onClearScanHistory = {
                        Toast.makeText(context, "Scan history cleared", Toast.LENGTH_SHORT).show()
                    },
                    onDeleteAllUserCaptures = {
                        Toast.makeText(context, "User captures deleted", Toast.LENGTH_SHORT).show()
                    }
                )

                "Team" -> DevelopersScreen()

                "Profile" -> ProfileScreen(
                    onBack = { currentScreen = "Home" }
                )

                "Collection" -> CollectionScreen(
                    onOpenScanner = { currentScreen = "Scan" },
                    onOpenCollectionDetail = { collection ->
                        Toast.makeText(context, "Opening ${collection.name}", Toast.LENGTH_SHORT).show()
                    },
                    onSnapHistoryItemClick = { snapItem ->
                        Toast.makeText(context, "Clicked ${snapItem.coinName}", Toast.LENGTH_SHORT).show()
                    },
                    initialTab = collectionInitialTab
                )

                "Explore" -> {
                    if (selectedCoin != null) {
                        CoinDetailScreen(
                            coin = selectedCoin!!,
                            onBack = { selectedCoin = null }
                        )
                    } else if (selectedGuide != null) {
                        GuideDetailScreen(
                            guide = selectedGuide!!,
                            onBack = { selectedGuide = null }
                        )
                    } else if (selectedTrivia != null) {
                        TriviaDetailScreen(
                            trivia = selectedTrivia!!,
                            onBack = { selectedTrivia = null }
                        )
                    } else {
                        ExploreScreen(
                            onCoinClick = { coin ->
                                selectedCoin = coin
                                currentScreen = "Explore"
                            },
                            onGuideClick = { guide ->
                                selectedGuide = guide
                                currentScreen = "Explore"
                            },
                            onTriviaClick = { trivia ->
                                selectedTrivia = trivia
                                currentScreen = "Explore"
                            }
                        )
                    }
                }

                "CoinDetail" -> {
                    selectedCoin?.let { coin ->
                        CoinDetailScreen(
                            coin = coin,
                            onBack = {
                                selectedCoin = null
                                currentScreen = "Home"
                            }
                        )
                    }
                }

                "GuideDetail" -> {
                    selectedGuide?.let { guide ->
                        GuideDetailScreen(
                            guide = guide,
                            onBack = {
                                selectedGuide = null
                                currentScreen = "Home"
                            }
                        )
                    }
                }

                "TriviaDetail" -> {
                    selectedTrivia?.let { trivia ->
                        TriviaDetailScreen(
                            trivia = trivia,
                            onBack = {
                                selectedTrivia = null
                                currentScreen = "Home"
                            }
                        )
                    }
                }

                "CoinResult" -> {
                    coinResultToShow?.let { result ->
                        CoinResultScreen(
                            coinResult = result,
                            resultType = if (result.isNGC) ResultType.SUCCESS else ResultType.NOT_NGC,
                            capturedImagePath = capturedImagePath,
                            onScanAgain = { currentScreen = "Scan" },
                            onAddToCollection = {
                                Toast.makeText(context, "Added to collection!", Toast.LENGTH_SHORT).show()
                                collectionInitialTab = 1
                                currentScreen = "Collection"
                            },
                            onBack = { currentScreen = "Scan" }
                        )
                    }
                }
            }
        }
    }
}
