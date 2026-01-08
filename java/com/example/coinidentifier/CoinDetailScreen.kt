package com.example.coinidentifier

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.coinidentifier.data.CoinArticle

@Composable
fun CoinDetailScreen(coin: CoinArticle, onBack: () -> Unit) {
    val cs = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(cs.background)
            .verticalScroll(rememberScrollState())
    ) {
        // 1. TOP BAR
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .background(cs.surfaceVariant, CircleShape)
                    .size(40.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = cs.onSurface)
            }
        }

        // 2. HERO SECTION (Big Coin)
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(160.dp)
                    .clip(CircleShape)
                    .background(cs.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.MonetizationOn,
                    null,
                    tint = cs.onPrimary,
                    modifier = Modifier.size(100.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text(
                coin.name,
                style = TextStyle(
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = cs.onBackground
                )
            )
            Text(
                coin.figure,
                style = TextStyle(
                    fontSize = 18.sp,
                    color = cs.primary
                )
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // 3. SPECS GRID (Technical Data)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SpecCard("Year", coin.year, Icons.Filled.HistoryEdu, Modifier.weight(1f))
            SpecCard("Material", coin.composition, Icons.Filled.Circle, Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Mock data for realism - you can add these fields to CoinEntry if needed
            SpecCard("Diameter", "23 mm", Icons.Filled.Straighten, Modifier.weight(1f))
            SpecCard("Weight", "6.5 g", Icons.Filled.Balance, Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(32.dp))

        // 4. HISTORY / DESCRIPTION SECTION
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(cs.surface, RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                .padding(24.dp)
        ) {
            Column {
                Text(
                    "Historical Context",
                    color = cs.primary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = coin.description,
                    color = cs.onSurface,
                    lineHeight = 24.sp,
                    fontSize = 16.sp
                )

                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    "Did You Know?",
                    color = cs.primary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "This coin is part of the New Generation Currency (NGC) series, launched to enhance security features and feature key figures in Philippine history.",
                    color = cs.onSurfaceVariant,
                    lineHeight = 24.sp,
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(80.dp))
    }
}

@Composable
private fun SpecCard(label: String, value: String, icon: ImageVector, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme

    Card(
        modifier = modifier.height(100.dp),
        colors = CardDefaults.cardColors(containerColor = cs.surface),
        border = BorderStroke(1.dp, cs.outline.copy(alpha = 0.30f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, null, tint = cs.primary, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(value, color = cs.onSurface, fontWeight = FontWeight.Bold)
            Text(label, color = cs.onSurfaceVariant, fontSize = 12.sp)
        }
    }
}