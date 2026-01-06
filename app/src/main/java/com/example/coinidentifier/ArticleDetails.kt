package com.example.coinidentifier.FrontEndUIUX.Screens.explore

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.coinidentifier.data.*

/**
 * UNIFIED ARTICLE DETAIL SCREEN FOR GUIDES
 */
@Composable
fun GuideDetailScreen(
    guide: GuideArticle,
    onBack: () -> Unit
) {
    val cs = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(cs.background)
            .verticalScroll(rememberScrollState())
    ) {
        // HERO IMAGE WITH BACK BUTTON AND TITLE OVERLAY
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
        ) {
            // Image or Placeholder Background
            if (guide.imageUrl != null) {
                SubcomposeAsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(guide.imageUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = guide.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    loading = {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            CircularProgressIndicator(color = Color.White)
                        }
                    }
                )
            } else {
                // Placeholder background
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(cs.primaryContainer, cs.primary.copy(alpha = 0.4f))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.MenuBook,
                        contentDescription = null,
                        tint = cs.primary.copy(alpha = 0.3f),
                        modifier = Modifier.size(100.dp)
                    )
                }
            }

            // Dark gradient overlay for text readability
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.6f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.8f)
                            )
                        )
                    )
            )

            // Back button at top left
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(16.dp)
                    .background(Color.Black.copy(alpha = 0.3f), CircleShape)
                    .size(40.dp)
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }

            // Title at bottom
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(20.dp)
            ) {
                Text(
                    guide.title,
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 30.sp
                )
            }
        }

        // Content Section
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            // Meta info (read time)
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Schedule,
                        contentDescription = null,
                        tint = cs.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        guide.readTime,
                        color = cs.onSurfaceVariant,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Description
            Text(
                guide.description,
                color = cs.onSurfaceVariant,
                fontSize = 16.sp,
                lineHeight = 24.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(24.dp))

            HorizontalDivider(color = cs.outline.copy(alpha = 0.3f))

            Spacer(modifier = Modifier.height(24.dp))

            // Article content
            ArticleContent(content = guide.content, colorScheme = cs)

            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

/**
 * UNIFIED ARTICLE DETAIL SCREEN FOR COINS
 */
