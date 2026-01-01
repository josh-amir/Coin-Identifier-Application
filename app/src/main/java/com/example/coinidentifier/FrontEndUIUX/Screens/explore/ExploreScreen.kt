package com.example.coinidentifier.FrontEndUIUX.Screens.explore

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.coinidentifier.data.*

@Composable
fun ExploreScreen(
    onCoinClick: (CoinArticle) -> Unit,
    onGuideClick: (GuideArticle) -> Unit,
    onTriviaClick: (TriviaArticle) -> Unit,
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
        // IMPROVED HEADER - NO BACK ARROW, EMPHASIZED TITLE
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Explore",
                fontSize = 32.sp, // Consistent with other screens
                fontWeight = FontWeight.Bold,
                color = cs.onBackground
            )
        }

        // SEARCH BAR
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            placeholder = { Text("Search content") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search") },
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = cs.primary,
                unfocusedBorderColor = cs.outline.copy(alpha = 0.5f)
            ),
            singleLine = true
        )

        // IMPROVED TAB ROW - MORE SPACE, BETTER STYLING
        TabRow(
            selectedTabIndex = selectedTab,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(top = 8.dp),
            containerColor = Color.Transparent,
            contentColor = cs.primary,
            indicator = { tabPositions ->
                if (selectedTab < tabPositions.size) {
                    Box(
                        Modifier
                            .tabIndicatorOffset(tabPositions[selectedTab])
                            .height(3.dp)
                            .background(cs.primary, RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                    )
                }
            },
            divider = {}
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                modifier = Modifier.padding(vertical = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = if (selectedTab == 0) cs.primary else cs.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                    Text(
                        "Guides",
                        fontSize = 16.sp,
                        fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal,
                        color = if (selectedTab == 0) cs.primary else cs.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                }
            }

            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                modifier = Modifier.padding(vertical = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Filled.MonetizationOn,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = if (selectedTab == 1) cs.primary else cs.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                    Text(
                        "Coins",
                        fontSize = 16.sp,
                        fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal,
                        color = if (selectedTab == 1) cs.primary else cs.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                }
            }

            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                modifier = Modifier.padding(vertical = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Filled.Lightbulb,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = if (selectedTab == 2) cs.primary else cs.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                    Text(
                        "Trivia",
                        fontSize = 16.sp,
                        fontWeight = if (selectedTab == 2) FontWeight.Bold else FontWeight.Normal,
                        color = if (selectedTab == 2) cs.primary else cs.onSurfaceVariant.copy(alpha = 0.6f)
                    )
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
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.65f)
            ) {
                if (guide.imageUrl != null) {
                    androidx.compose.foundation.Image(
                        painter = androidx.compose.ui.res.painterResource(id = guide.imageUrl),
                        contentDescription = guide.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.verticalGradient(listOf(cs.primaryContainer, cs.primary.copy(alpha = 0.4f)))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = cs.primary, modifier = Modifier.size(56.dp))
                    }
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
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cs.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (coin.imageUrl != null) {
                androidx.compose.foundation.Image(
                    painter = androidx.compose.ui.res.painterResource(id = coin.imageUrl),
                    contentDescription = coin.name,
                    modifier = Modifier
                        .size(100.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Brush.radialGradient(listOf(Color(0xFFFFD700), Color(0xFFB8860B)))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.MonetizationOn, contentDescription = null, tint = Color(0xFF705000), modifier = Modifier.size(60.dp))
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
                    Text("COIN", color = Color(0xFFFF8F00), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(text = coin.name, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = cs.onSurface)
                Text(text = coin.figure, fontSize = 14.sp, color = cs.primary, fontWeight = FontWeight.Medium)

                Spacer(modifier = Modifier.height(4.dp))

                Text(text = "${coin.year} • ${coin.composition}", fontSize = 12.sp, color = cs.onSurfaceVariant)

                Spacer(modifier = Modifier.height(8.dp))

                TextButton(
                    onClick = onClick,
                    colors = ButtonDefaults.textButtonColors(contentColor = cs.primary),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text("Read More", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
private fun TriviaArticleCard(trivia: TriviaArticle, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme

    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cs.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column {
            if (trivia.imageUrl != null) {
                androidx.compose.foundation.Image(
                    painter = androidx.compose.ui.res.painterResource(id = trivia.imageUrl),
                    contentDescription = trivia.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .background(Brush.horizontalGradient(listOf(Color(0xFFFFA726), Color(0xFFFF7043)))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Lightbulb, contentDescription = null, tint = Color.White, modifier = Modifier.size(48.dp))
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFFFFA726).copy(alpha = 0.2f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text("DID YOU KNOW?", color = Color(0xFFFF6F00), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(text = trivia.title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = cs.onSurface, maxLines = 2)

                Spacer(modifier = Modifier.height(8.dp))

                Text(text = trivia.description, fontSize = 14.sp, color = cs.onSurfaceVariant, maxLines = 3)

                Spacer(modifier = Modifier.height(8.dp))

                TextButton(
                    onClick = onClick,
                    colors = ButtonDefaults.textButtonColors(contentColor = cs.primary),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text("Read More", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}