package com.example.coinidentifier.FrontEndUIUX.Screens.collection

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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

// Sample data model for collections
data class Collection(
    val id: Int,
    val name: String,
    val coinCount: Int,
    val iconColor: Color
)

@Composable
fun CollectionScreen(
    onOpenScanner: () -> Unit,
    onOpenCollectionDetail: (Collection) -> Unit  // ADD THIS LINE
) {
    val cs = MaterialTheme.colorScheme

    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Collections", "Snap history")

    var showCreateDialog by remember { mutableStateOf(false) }

    // Sample collections data (backend will populate this later)
    val collections = remember {
        mutableStateListOf(
            Collection(1, "Saved", 0, Color(0xFFFFCA28))
        )
    }

    // Mock data for total vault value (backend will calculate)
    val totalVaultValue = 371.55
    val totalCoins = 6

    var showHelpDialog by remember { mutableStateOf(false) }  // ADD THIS LINE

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

            IconButton(onClick = { showHelpDialog = true }) {  // CHANGE THIS LINE
                Icon(
                    Icons.Filled.Help,  // CHANGE FROM Settings TO Help
                    contentDescription = "Help",  // CHANGE DESCRIPTION
                    tint = cs.onSurfaceVariant
                )
            }
        }

        // TAB ROW with highlighted active tab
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
                    onCollectionClick = onOpenCollectionDetail  // ADD THIS LINE
                )
                1 -> SnapHistoryTabContent(onIdentify = onOpenScanner)
            }
        }
    }

    // CREATE COLLECTION DIALOG
    if (showCreateDialog) {
        CreateCollectionDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { collectionName ->
                // Backend will handle creating the collection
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

    // HELP DIALOG - ADD THIS HERE
    if (showHelpDialog) {
        CollectionsHelpDialog(onDismiss = { showHelpDialog = false })
    }
}  // ← This is the END of CollectionScreen function

@Composable
private fun CollectionsTabContent(
    collections: List<Collection>,
    totalValue: Double,
    totalCoins: Int,
    onAddCollection: () -> Unit,
    onCollectionClick: (Collection) -> Unit // Add this parameter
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

            // TOTAL VAULT VALUE CARD (preserved from original)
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
                        onClick = { onCollectionClick(collection) } // Now clickable!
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

@Composable
private fun SnapHistoryTabContent(onIdentify: () -> Unit) {
    val cs = MaterialTheme.colorScheme

    Box(modifier = Modifier.fillMaxSize()) {
        // EMPTY STATE
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                Icons.Filled.PhotoCamera,
                contentDescription = null,
                tint = cs.onSurfaceVariant.copy(alpha = 0.4f),
                modifier = Modifier.size(80.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "You have no snaps",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = cs.onBackground
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Tap the button to start identifying.",
                fontSize = 14.sp,
                color = cs.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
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

@Composable
private fun PortfolioCard(displayTotal: String, count: Int) {
    // Premium gold gradient (preserved from original)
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
                // Bookmark icon at top left
                Icon(
                    Icons.Filled.Bookmark,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.9f),
                    modifier = Modifier
                        .size(40.dp)
                        .align(Alignment.Start)
                )

                Spacer(modifier = Modifier.weight(1f))

                // Coin count in center
                Text(
                    "${collection.coinCount} coins",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Collection name BELOW the card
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