package com.example.coinidentifier.FrontEndUIUX.Screens.collection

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.coinidentifier.FrontEndUIUX.Screens.home.SubtitleStyle
import com.example.coinidentifier.FrontEndUIUX.Screens.home.TitleStyle

// Data model with a raw Double value for sorting
data class CollectedCoin(
    val name: String,
    val year: String,
    val displayValue: String,
    val numericValue: Double,
    val condition: String,
    val dateCollected: String
)

@Composable
fun CollectionScreen(onOpenScanner: () -> Unit) {
    val cs = MaterialTheme.colorScheme

    val rawList = listOf(
        CollectedCoin("20 Piso", "2019", "₱20.00", 20.0, "Mint", "Oct 12"),
        CollectedCoin("1 Piso", "1995", "₱85.00", 85.0, "Rare", "Sep 05"),
        CollectedCoin("10 Piso", "2001", "₱15.00", 15.0, "Good", "Aug 20"),
        CollectedCoin("Commemorative", "2015", "₱250.00", 250.0, "Uncirculated", "July 11"),
        CollectedCoin("5 Sentimo", "1980", "₱1.50", 1.5, "Worn", "June 30"),
        CollectedCoin("1 Sentimo", "2021", "₱0.05", 0.05, "Good", "June 01")
    )

    var sortByValue by remember { mutableStateOf(false) }

    val displayedList = if (sortByValue) rawList.sortedByDescending { it.numericValue } else rawList
    val totalValue = rawList.sumOf { it.numericValue }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(cs.background)
            .padding(16.dp)
    ) {
        // --- HEADER ROW ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("My Vault", style = TitleStyle.copy(color = cs.onBackground))
                Text("Track your wealth", style = SubtitleStyle, color = cs.onSurfaceVariant)
            }

            IconButton(
                onClick = onOpenScanner,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(cs.primary)
                    .size(48.dp)
            ) {
                Icon(Icons.Filled.Add, null, tint = cs.onPrimary)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- PORTFOLIO CARD ---
        PortfolioCard(
            displayTotal = "₱${"%.2f".format(totalValue)}",
            count = rawList.size
        )

        Spacer(modifier = Modifier.height(24.dp))

        // --- FILTER & SORT BAR ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Your Coins", color = cs.onBackground, fontWeight = FontWeight.Bold, fontSize = 18.sp)

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { sortByValue = !sortByValue }
                    .background(cs.surface)
                    .border(1.dp, cs.outline.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Sort, null, tint = cs.primary, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (sortByValue) "Highest Value" else "Most Recent",
                    color = cs.primary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- COIN GRID ---
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(displayedList) { coin ->
                CollectionItemCard(coin)
            }
        }

        Spacer(modifier = Modifier.height(80.dp))
    }
}

@Composable
private fun PortfolioCard(displayTotal: String, count: Int) {
    // Keep the premium gold gradient (brand accent)
    val goldGradient = Brush.horizontalGradient(
        colors = listOf(Color(0xFFD4AF37), Color(0xFFFFD700), Color(0xFFD4AF37))
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .background(goldGradient)
                .padding(24.dp)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "Total Vault Value",
                        color = Color(0xFF503000),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        displayTotal,
                        color = Color(0xFF23231A),
                        fontSize = 36.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF23231A).copy(alpha = 0.10f))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text("$count Coins", color = Color(0xFF23231A), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun CollectionItemCard(coin: CollectedCoin) {
    val cs = MaterialTheme.colorScheme

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(170.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = cs.surface),
        border = BorderStroke(1.dp, cs.outline.copy(alpha = 0.30f))
    ) {
        Column(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Icon & Date
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(cs.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.MonetizationOn, null, tint = cs.primary, modifier = Modifier.size(20.dp))
                }

                Text(coin.dateCollected, color = cs.onSurfaceVariant, fontSize = 11.sp)
            }

            // Name & Info
            Column {
                Text(
                    coin.name,
                    color = cs.onSurface,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    maxLines = 1
                )
                Text("Series ${coin.year}", color = cs.onSurfaceVariant, fontSize = 12.sp)
            }

            // Value & Condition Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val badgeColor = when (coin.condition) {
                    "Mint" -> Color(0xFF00C853)
                    "Rare" -> Color(0xFFAA00FF)
                    "Worn" -> Color(0xFFFF6D00)
                    else -> cs.primary
                }

                Text(
                    text = coin.condition,
                    color = badgeColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = coin.displayValue,
                    color = cs.onSurface,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }
    }
}
