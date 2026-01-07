package com.example.coinidentifier.FrontEndUIUX.Screens.explore

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.coinidentifier.data.*

@Composable
fun ExploreScreen(
    onCoinClick: (CoinArticle) -> Unit,
    onGuideClick: (GuideArticle) -> Unit,
    onTriviaClick: (TriviaArticle) -> Unit,
    onBack: () -> Unit,
    initialTabIndex: Int = 0
) {
    var selectedTab by remember { mutableStateOf(initialTabIndex) }
    var searchQuery by remember { mutableStateOf("") }
    val cs = MaterialTheme.colorScheme

    LaunchedEffect(initialTabIndex) {
        selectedTab = initialTabIndex
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(cs.background)
    ) {
        // ENHANCED HEADER WITH GRADIENT
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = cs.surface,
            shadowElevation = 4.dp
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                cs.primary.copy(alpha = 0.12f),
                                cs.secondary.copy(alpha = 0.08f),
                                Color.Transparent
                            )
                        )
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                "Explore",
                                fontSize = 32.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = cs.onSurface,
                                letterSpacing = (-0.5).sp
                            )
                            Text(
                                "Discover coins & knowledge",
                                fontSize = 14.sp,
                                color = cs.onSurfaceVariant,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }

                        // Stats indicator
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StatsChip(
                                value = ContentDataManager.guideArticles.size.toString(),
                                label = "Guides",
                                cs = cs
                            )
                            StatsChip(
                                value = ContentDataManager.coinArticles.size.toString(),
                                label = "Coins",
                                cs = cs
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // ENHANCED SEARCH BAR
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Search guides, coins, trivia...", color = cs.onSurfaceVariant) },
                        leadingIcon = {
                            Icon(
                                Icons.Filled.Search,
                                contentDescription = "Search",
                                tint = cs.primary
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(
                                        Icons.Filled.Clear,
                                        contentDescription = "Clear",
                                        tint = cs.onSurfaceVariant
                                    )
                                }
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = cs.primary,
                            unfocusedBorderColor = cs.outline.copy(alpha = 0.3f),
                            focusedContainerColor = cs.surface,
                            unfocusedContainerColor = cs.surface
                        ),
                        singleLine = true
                    )
                }
            }
        }

        // ENHANCED TAB ROW WITH MODERN STYLING
        TabRow(
            selectedTabIndex = selectedTab,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(top = 12.dp),
            containerColor = Color.Transparent,
            contentColor = cs.primary,
            indicator = { tabPositions ->
                if (selectedTab < tabPositions.size) {
                    Box(
                        Modifier
                            .tabIndicatorOffset(tabPositions[selectedTab])
                            .height(4.dp)
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                            .background(cs.primary)
                    )
                }
            },
            divider = {}
        ) {
            listOf(
                Triple(0, Icons.AutoMirrored.Filled.MenuBook, "Guides"),
                Triple(1, Icons.Filled.MonetizationOn, "Coins"),
                Triple(2, Icons.Filled.Lightbulb, "Trivia")
            ).forEach { (index, icon, label) ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    modifier = Modifier.padding(vertical = 14.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(if (selectedTab == index) 42.dp else 38.dp)
                                .clip(CircleShape)
                                .background(
                                    if (selectedTab == index)
                                        cs.primaryContainer
                                    else
                                        cs.surfaceVariant.copy(alpha = 0.5f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                icon,
                                contentDescription = null,
                                modifier = Modifier.size(if (selectedTab == index) 22.dp else 20.dp),
                                tint = if (selectedTab == index) cs.onPrimaryContainer else cs.onSurfaceVariant
                            )
                        }
                        Text(
                            label,
                            fontSize = if (selectedTab == index) 13.sp else 12.sp,
                            fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium,
                            color = if (selectedTab == index) cs.primary else cs.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // CONTENT
        when (selectedTab) {
            0 -> GuidesTabContent(searchQuery, onGuideClick)
            1 -> CoinsTabContent(searchQuery, onCoinClick)
            2 -> TriviaTabContent(searchQuery, onTriviaClick)
        }
    }
}

@Composable
private fun StatsChip(value: String, label: String, cs: ColorScheme) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = cs.secondaryContainer.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                value,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = cs.onSecondaryContainer
            )
            Text(
                label,
                fontSize = 10.sp,
                color = cs.onSecondaryContainer.copy(alpha = 0.7f),
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun GuidesTabContent(searchQuery: String, onGuideClick: (GuideArticle) -> Unit) {
    val guides = remember { ContentDataManager.guideArticles }
    val filteredGuides = remember(searchQuery, guides) {
        if (searchQuery.isBlank()) guides
        else guides.filter { it.title.contains(searchQuery, true) || it.description.contains(searchQuery, true) }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(filteredGuides) { guide ->
            GuideArticleCardLandscape(guide = guide, onClick = { onGuideClick(guide) })
        }
    }
}

@Composable
private fun CoinsTabContent(searchQuery: String, onCoinClick: (CoinArticle) -> Unit) {
    val coins = remember { ContentDataManager.coinArticles }
    val filteredCoins = remember(searchQuery, coins) {
        if (searchQuery.isBlank()) coins
        else coins.filter { it.name.contains(searchQuery, true) || it.figure.contains(searchQuery, true) }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(filteredCoins) { coin ->
            CoinArticleCardEnhanced(coin = coin, onClick = { onCoinClick(coin) })
        }
    }
}

@Composable
private fun TriviaTabContent(searchQuery: String, onTriviaClick: (TriviaArticle) -> Unit) {
    val triviaList = remember { ContentDataManager.didYouKnowArticles }
    val filteredTrivia = remember(searchQuery, triviaList) {
        if (searchQuery.isBlank()) triviaList
        else triviaList.filter { it.title.contains(searchQuery, true) || it.description.contains(searchQuery, true) }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(filteredTrivia) { trivia ->
            TriviaArticleCard(trivia = trivia, onClick = { onTriviaClick(trivia) })
        }
    }
}

// IMPROVED GUIDE CARD - TALLER IMAGE
@Composable
private fun GuideArticleCardLandscape(guide: GuideArticle, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp), // INCREASED FROM 180dp
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = cs.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // ACTUAL IMAGE - NOW 65% HEIGHT
            if (guide.imageUrl != null) {
                Image(
                    painter = painterResource(id = guide.imageUrl),
                    contentDescription = guide.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.65f),
                    contentScale = ContentScale.Crop
                )
            } else {
                // Fallback gradient background with icon if no image
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.65f)
                        .background(Brush.verticalGradient(listOf(cs.primaryContainer, cs.primary.copy(alpha = 0.4f)))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = cs.primary, modifier = Modifier.size(56.dp))
                }
            }

            // CONTENT AT BOTTOM
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomStart)
                    .background(cs.surface)
                    .padding(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(cs.primary.copy(alpha = 0.15f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text("GUIDE", color = cs.primary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(text = guide.title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = cs.onSurface, maxLines = 2)

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = guide.readTime, fontSize = 12.sp, color = cs.onSurfaceVariant)

                    TextButton(
                        onClick = onClick,
                        colors = ButtonDefaults.textButtonColors(contentColor = cs.primary)
                    ) {
                        Text("Read More", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun CoinArticleCardEnhanced(coin: CoinArticle, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(20.dp)),
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = cs.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Coin image
            if (coin.imageUrl != null) {
                Image(
                    painter = painterResource(id = coin.imageUrl),
                    contentDescription = coin.name,
                    modifier = Modifier
                        .size(100.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(
                            width = 2.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFFFFE44D),
                                    Color(0xFFD4AF37)
                                )
                            ),
                            shape = RoundedCornerShape(16.dp)
                        ),
                    contentScale = ContentScale.Crop
                )
            } else {
                // Fallback with gradient background
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFFFFD700),
                                    Color(0xFFB8860B)
                                )
                            )
                        )
                        .border(
                            width = 2.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFFFFE44D),
                                    Color(0xFFD4AF37)
                                )
                            ),
                            shape = RoundedCornerShape(16.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.MonetizationOn,
                        contentDescription = null,
                        tint = cs.primary,
                        modifier = Modifier.size(56.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFFFFB300).copy(alpha = 0.2f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        "COIN",
                        color = Color(0xFFFF8F00),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = coin.name,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = cs.onSurface
                )
                Text(
                    text = coin.figure,
                    fontSize = 14.sp,
                    color = cs.primary,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.CalendarToday,
                        contentDescription = null,
                        tint = cs.onSurfaceVariant,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${coin.year} • ${coin.composition}",
                        fontSize = 12.sp,
                        color = cs.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                TextButton(
                    onClick = onClick,
                    colors = ButtonDefaults.textButtonColors(contentColor = cs.primary),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text("Learn More", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TriviaArticleCard(trivia: TriviaArticle, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(20.dp)),
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = cs.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column {
            // Header image
            if (trivia.imageUrl != null) {
                Image(
                    painter = painterResource(id = trivia.imageUrl),
                    contentDescription = trivia.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    contentScale = ContentScale.Crop
                )
            } else {
                // Fallback gradient with icon
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFFFFA726),
                                    Color(0xFFFF7043)
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.Lightbulb,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(56.dp)
                    )
                }
            }

            Column(modifier = Modifier.padding(20.dp)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFFFFA726).copy(alpha = 0.2f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        "DID YOU KNOW?",
                        color = Color(0xFFFF6F00),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = trivia.title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = cs.onSurface,
                    maxLines = 2
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = trivia.description,
                    fontSize = 14.sp,
                    color = cs.onSurfaceVariant,
                    maxLines = 3,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = Color(0xFFFFA726),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            "Fun Fact",
                            fontSize = 12.sp,
                            color = cs.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    TextButton(
                        onClick = onClick,
                        colors = ButtonDefaults.textButtonColors(contentColor = cs.primary),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("Discover", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}