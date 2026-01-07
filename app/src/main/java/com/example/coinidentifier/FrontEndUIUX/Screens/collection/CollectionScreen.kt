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
import androidx.compose.material.icons.automirrored.filled.Label
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable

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
    val coinName: String,
    val referencePrice: String,
    val timestamp: String,
    val imageUrl: String? = null
)

// ============================================
// MAIN COLLECTION SCREEN
// ============================================

@Composable
fun CollectionScreen(
    collections: MutableList<Collection>,
    onAddCollection: (String, Color) -> Unit,
    onOpenScanner: () -> Unit,
    onOpenCollectionDetail: (Collection) -> Unit = {},
    onSnapHistoryItemClick: (SnapHistoryItem) -> Unit = {},
    initialTab: Int = 0,
    onDeleteCollection: (Collection) -> Unit = {},
    onRenameCollection: (Collection, String) -> Unit = { _, _ -> }
) {
    val cs = MaterialTheme.colorScheme

    var selectedTab by remember { mutableStateOf(initialTab) }
    val tabs = listOf("Collections", "Snap history")

    var showCreateDialog by remember { mutableStateOf(false) }
    var showSearchDialog by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showGridView by remember { mutableStateOf(true) }

    // Long-press menu states
    var selectedCollectionForAction by remember { mutableStateOf<Collection?>(null) }
    var showCollectionOptionsMenu by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }
    var showDeleteConfirmation by remember { mutableStateOf(false) }

    // MOCK SNAP HISTORY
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(cs.background)
    ) {
        // TOP BAR
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = cs.surface,
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "My Coins",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = cs.onBackground,
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        "Manage your collection",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Normal,
                        color = cs.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                Row {
                    IconButton(
                        onClick = { showSearchDialog = true },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(cs.surfaceVariant.copy(alpha = 0.5f))
                    ) {
                        Icon(
                            Icons.Outlined.Search,
                            contentDescription = "Search",
                            tint = cs.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = { showSettingsSheet = true },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(cs.surfaceVariant.copy(alpha = 0.5f))
                    ) {
                        Icon(
                            Icons.Outlined.Settings,
                            contentDescription = "Settings",
                            tint = cs.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // TAB ROW
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = cs.surface,
            contentColor = cs.primary,
            divider = {},
            indicator = { tabPositions ->
                if (selectedTab < tabPositions.size) {
                    Box(
                        modifier = Modifier
                            .tabIndicatorOffset(tabPositions[selectedTab])
                            .fillMaxWidth()
                            .height(3.dp)
                            .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                            .background(cs.primary)
                    )
                }
            },
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    modifier = Modifier.padding(vertical = 8.dp),
                    text = {
                        Text(
                            title,
                            color = if (selectedTab == index) cs.primary else cs.onSurfaceVariant,
                            fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium,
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
                    onAddCollection = { showCreateDialog = true },
                    onCollectionClick = onOpenCollectionDetail,
                    onCollectionLongPress = { collection ->
                        selectedCollectionForAction = collection
                        showCollectionOptionsMenu = true
                    },
                    showGridView = showGridView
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
            onCreate = { collectionName, selectedColor ->
                onAddCollection(collectionName, selectedColor)
                showCreateDialog = false
            }
        )
    }

    // SEARCH DIALOG
    if (showSearchDialog) {
        SearchDialog(
            collections = collections,
            onDismiss = { showSearchDialog = false },
            onCollectionClick = { collection ->
                onOpenCollectionDetail(collection)
                showSearchDialog = false
            }
        )
    }

    // SETTINGS BOTTOM SHEET
    if (showSettingsSheet) {
        SettingsBottomSheet(
            onDismiss = { showSettingsSheet = false },
            showGridView = showGridView,
            onGridViewChange = { showGridView = it }
        )
    }

    // COLLECTION OPTIONS BOTTOM SHEET
    if (showCollectionOptionsMenu && selectedCollectionForAction != null) {
        CollectionOptionsBottomSheet(
            collection = selectedCollectionForAction!!,
            onDismiss = {
                showCollectionOptionsMenu = false
                selectedCollectionForAction = null
            },
            onRename = {
                showCollectionOptionsMenu = false
                showRenameDialog = true
            },
            onDelete = {
                showCollectionOptionsMenu = false
                showDeleteConfirmation = true
            }
        )
    }

    // RENAME DIALOG
    if (showRenameDialog && selectedCollectionForAction != null) {
        RenameCollectionDialog(
            currentName = selectedCollectionForAction!!.name,
            onDismiss = {
                showRenameDialog = false
                selectedCollectionForAction = null
            },
            onRename = { newName ->
                onRenameCollection(selectedCollectionForAction!!, newName)
                showRenameDialog = false
                selectedCollectionForAction = null
            }
        )
    }

    // DELETE CONFIRMATION DIALOG
    if (showDeleteConfirmation && selectedCollectionForAction != null) {
        DeleteCollectionDialog(
            collection = selectedCollectionForAction!!,
            onDismiss = {
                showDeleteConfirmation = false
                selectedCollectionForAction = null
            },
            onConfirm = {
                onDeleteCollection(selectedCollectionForAction!!)
                showDeleteConfirmation = false
                selectedCollectionForAction = null
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CollectionsTabContent(
    collections: List<Collection>,
    onAddCollection: () -> Unit,
    onCollectionClick: (Collection) -> Unit,
    onCollectionLongPress: (Collection) -> Unit,
    showGridView: Boolean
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

            // COLLECTIONS GRID OR LIST
            if (showGridView) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.height(400.dp)
                ) {
                    items(collections) { collection ->
                        CollectionCard(
                            collection = collection,
                            onClick = { onCollectionClick(collection) },
                            onLongClick = { onCollectionLongPress(collection) }
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.height(400.dp)
                ) {
                    items(collections) { collection ->
                        CollectionListItem(
                            collection = collection,
                            onClick = { onCollectionClick(collection) },
                            onLongClick = { onCollectionLongPress(collection) }
                        )
                    }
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
private fun SnapHistoryTabContent(
    snapHistory: List<SnapHistoryItem>,
    onIdentify: () -> Unit,
    onHistoryItemClick: (SnapHistoryItem) -> Unit
) {
    val cs = MaterialTheme.colorScheme

    Box(modifier = Modifier.fillMaxSize()) {
        if (snapHistory.isEmpty()) {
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
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val groupedHistory = snapHistory.groupBy { it.timestamp }

                groupedHistory.forEach { (timestamp, items) ->
                    item {
                        Text(
                            timestamp,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = cs.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }

                    items(items) { historyItem ->
                        SnapHistoryCard(
                            item = historyItem,
                            onClick = { onHistoryItemClick(historyItem) }
                        )
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(80.dp))
                }
            }
        }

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
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF5F5F5)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.MonetizationOn,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    item.coinName,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = cs.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.AutoMirrored.Filled.TrendingUp,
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

            Icon(
                Icons.Filled.ChevronRight,
                contentDescription = "View details",
                tint = cs.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CollectionCard(
    collection: Collection,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val gradientOverlay = Brush.verticalGradient(
        colors = listOf(
            Color.Transparent,
            Color.Black.copy(alpha = 0.3f)
        )
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .shadow(elevation = 6.dp, shape = RoundedCornerShape(20.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = collection.iconColor)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(gradientOverlay)
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.15f))
                        .align(Alignment.Start),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.Bookmark,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        collection.name,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            Icons.Filled.Toll,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            "${collection.coinCount} coins",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CollectionListItem(
    collection: Collection,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cs.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(collection.iconColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.Folder,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    collection.name,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = cs.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Toll,
                        contentDescription = null,
                        tint = cs.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        "${collection.coinCount} coins",
                        fontSize = 14.sp,
                        color = cs.onSurfaceVariant
                    )
                }
            }

            Icon(
                Icons.Filled.ChevronRight,
                contentDescription = "View details",
                tint = cs.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun CreateCollectionDialog(
    onDismiss: () -> Unit,
    onCreate: (String, Color) -> Unit
) {
    var collectionName by remember { mutableStateOf("") }
    var selectedColor by remember { mutableStateOf(Color(0xFFFFCA28)) }

    val colorOptions = listOf(
        Color(0xFFFFCA28), Color(0xFF4CAF50), Color(0xFF2196F3), Color(0xFFE91E63),
        Color(0xFF9C27B0), Color(0xFFFF5722), Color(0xFF00BCD4), Color(0xFFFF9800)
    )

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    Icons.Filled.CreateNewFolder,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "Create new collection",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Name your collection and pick a color",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(20.dp))
                OutlinedTextField(
                    value = collectionName,
                    onValueChange = { collectionName = it },
                    placeholder = { Text("Enter collection name") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    ),
                    leadingIcon = {
                        Icon(
                            Icons.AutoMirrored.Filled.Label,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                )
                Spacer(modifier = Modifier.height(20.dp))
                Column {
                    Text(
                        "Choose a color",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.height(120.dp)
                    ) {
                        items(colorOptions) { color ->
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .clickable { selectedColor = color }
                                    .then(
                                        if (selectedColor == color) {
                                            Modifier.shadow(elevation = 6.dp, shape = CircleShape)
                                        } else Modifier
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (selectedColor == color) {
                                    Icon(
                                        Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (collectionName.isNotBlank()) {
                                onCreate(collectionName, selectedColor)
                            }
                        },
                        enabled = collectionName.isNotBlank(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text("Create", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchDialog(
    collections: List<Collection>,
    onDismiss: () -> Unit,
    onCollectionClick: (Collection) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val cs = MaterialTheme.colorScheme
    val filteredCollections = collections.filter {
        it.name.contains(searchQuery, ignoreCase = true)
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = cs.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Search Collections",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = cs.onSurface
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = cs.onSurfaceVariant)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search by name...") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    leadingIcon = {
                        Icon(Icons.Filled.Search, contentDescription = null, tint = cs.onSurfaceVariant)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Filled.Clear, contentDescription = "Clear", tint = cs.onSurfaceVariant)
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = cs.primary,
                        unfocusedBorderColor = cs.outline
                    )
                )
                Spacer(modifier = Modifier.height(16.dp))
                if (filteredCollections.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Filled.SearchOff,
                            contentDescription = null,
                            tint = cs.onSurfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "No collections found",
                            fontSize = 16.sp,
                            color = cs.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 300.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        filteredCollections.forEach { collection ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clickable { onCollectionClick(collection) },
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = cs.surfaceVariant.copy(alpha = 0.5f)
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(collection.iconColor),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Filled.Folder,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            collection.name,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = cs.onSurface
                                        )
                                        Text(
                                            "${collection.coinCount} coins",
                                            fontSize = 14.sp,
                                            color = cs.onSurfaceVariant
                                        )
                                    }
                                    Icon(
                                        Icons.Filled.ChevronRight,
                                        contentDescription = null,
                                        tint = cs.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsBottomSheet(
    onDismiss: () -> Unit,
    showGridView: Boolean,
    onGridViewChange: (Boolean) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    var sortBy by remember { mutableStateOf("Name") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = cs.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            Text(
                "Collection Settings",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = cs.onSurface
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                "Sort by",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = cs.onSurface
            )
            Spacer(modifier = Modifier.height(12.dp))
            val sortOptions = listOf("Name", "Date Added", "Coin Count")
            sortOptions.forEach { option ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { sortBy = option }
                        .background(if (sortBy == option) cs.primaryContainer else Color.Transparent)
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = sortBy == option,
                        onClick = { sortBy = option },
                        colors = RadioButtonDefaults.colors(
                            selectedColor = cs.primary,
                            unselectedColor = cs.onSurfaceVariant
                        )
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        option,
                        fontSize = 16.sp,
                        color = if (sortBy == option) cs.onPrimaryContainer else cs.onSurface
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                "View",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = cs.onSurface
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(cs.surfaceVariant.copy(alpha = 0.5f))
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        if (showGridView) Icons.Filled.GridView else Icons.AutoMirrored.Filled.ViewList,
                        contentDescription = null,
                        tint = cs.onSurface
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        if (showGridView) "Grid View" else "List View",
                        fontSize = 16.sp,
                        color = cs.onSurface
                    )
                }
                Switch(
                    checked = showGridView,
                    onCheckedChange = onGridViewChange,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = cs.primary,
                        checkedTrackColor = cs.primaryContainer
                    )
                )
            }
            Spacer(modifier = Modifier.height(32.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Cancel")
                }
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = cs.primary)
                ) {
                    Text("Apply", fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CollectionOptionsBottomSheet(
    collection: Collection,
    onDismiss: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit
) {
    val cs = MaterialTheme.colorScheme

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = cs.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(collection.iconColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.Folder,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        collection.name,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = cs.onSurface
                    )
                    Text(
                        "${collection.coinCount} coins",
                        fontSize = 14.sp,
                        color = cs.onSurfaceVariant
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onRename)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Filled.Edit,
                    contentDescription = null,
                    tint = cs.primary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        "Rename Collection",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = cs.onSurface
                    )
                    Text(
                        "Change the collection name",
                        fontSize = 12.sp,
                        color = cs.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onDelete)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Filled.Delete,
                    contentDescription = null,
                    tint = cs.error,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        "Delete Collection",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = cs.error
                    )
                    Text(
                        "Remove this collection permanently",
                        fontSize = 12.sp,
                        color = cs.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun RenameCollectionDialog(
    currentName: String,
    onDismiss: () -> Unit,
    onRename: (String) -> Unit
) {
    var newName by remember { mutableStateOf(currentName) }
    val cs = MaterialTheme.colorScheme

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = cs.surface,
        icon = {
            Icon(
                Icons.Filled.Edit,
                contentDescription = null,
                tint = cs.primary,
                modifier = Modifier.size(48.dp)
            )
        },
        title = {
            Text(
                "Rename Collection",
                fontWeight = FontWeight.Bold,
                color = cs.onSurface
            )
        },
        text = {
            Column {
                Text(
                    "Enter a new name for this collection",
                    color = cs.onSurfaceVariant,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    placeholder = { Text("Collection name") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = cs.primary,
                        unfocusedBorderColor = cs.outline
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (newName.isNotBlank() && newName != currentName) {
                        onRename(newName.trim())
                    }
                },
                enabled = newName.isNotBlank() && newName.trim() != currentName,
                colors = ButtonDefaults.buttonColors(containerColor = cs.primary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Rename", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = cs.onSurfaceVariant)
            }
        }
    )
}

@Composable
private fun DeleteCollectionDialog(
    collection: Collection,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val cs = MaterialTheme.colorScheme

    AlertDialog(
        onDismissRequest = onDismiss,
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
                "Delete \"${collection.name}\"?",
                fontWeight = FontWeight.Bold,
                color = cs.onSurface
            )
        },
        text = {
            Text(
                if (collection.coinCount > 0) {
                    "This collection contains ${collection.coinCount} coins. Deleting it will permanently remove the collection and all its coins. This action cannot be undone."
                } else {
                    "Are you sure you want to delete this collection? This action cannot be undone."
                },
                color = cs.onSurfaceVariant
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = cs.error),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Delete", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = cs.onSurfaceVariant)
            }
        }
    )
}