@Composable
fun CoinDetailScreen(
    coin: CoinArticle,
    onBack: () -> Unit
) {
    val cs = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(cs.background)
            .verticalScroll(rememberScrollState())
    ) {
        // HERO IMAGE WITH BACK BUTTON AND TITLE OVERLAY
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
        ) {
            // Image or Placeholder
            if (coin.imageUrl != null || coin.imageRes != null) {
                SubcomposeAsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(coin.imageUrl ?: coin.imageRes)
                        .crossfade(true)
                        .build(),
                    contentDescription = coin.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    loading = {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            CircularProgressIndicator(color = Color.White)
                        }
                    }
                )
            } else {
                // Gold gradient background for coins
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                listOf(Color(0xFFFFD700), Color(0xFFB8860B))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.MonetizationOn,
                        contentDescription = null,
                        tint = Color(0xFF705000).copy(alpha = 0.3f),
                        modifier = Modifier.size(150.dp)
                    )
                }
            }

            // Dark overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.5f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.7f)
                            )
                        )
                    )
            )

            // Back button
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(16.dp)
                    .background(Color.Black.copy(alpha = 0.3f), CircleShape)
                    .size(40.dp)
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }

            // Title
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(20.dp)
            ) {
                Text(
                    coin.name,
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "${coin.figure} | ${coin.year}",
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 16.sp
                )
            }
        }

        // Content
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            // Specifications
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (coin.diameter != null) {
                    SpecCard(
                        label = "Diameter",
                        value = coin.diameter,
                        icon = Icons.Filled.Circle,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (coin.weight != null) {
                    SpecCard(
                        label = "Weight",
                        value = coin.weight,
                        icon = Icons.Filled.Scale,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = cs.surfaceVariant.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Composition",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = cs.onSurfaceVariant
                    )
                    Text(
                        coin.composition,
                        fontSize = 16.sp,
                        color = cs.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Description
            Text(
                coin.description,
                color = cs.onSurface,
                fontSize = 16.sp,
                lineHeight = 26.sp
            )

            if (coin.content != null) {
                Spacer(modifier = Modifier.height(24.dp))
                HorizontalDivider(color = cs.outline.copy(alpha = 0.3f))
                Spacer(modifier = Modifier.height(24.dp))
                ArticleContent(content = coin.content, colorScheme = cs)
            }

            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

/**
 * UNIFIED ARTICLE DETAIL SCREEN FOR TRIVIA
 */
@Composable
fun TriviaDetailScreen(
    trivia: TriviaArticle,
    onBack: () -> Unit
) {
    val cs = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(cs.background)
            .verticalScroll(rememberScrollState())
    ) {
        // HERO IMAGE WITH BACK BUTTON AND TITLE OVERLAY
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
        ) {
            // Image or Placeholder
            if (trivia.imageUrl != null) {
                SubcomposeAsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(trivia.imageUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = trivia.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    loading = {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            CircularProgressIndicator(color = Color.White)
                        }
                    }
                )
            } else {
                // Orange gradient for trivia
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFFFFA726), Color(0xFFFF7043))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.Lightbulb,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.3f),
                        modifier = Modifier.size(120.dp)
                    )
                }
            }

            // Dark overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.5f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.7f)
                            )
                        )
                    )
            )

            // Back button
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(16.dp)
                    .background(Color.Black.copy(alpha = 0.3f), CircleShape)
                    .size(40.dp)
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }

            // Title
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(20.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color.White)
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        "DID YOU KNOW?",
                        color = Color(0xFFFF6F00),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    trivia.title,
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 28.sp
                )
            }
        }

        // Content
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            // Description
            Text(
                trivia.description,
                color = cs.onSurface,
                fontSize = 16.sp,
                lineHeight = 24.sp,
                fontWeight = FontWeight.Medium
            )

            if (trivia.content != null) {
                Spacer(modifier = Modifier.height(24.dp))
                HorizontalDivider(color = cs.outline.copy(alpha = 0.3f))
                Spacer(modifier = Modifier.height(24.dp))
                ArticleContent(content = trivia.content, colorScheme = cs)
            }

            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

// Helper composable for spec cards
@Composable
private fun SpecCard(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme

    Card(
        modifier = modifier.height(90.dp),
        colors = CardDefaults.cardColors(containerColor = cs.surface),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, null, tint = cs.primary, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.height(6.dp))
            Text(value, color = cs.onSurface, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(label, color = cs.onSurfaceVariant, fontSize = 11.sp)
        }
    }
}

/**
 * HTML-like content parser - IMPROVED READABILITY
 */
@Composable
private fun ArticleContent(content: String, colorScheme: androidx.compose.material3.ColorScheme) {
    val lines = content.split("\n").filter { it.isNotBlank() }

    lines.forEach { line ->
        when {
            line.trim().startsWith("<h2>") -> {
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    line.replace("<h2>", "").replace("</h2>", "").trim(),
                    color = colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    lineHeight = 28.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
            line.trim().startsWith("<h3>") -> {
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    line.replace("<h3>", "").replace("</h3>", "").trim(),
                    color = colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp,
                    lineHeight = 26.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
            }
            line.trim().startsWith("<p><strong>") -> {
                Text(
                    line.replace("<p><strong>", "")
                        .replace("</strong></p>", "")
                        .replace("<strong>", "")
                        .replace("</strong>", "")
                        .replace("<p>", "")
                        .replace("</p>", "")
                        .trim(),
                    color = colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    lineHeight = 26.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
            }
            line.trim().startsWith("<p>") -> {
                val cleanText = line.replace("<p>", "")
                    .replace("</p>", "")
                    .replace("<strong>", "")
                    .replace("</strong>", "")
                    .trim()

                Text(
                    cleanText,
                    color = colorScheme.onSurface,
                    fontSize = 16.sp,
                    lineHeight = 28.sp
                )
                Spacer(modifier = Modifier.height(14.dp))
            }
            else -> {
                if (line.trim().isNotEmpty()) {
                    Text(
                        line.replace("<strong>", "")
                            .replace("</strong>", "")
                            .trim(),
                        color = colorScheme.onSurface,
                        fontSize = 16.sp,
                        lineHeight = 28.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }
    }
}