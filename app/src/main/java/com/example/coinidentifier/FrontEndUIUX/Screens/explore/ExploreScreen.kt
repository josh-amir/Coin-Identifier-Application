package com.example.coinidentifier.FrontEndUIUX.Screens.explore

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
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
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.coinidentifier.FrontEndUIUX.Screens.home.SubtitleStyle
import com.example.coinidentifier.FrontEndUIUX.Screens.home.TitleStyle

// CoinEntry Data Class
data class CoinEntry(
    val name: String,
    val series: String,
    val year: String,
    val composition: String,
    val description: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreScreen(onCoinClick: (CoinEntry) -> Unit) {
    val cs = MaterialTheme.colorScheme

    val coinList = listOf(
        CoinEntry("20 Piso", "New Generation", "2019", "Bi-metallic", "Features Manuel L. Quezon. It is the most used coin in the Philippines today."),
        CoinEntry("10 Piso", "New Generation", "2018", "Nickel-Plated", "Features Apolinario Mabini. Known for its distinct reeded edge."),
        CoinEntry("5 Piso", "New Generation", "2017", "Nickel-Plated", "Features Andres Bonifacio, the father of the Philippine Revolution."),
        CoinEntry("1 Piso", "Jose Rizal", "2020", "Nickel-Plated", "Features the national hero, Dr. Jose Rizal. Replaced the old BSP series."),
        CoinEntry("25 Sentimo", "NGC Series", "2019", "Nickel-Plated", "Features the Katipunan flag. Often overlooked but vital for change."),
        CoinEntry("5 Sentimo", "Rare Find", "2015", "Copper-Plated", "Features the Kapa-kapa plant. Very distinct copper color.")
    )

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }

    val filteredList = coinList.filter {
        it.name.contains(searchQuery, ignoreCase = true) ||
                it.description.contains(searchQuery, ignoreCase = true)
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier
            .fillMaxSize()
            .background(cs.background)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(bottom = 80.dp, top = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(span = { GridItemSpan(2) }) {
            Column {
                Text("Coin Encyclopedia", style = TitleStyle.copy(color = cs.onBackground))
                Text(
                    "Discover the history behind the currency.",
                    style = SubtitleStyle,
                    color = cs.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(16.dp))

                TextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search history, composition...", color = cs.onSurfaceVariant) },
                    leadingIcon = { Icon(Icons.Filled.Search, null, tint = cs.primary) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, cs.outline.copy(alpha = 0.35f), RoundedCornerShape(16.dp)),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = cs.surface,
                        unfocusedContainerColor = cs.surface,
                        focusedTextColor = cs.onSurface,
                        unfocusedTextColor = cs.onSurface,
                        cursorColor = cs.primary
                    )
                )
            }
        }

        item(span = { GridItemSpan(2) }) { DidYouKnowCard() }

        item(span = { GridItemSpan(2) }) {
            val categories = listOf("All", "New Generation", "BSP Series", "History")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories.size) { index ->
                    val cat = categories[index]
                    CategoryChip(
                        text = cat,
                        isSelected = selectedCategory == cat,
                        onClick = { selectedCategory = cat }
                    )
                }
            }
        }

        items(filteredList) { coin ->
            EducationalCoinCard(coin = coin, onClick = { onCoinClick(coin) })
        }
    }
}

@Composable
private fun DidYouKnowCard() {
    val cs = MaterialTheme.colorScheme

    // Pick a readable content color depending on theme brightness
    val isDark = cs.background.luminance() < 0.5f
    val contentColor = if (isDark) cs.onPrimaryContainer else cs.onPrimary

    val gradient = Brush.horizontalGradient(listOf(cs.primary, cs.primaryContainer))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .background(gradient)
                .padding(20.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Lightbulb, null, tint = contentColor)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Did You Know?",
                        color = contentColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "The 20-Piso coin is bi-metallic to make it harder to counterfeit and easy to distinguish from the 5-Piso coin.",
                    color = contentColor,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
            }
        }
    }
}

@Composable
private fun EducationalCoinCard(coin: CoinEntry, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = cs.surface),
        border = BorderStroke(1.dp, cs.outline.copy(alpha = 0.30f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(cs.surfaceVariant.copy(alpha = 0.65f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.MonetizationOn, null, tint = cs.primary)
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(cs.surfaceVariant)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(coin.composition, color = cs.onSurfaceVariant, fontSize = 10.sp)
                }
            }

            Column {
                Text(coin.name, color = cs.onSurface, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(coin.year, color = cs.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold)

                Spacer(modifier = Modifier.height(8.dp))

                Row(verticalAlignment = Alignment.Top) {
                    Icon(
                        Icons.Filled.AutoStories,
                        null,
                        tint = cs.onSurfaceVariant,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = coin.description,
                        color = cs.onSurfaceVariant,
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryChip(text: String, isSelected: Boolean, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme

    val bg = if (isSelected) cs.primary else cs.surface
    val fg = if (isSelected) cs.onPrimary else cs.onSurface
    val border = if (isSelected) cs.primary else cs.outline.copy(alpha = 0.35f)

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(50))
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = fg,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            fontSize = 14.sp
        )
    }
}
