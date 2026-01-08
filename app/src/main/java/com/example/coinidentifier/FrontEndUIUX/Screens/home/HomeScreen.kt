package com.example.coinidentifier.FrontEndUIUX.Screens.home

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CenterFocusWeak
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.coinidentifier.data.CoinArticle
import com.example.coinidentifier.data.ContentDataManager
import com.example.coinidentifier.data.TriviaArticle
import com.example.coinidentifier.data.GuideArticle
import androidx.compose.material3.IconButton
import com.example.coinidentifier.backend.models.HomeViewModel
import com.example.coinidentifier.backend.services.CoinCapture

// --- STYLES ---
val TitleStyle = TextStyle(
    fontSize = 24.sp,
    fontWeight = FontWeight.Bold,
    letterSpacing = 0.sp
)

val SubtitleStyle = TextStyle(
    fontSize = 14.sp,
    fontWeight = FontWeight.Medium,
    color = Color.LightGray
)

@Composable
fun HomeScreenContent(
    onStartScan: () -> Unit,
    onOpenProfile: () -> Unit = {},
    onOpenNotifications: () -> Unit = {},
    onOpenSearch: (String) -> Unit = {},
    onShareApp: () -> Unit = {},
    currentCurrency: String = "PHP",
    onNavigateToAudioInfo: () -> Unit = {},
    onNavigateToHowToUse: () -> Unit = {},
    onNavigateToGuides: () -> Unit = {},
    onNavigateToHistory: () -> Unit = {},
    onNavigateToTrivia: () -> Unit = {}, // ADD THIS
    onCoinClick: (CoinArticle) -> Unit,
    onGuideClick: (GuideArticle) -> Unit,
    onTriviaClick: (TriviaArticle) -> Unit,
    authManager: com.example.coinidentifier.backend.services.AuthManager,
    onNavigateToCollection: () -> Unit = {},
    viewModel: HomeViewModel? = null
) {
    val cs = MaterialTheme.colorScheme
    val context = LocalContext.current

    var searchQuery by remember { mutableStateOf("") }
    var showAIChatbot by remember { mutableStateOf(false) }

    var isLoggedIn by remember { mutableStateOf(false) }
    var userCoins by remember { mutableStateOf<List<CoinCapture>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }

    // Get state from ViewModel if available
    if (viewModel != null) {
        val vmIsLoggedIn by viewModel.isLoggedIn.collectAsState()
        val vmUserCoins by viewModel.userCoins.collectAsState()
        val vmIsLoading by viewModel.isLoading.collectAsState()

        isLoggedIn = vmIsLoggedIn
        userCoins = vmUserCoins
        isLoading = vmIsLoading
    }

    val bgBrush = remember(cs.surface, cs.background) {
        Brush.radialGradient(
            colors = listOf(cs.surface, cs.background),
            radius = 1500f
        )
    }

    // Refresh data when screen appears
    LaunchedEffect(Unit) {
        viewModel?.loadUserCoins()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .background(bgBrush)
                .padding(16.dp)
        ) {
            HomeHeader(
                onProfileClick = onOpenProfile,
                onNotificationClick = onOpenNotifications,
                onShareClick = onShareApp
            )
            Spacer(modifier = Modifier.height(20.dp))

            SearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                onSearch = {
                    if (searchQuery.isNotBlank()) {
                        onOpenSearch(searchQuery)
                    }
                }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Collection Section (shows if user is logged in or in loading state)
            if (isLoading) {
                // Show loading indicator
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .padding(bottom = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = cs.primary)
                }
            } else if (isLoggedIn && userCoins.isNotEmpty()) {
                CollectionSummarySection(
                    coins = userCoins,
                    onSeeAllClick = onNavigateToCollection,
                    modifier = Modifier.padding(bottom = 24.dp)
                )
            } else if (!isLoggedIn) {
                // Show demo/guest view
                GuestCollectionSection(
                    onNavigateToCollection = onNavigateToCollection,
                    modifier = Modifier.padding(bottom = 24.dp)
                )
            }

            HeroSection(onStartScan)

            //Spacer(modifier = Modifier.height(24.dp))
            //StatsSection(currentCurrency = currentCurrency)

            Spacer(modifier = Modifier.height(32.dp))
            PesoCoinGuidesSection(
                onViewAll = onNavigateToGuides,
                onGuideClick = onGuideClick
            )

            Spacer(modifier = Modifier.height(32.dp))
            PhilippineCoinHistorySection(
                onViewAll = onNavigateToHistory,
                onCoinClick = onCoinClick
            )
            Spacer(modifier = Modifier.height(32.dp))
            ExchangeRatesSection()

            Spacer(modifier = Modifier.height(32.dp))
            DidYouKnowSection(
                onViewAll = onNavigateToTrivia, // ADD THIS
                onTriviaClick = onTriviaClick
            )

            Spacer(modifier = Modifier.height(32.dp))
            AccessibilityHelpSection(
                onNavigateToAudioInfo = onNavigateToAudioInfo,
                onNavigateToHowToUse = onNavigateToHowToUse
            )

            Spacer(modifier = Modifier.height(16.dp))
        }

        // Floating AI Chatbot Button
        FloatingActionButton(
            onClick = { showAIChatbot = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .size(64.dp),
            containerColor = cs.primary,
            elevation = FloatingActionButtonDefaults.elevation(
                defaultElevation = 8.dp,
                pressedElevation = 12.dp
            )
        ) {
            Box(contentAlignment = Alignment.Center) {
                // Pulsing animation for the AI icon
                val infiniteTransition = rememberInfiniteTransition(label = "ai_pulse")
                val scale by infiniteTransition.animateFloat(
                    initialValue = 1f,
                    targetValue = 1.1f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(1000, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "scale"
                )

                Icon(
                    imageVector = Icons.Filled.SmartToy,
                    contentDescription = "AI Assistant",
                    tint = cs.onPrimary,
                    modifier = Modifier
                        .size(28.dp)
                        .scale(scale)
                )
            }
        }
    }

    // AI Chatbot Dialog
    if (showAIChatbot) {
        com.example.coinidentifier.ai.AIAssistantDialog(
            onDismiss = { showAIChatbot = false }
        )
    }
}

