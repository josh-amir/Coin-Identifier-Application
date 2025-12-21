package com.example.coinidentifier.FrontEndUIUX.Screens.home

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Adjust
import androidx.compose.material.icons.filled.CenterFocusWeak
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Toll
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// --- STYLES (kept as-is for compatibility with other files) ---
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
fun HomeScreenContent(onStartScan: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val context = LocalContext.current

    var isVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { isVisible = true }

    // Theme-aware spotlight background
    val bgBrush = Brush.radialGradient(
        colors = listOf(cs.surface, cs.background),
        radius = 1500f
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(bgBrush)
            .padding(16.dp)
    ) {
        AnimatedVisibility(
            visible = isVisible,
            enter = slideInVertically(initialOffsetY = { 50 }) + fadeIn(animationSpec = tween(800))
        ) {
            Column {
                HomeHeader()
                Spacer(modifier = Modifier.height(24.dp))
                StatsSection()
                Spacer(modifier = Modifier.height(24.dp))
                HeroSection(onStartScan)
                Spacer(modifier = Modifier.height(24.dp))
                ActionButtons()
                Spacer(modifier = Modifier.height(32.dp))
                HistorySection()
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }
}

@Composable
private fun HomeHeader() {
    val cs = MaterialTheme.colorScheme
    val context = LocalContext.current

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .shadow(10.dp, CircleShape, spotColor = cs.primary)
                    .clip(CircleShape)
                    .background(cs.primary),
                contentAlignment = Alignment.Center
            ) {
                // Header logo (simple)
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .background(cs.onPrimary.copy(alpha = 0.25f), CircleShape)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = "Mabuhay,",
                    style = SubtitleStyle,
                    color = cs.onBackground.copy(alpha = 0.85f)
                )
                Text(
                    text = "Coin Hunter",
                    style = TitleStyle.copy(color = cs.onBackground)
                )
            }
        }

        Row {
            GlassyIconButton(
                icon = Icons.Outlined.Notifications,
                onClick = {
                    Toast.makeText(context, "No new notifications", Toast.LENGTH_SHORT).show()
                }
            )
            Spacer(modifier = Modifier.width(8.dp))
            GlassyIconButton(
                icon = Icons.Filled.Search,
                onClick = {
                    Toast.makeText(context, "Search feature coming soon!", Toast.LENGTH_SHORT).show()
                }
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

@Composable
private fun StatsSection() {
    val cs = MaterialTheme.colorScheme
    val context = LocalContext.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(cs.surface.copy(alpha = 0.85f))
            .border(1.dp, cs.outline.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
            .clickable {
                Toast.makeText(context, "View detailed statistics", Toast.LENGTH_SHORT).show()
            }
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
        StatItem("₱1,250", "Value")
        Box(
            modifier = Modifier
                .height(40.dp)
                .width(1.dp)
                .background(cs.outline.copy(alpha = 0.45f))
        )
        StatItem("Lvl 5", "Rank")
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
            fontSize = 12.sp
        )
    }
}

@Composable
private fun HeroSection(onStartScan: () -> Unit) {
    val cs = MaterialTheme.colorScheme

    val infiniteTransition = rememberInfiniteTransition(label = "hero_animations")
    val floatOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 15f,
        animationSpec = infiniteRepeatable(
            tween(2000, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "float"
    )
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            tween(1000, easing = LinearEasing),
            RepeatMode.Reverse
        ),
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
                        style = TitleStyle.copy(
                            color = cs.onSurface,
                            fontSize = 28.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Tap button to start AI scan",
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
                        Icon(
                            Icons.Filled.CenterFocusWeak,
                            contentDescription = null,
                            tint = cs.onPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Identify",
                            color = cs.onPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }

        // Floating coin badge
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
                color = Color(0xFF705000) // Bronze color (stays readable on gold)
            )
        }
    }
}

@Composable
private fun ActionButtons() {
    Row(modifier = Modifier.fillMaxWidth()) {
        DashboardButton("Bangko Sentral", Icons.Filled.AccountBalance, Modifier.weight(1f))
        Spacer(modifier = Modifier.width(16.dp))
        DashboardButton("Authenticate", Icons.Filled.VerifiedUser, Modifier.weight(1f))
    }
}

@Composable
private fun DashboardButton(text: String, icon: ImageVector, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    val context = LocalContext.current

    Button(
        onClick = {
            when (text) {
                "Bangko Sentral" -> {
                    Toast.makeText(
                        context,
                        "Opening BSP official coin information...",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                "Authenticate" -> {
                    Toast.makeText(
                        context,
                        "Learn how to verify authentic coins...",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                else -> {
                    Toast.makeText(context, "$text feature coming soon!", Toast.LENGTH_SHORT).show()
                }
            }
        },
        colors = ButtonDefaults.buttonColors(containerColor = cs.surface),
        shape = RoundedCornerShape(20.dp),
        modifier = modifier.height(80.dp),
        border = BorderStroke(1.dp, cs.outline.copy(alpha = 0.35f))
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = null, tint = cs.primary, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = text,
                color = cs.onSurface,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
private fun HistorySection() {
    val cs = MaterialTheme.colorScheme
    val context = LocalContext.current

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Recent Finds",
                style = TitleStyle.copy(color = cs.onBackground, fontSize = 20.sp)
            )
            Text(
                text = "View All ->",
                color = cs.primary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable {
                    Toast.makeText(context, "Opening scan history...", Toast.LENGTH_SHORT).show()
                }
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            item { HistoryCard("20 Piso", Icons.Filled.MonetizationOn, cs.primary) }
            item { HistoryCard("10 Piso", Icons.Filled.Circle, cs.onSurfaceVariant) }
            item { HistoryCard("5 Piso", Icons.Filled.Adjust, cs.onSurfaceVariant) }
            item { HistoryCard("1 Piso", Icons.Filled.Toll, cs.onSurfaceVariant) }
        }
    }
}

@Composable
private fun HistoryCard(name: String, icon: ImageVector, iconColor: Color) {
    val cs = MaterialTheme.colorScheme
    val context = LocalContext.current

    Card(
        modifier = Modifier
            .width(130.dp)
            .height(150.dp)
            .clickable {
                Toast.makeText(context, "Opening $name details...", Toast.LENGTH_SHORT).show()
            },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = cs.surface),
        border = BorderStroke(1.dp, cs.outline.copy(alpha = 0.30f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(cs.surfaceVariant.copy(alpha = 0.55f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(32.dp))
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(name, fontWeight = FontWeight.Bold, color = cs.onSurface)
            Text("Just now", fontSize = 10.sp, color = cs.onSurfaceVariant)
        }
    }
}
