package com.example.coinidentifier.FrontEndUIUX.Screens.collection

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Data model for coins inside a collection (backend will populate this)
data class CollectionCoin(
    val id: Int,
    val name: String,
    val value: String,
    val year: String,
    val imageUrl: String? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CollectionDetailScreen(
    collection: Collection,
    onBack: () -> Unit,
    onAddCoin: () -> Unit,
    onNavigateToBottomNavScreen: (String) -> Unit = {} // NEW: Handle bottom nav clicks
) {
    val cs = MaterialTheme.colorScheme

    // Handle phone back button
    BackHandler(onBack = onBack)

    // Sample coins in collection (backend will populate this)
    val coinsInCollection = remember { mutableStateListOf<CollectionCoin>() }

    // Options menu state
    var showOptionsMenu by remember { mutableStateOf(false) }
    var showDeleteConfirmation by remember { mutableStateOf(false) }
    var sortBy by remember { mutableStateOf("Date Added") } // "Date Added", "Name", "Value"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(cs.background)
    ) {
        // TOP BAR
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .background(cs.surfaceVariant, CircleShape)
                    .size(40.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = cs.onSurface)
            }

            Text(
                collection.name,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = cs.onBackground
            )

            // Options Menu Button
            Box {
                IconButton(onClick = { showOptionsMenu = true }) {
                    Icon(
                        Icons.Filled.MoreVert,
                        contentDescription = "Options",
                        tint = cs.onSurfaceVariant
                    )
                }

                // Dropdown Menu
                DropdownMenu(
                    expanded = showOptionsMenu,
                    onDismissRequest = { showOptionsMenu = false },
                    modifier = Modifier.background(cs.surface)
                ) {
                    // Sort Options
                    Text(
                        "Sort by",
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = cs.onSurfaceVariant
                    )

                    DropdownMenuItem(
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (sortBy == "Date Added") {
                                    Icon(
                                        Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = cs.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                }
                                Text("Date Added")
                            }
                        },
                        onClick = {
                            sortBy = "Date Added"
                            showOptionsMenu = false
                            // TODO: Implement sorting logic
                        }
                    )

                    DropdownMenuItem(
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (sortBy == "Name") {
                                    Icon(
                                        Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = cs.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                }
                                Text("Name")
                            }
                        },
                        onClick = {
                            sortBy = "Name"
                            showOptionsMenu = false
                            // TODO: Implement sorting logic
                        }
                    )

                    DropdownMenuItem(
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (sortBy == "Value") {
                                    Icon(
                                        Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = cs.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                }
                                Text("Value")
                            }
                        },
                        onClick = {
                            sortBy = "Value"
                            showOptionsMenu = false
                            // TODO: Implement sorting logic
                        }
                    )

                    Divider(modifier = Modifier.padding(vertical = 4.dp))

                    // Delete All Coins
                    DropdownMenuItem(
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Filled.DeleteSweep,
                                    contentDescription = null,
                                    tint = cs.error,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Delete All Coins", color = cs.error)
                            }
                        },
                        onClick = {
                            showOptionsMenu = false
                            showDeleteConfirmation = true
                        },
                        enabled = coinsInCollection.isNotEmpty()
                    )
                }
            }
        }

        // COLLECTION INFO CARD
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = collection.iconColor)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Filled.Bookmark,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(48.dp)
                )

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        collection.name,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        "${coinsInCollection.size} coins • Sorted by $sortBy",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // CONTENT AREA
        Box(modifier = Modifier.weight(1f)) {
            if (coinsInCollection.isEmpty()) {
                // EMPTY STATE
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        Icons.Filled.CollectionsBookmark,
                        contentDescription = null,
                        tint = cs.onSurfaceVariant.copy(alpha = 0.4f),
                        modifier = Modifier.size(80.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "This collection is empty",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = cs.onBackground,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Start adding coins to build your collection!",
                        fontSize = 14.sp,
                        color = cs.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                // COINS GRID (backend will populate this)
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(coinsInCollection.size) { index ->
                        val coin = coinsInCollection[index]
                        CoinItemCard(coin = coin, onClick = { /* View coin details */ })
                    }
                }
            }

            // FLOATING ACTION BUTTON
            FloatingActionButton(
                onClick = onAddCoin,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp),
                containerColor = cs.primary,
                contentColor = cs.onPrimary
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.CameraAlt, contentDescription = "Scan")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Scan coin", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    // Delete Confirmation Dialog
    if (showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmation = false },
            containerColor = cs.surface,
            icon = {
                Icon(
                    Icons.Filled.Warning,
                    contentDescription = null,
                    tint = cs.error,
                    modifier = Modifier.size(48.dp)
                )
            },
            title = {
                Text(
                    "Delete All Coins?",
                    fontWeight = FontWeight.Bold,
                    color = cs.onSurface
                )
            },
            text = {
                Text(
                    "This will permanently remove all ${coinsInCollection.size} coins from \"${collection.name}\". This action cannot be undone.",
                    color = cs.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        coinsInCollection.clear()
                        showDeleteConfirmation = false
                        // TODO: Backend should handle actual deletion
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = cs.error)
                ) {
                    Text("Delete All", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmation = false }) {
                    Text("Cancel", color = cs.onSurfaceVariant)
                }
            }
        )
    }
}

@Composable
private fun CoinItemCard(
    coin: CollectionCoin,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.75f),
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cs.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Coin image placeholder
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(cs.primary.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.MonetizationOn,
                    contentDescription = null,
                    tint = cs.primary,
                    modifier = Modifier.size(48.dp)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    coin.name,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = cs.onSurface,
                    textAlign = TextAlign.Center
                )
                Text(
                    coin.value,
                    fontSize = 12.sp,
                    color = cs.primary,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    coin.year,
                    fontSize = 11.sp,
                    color = cs.onSurfaceVariant
                )
            }
        }
    }
}