@Composable
fun GuestCollectionSection(
    onNavigateToCollection: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = cs.surfaceVariant.copy(alpha = 0.8f)
        ),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, cs.outline.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                Icons.Filled.Collections,
                contentDescription = null,
                tint = cs.primary,
                modifier = Modifier.size(48.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Your Coin Collection",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = cs.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Sign in to save and track your coin collection",
                style = MaterialTheme.typography.bodyMedium,
                color = cs.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onNavigateToCollection,
                colors = ButtonDefaults.buttonColors(
                    containerColor = cs.primary
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("View Demo Collection")
            }
        }
    }
}

@Composable
fun CollectionSummarySection(
    coins: List<CoinCapture>,
    onSeeAllClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme

    val uniqueCoins = coins.distinctBy { it.id }.size
    val totalValue = coins.sumOf { it.reference_price?.toDoubleOrNull() ?: 0.0 }
    val recentCoins = coins.take(2)

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = cs.surfaceVariant.copy(alpha = 0.8f)
        ),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, cs.outline.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Header
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Your Coin Collection",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = cs.onSurface
                )
                Text(
                    text = "See All",
                    color = cs.primary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { onSeeAllClick() }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Stats Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = uniqueCoins.toString(),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = cs.primary
                    )
                    Text(
                        text = "Unique Coins",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "₱${String.format("%.2f", totalValue)}",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = cs.primary
                    )
                    Text(
                        text = "Total Value",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Recent Coins Preview
            if (recentCoins.isNotEmpty()) {
                Text(
                    text = "Recently Added:",
                    style = MaterialTheme.typography.labelMedium,
                    color = cs.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(8.dp))

                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    recentCoins.forEach { coin ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(cs.surface.copy(alpha = 0.9f))
                                    .border(1.dp, cs.outline.copy(alpha = 0.2f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "₱",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = cs.primary
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = coin.coin_name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = cs.onSurface
                                )
                                Text(
                                    text = coin.reference_price ?: "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = cs.onSurfaceVariant
                                )
                            }

                            Text(
                                text = "₱${String.format("%.2f", coin.reference_price ?: 0.0)}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = cs.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeHeader(
    onProfileClick: () -> Unit,
    onNotificationClick: () -> Unit,
    onShareClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.clickable { onProfileClick() }
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .shadow(10.dp, CircleShape, spotColor = cs.primary)
                    .clip(CircleShape)
                    .background(cs.primary),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .background(cs.onPrimary.copy(alpha = 0.25f), CircleShape)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = "Sinsilyo: Peso Coin Identifier",
                    style = SubtitleStyle.copy(fontSize = 11.sp),
                    color = cs.onBackground.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Mabuhay!",
                    style = TitleStyle.copy(color = cs.onBackground)
                )
            }
        }

        Row {
            GlassyIconButton(
                icon = Icons.Outlined.Notifications,
                onClick = onNotificationClick
            )
            Spacer(modifier = Modifier.width(8.dp))
            GlassyIconButton(
                icon = Icons.Filled.Share,
                onClick = onShareClick
            )
        }
    }
}

