package com.example.coinidentifier.FrontEndUIUX.Screens.collection

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

// ============================================
// DATA MODELS
// ============================================

// Collection data model
data class Collection(
    val id: Int,
    val name: String,
    val coinCount: Int,
    val iconColor: Color
)

// Snap History Item (coins that were scanned)
data class SnapHistoryItem(
    val id: Int,
    val coinName: String,          // "1 peso, Philippines, 2017-2019"
    val referencePrice: String,    // "≈$0.86"
    val timestamp: String,          // "Today", "Yesterday", "2 days ago"
    val imageUrl: String? = null   // Backend will provide actual image
)

// ============================================
// MAIN COLLECTION SCREEN
// ============================================

@Composable
fun CollectionScreen(
    onOpenScanner: () -> Unit,
    onOpenCollectionDetail: (Collection) -> Unit = {},
    onSnapHistoryItemClick: (SnapHistoryItem) -> Unit = {},
    initialTab: Int = 0  // ADD THIS: 0 = Collections, 1 = Snap History
) {
    val cs = MaterialTheme.colorScheme

    var selectedTab by remember { mutableStateOf(initialTab) }  // CHANGE THIS
    val tabs = listOf("Collections", "Snap history")

    var showCreateDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }

    // Sample collections data (backend will populate this later)
    val collections = remember {
        mutableStateListOf(
            Collection(1, "Saved", 0, Color(0xFFFFCA28))
        )
    }

    // MOCK SNAP HISTORY (coins that were "scanned")
    val snapHistory = remember {
        mutableStateListOf(
            SnapHistoryItem(
                id = 1,
                coinName = "1 peso, Philippines, 2017-2019",
                referencePrice = "≈$0.86",
                timestamp = "Today"
            ),
            SnapHistoryItem(
                id = 2,
                coinName = "1 peso, Philippines, 2017-2019",
                referencePrice = "≈$0.86",
                timestamp = "Today"
            ),
            SnapHistoryItem(
                id = 3,
                coinName = "10 peso, Philippines, 2018-2023",
                referencePrice = "≈$3.20",
                timestamp = "Yesterday"
            ),
            SnapHistoryItem(
                id = 4,
                coinName = "5 peso, Philippines, 2018-2023",
                referencePrice = "≈$1.65",
                timestamp = "2 days ago"
            )
        )
    }

    // Mock data for total vault value (backend will calculate)
    val totalVaultValue = 371.55
    val totalCoins = 6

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
            Text(
                "My coins",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = cs.onBackground
            )

            IconButton(onClick = { showHelpDialog = true }) {
                Icon(
                    Icons.Filled.Help,
                    contentDescription = "Help",
                    tint = cs.onSurfaceVariant
                )
            }
        }

        // TAB ROW
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.Transparent,
            indicator = { tabPositions ->
                if (selectedTab < tabPositions.size) {
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = cs.primary,
                        height = 3.dp
                    )
                }
            }
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = {
                        Text(
                            title,
                            color = if (selectedTab == index) cs.onBackground else cs.onSurfaceVariant,
                            fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 16.sp
                        )
                    }
                )
            }
        }

        // CONTENT BASED ON SELECTED TAB
        Box(modifier = Modifier.weight(1f)) {
            when (selectedTab) {
                0 -> CollectionsTabContent(
                    collections = collections,
                    totalValue = totalVaultValue,
                    totalCoins = totalCoins,
                    onAddCollection = { showCreateDialog = true },
                    onCollectionClick = onOpenCollectionDetail
                )
                1 -> SnapHistoryTabContent(
                    snapHistory = snapHistory,
                    onIdentify = onOpenScanner,
                    onHistoryItemClick = onSnapHistoryItemClick
                )
            }
        }
    }

    // CREATE COLLECTION DIALOG
    if (showCreateDialog) {
        CreateCollectionDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { collectionName ->
                collections.add(
                    Collection(
                        id = collections.size + 1,
                        name = collectionName,
                        coinCount = 0,
                        iconColor = Color(0xFFFFCA28)
                    )
                )
                showCreateDialog = false
            }
        )
    }

    // HELP DIALOG
    if (showHelpDialog) {
        CollectionsHelpDialog(onDismiss = { showHelpDialog = false })
    }
}

// ============================================
// COLLECTIONS TAB
// ============================================