@Composable
private fun GlassyIconButton(icon: ImageVector, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme

    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(cs.onBackground.copy(alpha = 0.08f))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = cs.onBackground)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit
) {
    val cs = MaterialTheme.colorScheme

    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp)),
        placeholder = { Text("Search for coins", color = cs.onSurfaceVariant) },
        leadingIcon = {
            Icon(Icons.Filled.Search, contentDescription = "Search", tint = cs.primary)
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = onSearch) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Search",
                        tint = cs.primary
                    )
                }
            }
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = cs.primary,
            unfocusedBorderColor = cs.outline.copy(alpha = 0.35f),
            focusedContainerColor = cs.surface,
            unfocusedContainerColor = cs.surface,
            cursorColor = cs.primary
        ),
        shape = RoundedCornerShape(16.dp),
        singleLine = true,
        keyboardActions = androidx.compose.foundation.text.KeyboardActions(
            onSearch = { onSearch() }
        ),
        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions.Default.copy(
            imeAction = androidx.compose.ui.text.input.ImeAction.Search
        )
    )
}

@Composable
private fun HeroSection(onStartScan: () -> Unit) {
    val cs = MaterialTheme.colorScheme

    val infiniteTransition = rememberInfiniteTransition(label = "hero_animations")
    val floatOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 15f,
        animationSpec = infiniteRepeatable(tween(2000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "float"
    )
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(tween(1000, easing = LinearEasing), RepeatMode.Reverse),
        label = "pulse"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(320.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp),
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = cs.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 80.dp, bottom = 24.dp, start = 16.dp, end = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Identify your coin",
                        style = TitleStyle.copy(color = cs.onSurface, fontSize = 28.sp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Tap here to recognize a coin",
                        style = SubtitleStyle,
                        color = cs.onSurfaceVariant
                    )
                }

                Button(
                    onClick = onStartScan,
                    colors = ButtonDefaults.buttonColors(containerColor = cs.primary),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth(0.8f)
                        .height(56.dp)
                        .scale(pulseScale)
                        .shadow(15.dp, RoundedCornerShape(50), spotColor = cs.primary)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.CenterFocusWeak, contentDescription = null, tint = cs.onPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Scan Coin",
                            color = cs.onPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 0.dp)
                .offset(y = floatOffset.dp)
                .size(120.dp)
                .shadow(30.dp, CircleShape, spotColor = cs.primary)
                .clip(CircleShape)
                .background(cs.primary),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "₱",
                fontSize = 80.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF705000)
            )
        }
    }
}

/*Composable
private fun StatsSection(currentCurrency: String) {
    val cs = MaterialTheme.colorScheme
    val context = LocalContext.current

    val currencySymbol = remember(currentCurrency) {
        when (currentCurrency) {
            "USD" -> "$"
            "EUR" -> "€"
            "JPY" -> "¥"
            else -> "₱"
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(cs.surface.copy(alpha = 0.85f))
            .border(1.dp, cs.outline.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
            .clickable { Toast.makeText(context, "View detailed statistics", Toast.LENGTH_SHORT).show() }
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        StatItem("12", "Scanned")
        Box(
            modifier = Modifier
                .height(40.dp)
                .width(1.dp)
                .background(cs.outline.copy(alpha = 0.45f))
        )
        StatItem("${currencySymbol}1,250", "Total Value")
        Box(
            modifier = Modifier
                .height(40.dp)
                .width(1.dp)
                .background(cs.outline.copy(alpha = 0.45f))
        )
        StatItem(currentCurrency, "Currency")
    }
}

@Composable
private fun StatItem(value: String, label: String) {
    val cs = MaterialTheme.colorScheme

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            color = cs.primary,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )
        Text(
            text = label,
            color = cs.onSurfaceVariant,
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
*/
@Composable
private fun PesoCoinGuidesSection(onViewAll: () -> Unit, onGuideClick: (GuideArticle) -> Unit) {
    val cs = MaterialTheme.colorScheme

    val previewGuides = remember { ContentDataManager.guideArticles.take(3) }

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Peso Coin Guides",
                style = TitleStyle.copy(color = cs.onBackground, fontSize = 20.sp)
            )
            Text(
                text = "View All",
                color = cs.primary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onViewAll() }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            items(previewGuides) { article ->
                ArticleCard(article = article, onClick = { onGuideClick(article) })
            }
        }
    }
}

@Composable
private fun ArticleCard(article: GuideArticle, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme

    Card(
        modifier = Modifier
            .width(200.dp)
            .height(150.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = cs.surface),
        border = BorderStroke(1.dp, cs.outline.copy(alpha = 0.30f))
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // REPLACE THIS SECTION - ADD IMAGE LOADING
            if (article.imageUrl != null) {
                androidx.compose.foundation.Image(
                    painter = androidx.compose.ui.res.painterResource(id = article.imageUrl),
                    contentDescription = article.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                )
            } else {
                // Fallback placeholder
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(cs.surfaceVariant.copy(alpha = 0.5f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = null,
                        tint = cs.primary,
                        modifier = Modifier.size(48.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, cs.surface.copy(alpha = 0.9f))
                        )
                    )
            )

            Text(
                text = article.title,
                color = cs.onSurface,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                lineHeight = 16.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp)
            )
        }
    }
}

@Composable
private fun PhilippineCoinHistorySection(onViewAll: () -> Unit, onCoinClick: (CoinArticle) -> Unit) {
    val cs = MaterialTheme.colorScheme

    val previewCoins = remember { ContentDataManager.coinArticles.take(2) }

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Philippine Coin History",
                style = TitleStyle.copy(color = cs.onBackground, fontSize = 20.sp)
            )
            Text(
                text = "View All",
                color = cs.primary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onViewAll() }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            items(previewCoins) { coin ->
                CoinHistoryCard(coin = coin, onClick = { onCoinClick(coin) })
            }
        }
    }
}