@Composable
private fun CollectionsTabContent(
    collections: List<Collection>,
    totalValue: Double,
    totalCoins: Int,
    onAddCollection: () -> Unit,
    onCollectionClick: (Collection) -> Unit
) {
    val cs = MaterialTheme.colorScheme

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // TOTAL VAULT VALUE CARD
            PortfolioCard(
                displayTotal = "₱${"%.2f".format(totalValue)}",
                count = totalCoins
            )

            Spacer(modifier = Modifier.height(24.dp))

            // COLLECTIONS GRID
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.height(400.dp)
            ) {
                items(collections) { collection ->
                    CollectionCard(
                        collection = collection,
                        onClick = { onCollectionClick(collection) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(100.dp))
        }

        // FLOATING ACTION BUTTON
        FloatingActionButton(
            onClick = onAddCollection,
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
                Icon(Icons.Filled.Add, contentDescription = "Add")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add collection", fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ============================================
// SNAP HISTORY TAB (UPDATED WITH MOCK ITEMS!)
// ============================================

@Composable
private fun SnapHistoryTabContent(
    snapHistory: List<SnapHistoryItem>,
    onIdentify: () -> Unit,
    onHistoryItemClick: (SnapHistoryItem) -> Unit
) {
    val cs = MaterialTheme.colorScheme

    Box(modifier = Modifier.fillMaxSize()) {
        if (snapHistory.isEmpty()) {
            // EMPTY STATE
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    Icons.Filled.History,
                    contentDescription = null,
                    tint = cs.onSurfaceVariant.copy(alpha = 0.4f),
                    modifier = Modifier.size(80.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "No scan history yet",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = cs.onBackground
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Identified coins will appear here",
                    fontSize = 14.sp,
                    color = cs.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            // SNAP HISTORY LIST (like your reference image!)
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Group by timestamp
                val groupedHistory = snapHistory.groupBy { it.timestamp }

                groupedHistory.forEach { (timestamp, items) ->
                    // Section header
                    item {
                        Text(
                            timestamp,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = cs.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }

                    // Items in this section
                    items(items) { historyItem ->
                        SnapHistoryCard(
                            item = historyItem,
                            onClick = { onHistoryItemClick(historyItem) }
                        )
                    }
                }

                // Bottom spacing
                item {
                    Spacer(modifier = Modifier.height(80.dp))
                }
            }
        }

        // FLOATING ACTION BUTTON
        FloatingActionButton(
            onClick = onIdentify,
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
                Icon(Icons.Filled.Add, contentDescription = "Identify")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Identify", fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ============================================
// SNAP HISTORY CARD (Like your reference image!)
// ============================================

@Composable
private fun SnapHistoryCard(
    item: SnapHistoryItem,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cs.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Coin image (left)
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF5F5F5)),
                contentAlignment = Alignment.Center
            ) {
                // TODO: Replace with actual coin image
                Icon(
                    Icons.Filled.MonetizationOn,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Coin info (center)
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    item.coinName,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = cs.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Price indicator with green bars (like your reference)
                    Icon(
                        Icons.Filled.TrendingUp,
                        contentDescription = null,
                        tint = Color(0xFF4CAF50),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        item.referencePrice,
                        fontSize = 14.sp,
                        color = cs.onSurfaceVariant
                    )
                }
            }

            // Arrow icon (right)
            Icon(
                Icons.Filled.ChevronRight,
                contentDescription = "View details",
                tint = cs.onSurfaceVariant
            )
        }
    }
}

// ============================================
// SHARED COMPONENTS
// ============================================

@Composable
private fun PortfolioCard(displayTotal: String, count: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        val goldGradient = Brush.verticalGradient(
            colors = listOf(
                Color(0xFFFFD54F),
                Color(0xFFFFCA28),
                Color(0xFFFFC107)
            )
        )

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
                        "Total Value",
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
private fun CollectionCard(
    collection: Collection,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clickable { onClick() },
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = collection.iconColor)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Icon(
                    Icons.Filled.Bookmark,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.9f),
                    modifier = Modifier
                        .size(40.dp)
                        .align(Alignment.Start)
                )

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    "${collection.coinCount} coins",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            collection.name,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun CreateCollectionDialog(
    onDismiss: () -> Unit,
    onCreate: (String) -> Unit
) {
    var collectionName by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "Create new collection",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    "Name your new collection",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = collectionName,
                    onValueChange = { collectionName = it },
                    placeholder = { Text("Enter name") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    TextButton(
                        onClick = {
                            if (collectionName.isNotBlank()) {
                                onCreate(collectionName)
                            }
                        },
                        enabled = collectionName.isNotBlank()
                    ) {
                        Text("OK", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun CollectionsHelpDialog(onDismiss: () -> Unit) {
    val cs = MaterialTheme.colorScheme

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = cs.surface,
        icon = {
            Icon(
                Icons.Filled.CollectionsBookmark,
                contentDescription = null,
                tint = cs.primary,
                modifier = Modifier.size(48.dp)
            )
        },
        title = {
            Text(
                "About Collections",
                fontWeight = FontWeight.Bold,
                color = cs.onSurface
            )
        },
        text = {
            Column {
                Text(
                    "Organize your identified coins into custom collections!",
                    fontSize = 15.sp,
                    color = cs.onSurface,
                    lineHeight = 22.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    "How to use:",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = cs.primary
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    "• Tap '+Add collection' to create a new collection\n" +
                            "• Click on any collection to view coins inside\n" +
                            "• Add coins to collections after scanning them\n" +
                            "• Track your total coin value in one place",
                    fontSize = 14.sp,
                    color = cs.onSurfaceVariant,
                    lineHeight = 20.sp
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Got it!", color = cs.primary, fontWeight = FontWeight.Bold)
            }
        }
    )
}