@Composable
private fun CoinHistoryCard(coin: CoinArticle, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme

    Card(
        modifier = Modifier
            .width(160.dp)
            .height(200.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = cs.surface),
        border = BorderStroke(1.dp, cs.outline.copy(alpha = 0.30f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // REPLACE THIS SECTION - ADD IMAGE LOADING
            if (coin.imageUrl != null) {
                androidx.compose.foundation.Image(
                    painter = androidx.compose.ui.res.painterResource(id = coin.imageUrl),
                    contentDescription = coin.name,
                    modifier = Modifier
                        .size(90.dp)
                        .clip(CircleShape),
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .clip(CircleShape)
                        .background(cs.surfaceVariant.copy(alpha = 0.5f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.MonetizationOn,
                        contentDescription = null,
                        tint = cs.primary,
                        modifier = Modifier.size(50.dp)
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(coin.name, fontWeight = FontWeight.Bold, color = cs.onSurface, fontSize = 16.sp)
                Text(coin.figure, fontSize = 11.sp, color = cs.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(modifier = Modifier.height(4.dp))
                Text(coin.year, fontSize = 10.sp, color = cs.primary, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun ExchangeRatesSection() {
    val cs = MaterialTheme.colorScheme
    var exchangeRates by remember { mutableStateOf<com.example.coinidentifier.api.ExchangeRates?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var lastUpdateTime by remember { mutableStateOf("") }

    // Fetch exchange rates on first composition and refresh every 5 minutes
    LaunchedEffect(Unit) {
        while (true) {
            isLoading = true
            when (val result = com.example.coinidentifier.api.ExchangeRateService.fetchExchangeRates()) {
                is com.example.coinidentifier.api.ExchangeRateResult.Success -> {
                    exchangeRates = result.rates
                    errorMessage = null
                    val sdf = java.text.SimpleDateFormat("h:mm a", java.util.Locale.getDefault())
                    lastUpdateTime = sdf.format(result.rates.lastUpdate)
                }
                is com.example.coinidentifier.api.ExchangeRateResult.Error -> {
                    errorMessage = result.message
                }
                else -> {}
            }
            isLoading = false
            kotlinx.coroutines.delay(300000) // Refresh every 5 minutes (300000 ms)
        }
    }

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.AutoMirrored.Filled.TrendingUp, contentDescription = null, tint = cs.primary, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Peso Exchange Rates",
                        style = TitleStyle.copy(color = cs.onBackground, fontSize = 20.sp)
                    )
                }
                Text(
                    text = if (lastUpdateTime.isNotEmpty()) "Updated at $lastUpdateTime" else "Helpful for tourists and travelers",
                    style = SubtitleStyle.copy(fontSize = 12.sp),
                    color = cs.onSurfaceVariant
                )
            }

            // Animated "Live" badge with pulse effect
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(cs.primary.copy(alpha = 0.15f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                // Pulsing dot indicator
                val infiniteTransition = rememberInfiniteTransition(label = "live_pulse")
                val alpha by infiniteTransition.animateFloat(
                    initialValue = 0.3f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(1000, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "pulse_alpha"
                )

                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(cs.primary.copy(alpha = alpha))
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Live",
                    color = cs.primary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = cs.surface),
            border = BorderStroke(1.dp, cs.outline.copy(alpha = 0.30f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                if (isLoading && exchangeRates == null) {
                    // Show loading state
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(32.dp),
                            color = cs.primary
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            "Fetching live rates...",
                            color = cs.onSurfaceVariant,
                            fontSize = 14.sp
                        )
                    }
                } else if (errorMessage != null) {
                    // Show error with fallback rates
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Filled.Warning,
                                contentDescription = null,
                                tint = Color(0xFFFF9800),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Using cached rates",
                                fontSize = 12.sp,
                                color = cs.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        // Show fallback or last known rates
                        ExchangeRateItem("USD", "$1.00", "₱${String.format(java.util.Locale.US, "%.2f", exchangeRates?.usd ?: 57.50)}")
                        Spacer(modifier = Modifier.height(12.dp))
                        ExchangeRateItem("EUR", "€1.00", "₱${String.format(java.util.Locale.US, "%.2f", exchangeRates?.eur ?: 62.30)}")
                        Spacer(modifier = Modifier.height(12.dp))
                        ExchangeRateItem("JPY", "¥100", "₱${String.format(java.util.Locale.US, "%.2f", exchangeRates?.jpy ?: 38.40)}")
                    }
                } else if (exchangeRates != null) {
                    // Show live rates
                    ExchangeRateItem("USD", "$1.00", "₱${String.format(java.util.Locale.US, "%.2f", exchangeRates!!.usd)}")
                    Spacer(modifier = Modifier.height(12.dp))
                    ExchangeRateItem("EUR", "€1.00", "₱${String.format(java.util.Locale.US, "%.2f", exchangeRates!!.eur)}")
                    Spacer(modifier = Modifier.height(12.dp))
                    ExchangeRateItem("JPY", "¥100", "₱${String.format(java.util.Locale.US, "%.2f", exchangeRates!!.jpy)}")
                }
            }
        }
    }
}

@Composable
private fun ExchangeRateItem(currency: String, amount: String, phpValue: String) {
    val cs = MaterialTheme.colorScheme

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(cs.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Text(text = currency, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = cs.onSurfaceVariant)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(text = amount, color = cs.onSurface, fontWeight = FontWeight.Medium)
        }
        Text(text = phpValue, color = cs.primary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
}
@Composable
private fun DidYouKnowSection(
    onTriviaClick: (TriviaArticle) -> Unit,
    onViewAll: () -> Unit // ADD THIS PARAMETER
) {
    val cs = MaterialTheme.colorScheme

    Column {
        // ADD THIS ROW WITH VIEW ALL BUTTON
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Did You Know?",
                style = TitleStyle.copy(color = cs.onBackground, fontSize = 20.sp)
            )
            Text(
                text = "View All",
                color = cs.primary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onViewAll() }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            items(ContentDataManager.didYouKnowArticles) { item ->
                DidYouKnowCard(
                    article = item,
                    onClick = { onTriviaClick(item) }
                )
            }
        }
    }
}

@Composable
private fun DidYouKnowCard(article: TriviaArticle, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme

    Card(
        modifier = Modifier
            .width(240.dp)
            .height(120.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = cs.surface),
        border = BorderStroke(1.dp, cs.outline.copy(alpha = 0.30f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // REPLACE THIS SECTION - ADD IMAGE LOADING
            if (article.imageUrl != null) {
                androidx.compose.foundation.Image(
                    painter = androidx.compose.ui.res.painterResource(id = article.imageUrl),
                    contentDescription = article.title,
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape),
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(cs.primary.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = null,
                        tint = cs.primary,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = article.title,
                    color = cs.onSurface,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    lineHeight = 18.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = article.description,
                    color = cs.onSurfaceVariant,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun AccessibilityHelpSection(
    onNavigateToAudioInfo: () -> Unit,
    onNavigateToHowToUse: () -> Unit
) {
    val cs = MaterialTheme.colorScheme

    Column {
        Text(
            text = "Accessibility & Help",
            style = TitleStyle.copy(color = cs.onBackground, fontSize = 20.sp)
        )
        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(16.dp)) {
            AccessibilityCard(
                icon = Icons.AutoMirrored.Filled.VolumeUp,
                title = "Audio Assistance",
                description = "Hear the coin value spoken aloud",
                modifier = Modifier.weight(1f),
                onClick = { onNavigateToAudioInfo() }
            )

            AccessibilityCard(
                icon = Icons.AutoMirrored.Filled.HelpOutline,
                title = "How to Use Sinsilyo",
                description = "Step-by-step guide for beginners",
                modifier = Modifier.weight(1f),
                onClick = { onNavigateToHowToUse() }
            )
        }
    }
}

@Composable
private fun AccessibilityCard(
    icon: ImageVector,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Card(

        modifier = modifier
            .height(140.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = cs.surface),
        border = BorderStroke(1.dp, cs.outline.copy(alpha = 0.30f))
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(icon, contentDescription = null, tint = cs.primary, modifier = Modifier.size(32.dp))
            Column {
                Text(title, color = cs.onSurface, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(Modifier.height(4.dp))
                Text(description, color = cs.onSurfaceVariant, fontSize = 12.sp, lineHeight = 16.sp)
            }
        }
    }
}