package com.example.coinidentifier.FrontEndUIUX.Screens.history

import android.util.Log
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import coil.compose.rememberAsyncImagePainter
import java.io.File
import androidx.compose.foundation.combinedClickable
import androidx.compose.ui.platform.LocalContext
import com.example.coinidentifier.backend.auth.AuthState
import com.example.coinidentifier.utils.HistoryManager
import java.util.Collections.emptyList

// ============================================
// DATA CLASS - Moved here from CollectionScreen
// ============================================

/**
 * Data class representing a scanned coin in history
 */
data class SnapHistoryItem(
    val id: Int,                    // Unique identifier
    val coinName: String,           // e.g., "1 peso, Philippines, 2017-2019"
    val referencePrice: String,     // e.g., "$0.67-$1.06"
    val timestamp: String,          // e.g., "Today", "Yesterday"
    val imageUrl: String? = null,    // Local file path to captured image

    // NEW: Store complete coin data
    val denomination: String = "Unknown",
    val denominationSymbol: String = "?",
    val country: String = "Philippines",
    val yearsOfMinting: String = "Unknown",
    val period: String = "Unknown",
    val coinType: String = "Unknown",
    val composition: String = "Unknown",
    val weight: String = "Unknown",
    val diameter: String = "Unknown",
    val thickness: String = "Unknown",
    val edge: String = "Unknown",
    val shape: String = "Round",
    val obverseLettering: String = "Unknown",
    val reverseLettering: String = "Unknown",
    val krauseNumber: String = "Unknown",
    val confidence: Float = 0.95f,
    val obverseImageRes: Int? = null,
    val reverseImageRes: Int? = null,
    val sizeImageRes: Int? = null
)

// ============================================
// HISTORY SCREEN
// ============================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    snapHistory: MutableList<SnapHistoryItem>,
    onOpenScanner: () -> Unit,
    onHistoryItemClick: (SnapHistoryItem) -> Unit = {},
    onDeleteItems: (List<SnapHistoryItem>) -> Unit = {}
) {
    val cs = MaterialTheme.colorScheme
    val haptic = LocalHapticFeedback.current

    var searchQuery by remember { mutableStateOf("") }
    var showSearch by remember { mutableStateOf(false) }
    var selectedFilter by remember { mutableStateOf("All") }
    var selectionMode by remember { mutableStateOf(false) }
    var selectedItems by remember { mutableStateOf<Set<SnapHistoryItem>>(emptySet()) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current
    var historyItems by remember { mutableStateOf(HistoryManager.loadHistory(context)) }


    // ✅ ADD THIS: Register sync callback
    LaunchedEffect(Unit) {
        AuthState.onHistorySynced = {
            // Reload history when sync completes
            historyItems = HistoryManager.loadHistory(context)
            Log.d("HistoryScreen", "🔄 History reloaded after cloud sync")
        }

        AuthState.onClearHistoryList = {
            // Clear history when user signs out or skips login
            historyItems = emptyList()
            Log.d("HistoryScreen", "🗑️ History cleared")
        }
    }
    // Filter and search history
    val filteredHistory = remember(snapHistory, searchQuery, selectedFilter) {
        snapHistory.filter { item ->
            val matchesSearch = item.coinName.contains(searchQuery, ignoreCase = true)
            val matchesFilter = when (selectedFilter) {
                "Today" -> item.timestamp == "Today"
                "This Week" -> item.timestamp in listOf("Today", "Yesterday", "This Week")
                "This Month" -> true
                "All" -> true
                else -> true
            }
            matchesSearch && matchesFilter
        }
    }

    // Group by date
    val groupedHistory = remember(filteredHistory) {
        filteredHistory.groupBy { it.timestamp }
    }

    // Exit selection mode when filter changes
    LaunchedEffect(selectedFilter, searchQuery) {
        if (selectionMode) {
            selectionMode = false
            selectedItems = emptySet()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(cs.background)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // ENHANCED HEADER
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = cs.surface,
                shadowElevation = 4.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    cs.primary.copy(alpha = 0.12f),
                                    cs.secondary.copy(alpha = 0.08f),
                                    Color.Transparent
                                )
                            )
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    "Scan History",
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = cs.onSurface,
                                    letterSpacing = (-0.5).sp
                                )
                                Text(
                                    if (selectionMode) "${selectedItems.size} selected"
                                    else "Track your coin discoveries",
                                    fontSize = 14.sp,
                                    color = if (selectionMode) cs.primary else cs.onSurfaceVariant,
                                    fontWeight = if (selectionMode) FontWeight.Bold else FontWeight.Normal,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }

                            if (selectionMode) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    IconButton(
                                        onClick = {
                                            selectionMode = false
                                            selectedItems = emptySet()
                                        },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(cs.surfaceVariant)
                                    ) {
                                        Icon(
                                            Icons.Filled.Close,
                                            contentDescription = "Cancel",
                                            tint = cs.onSurfaceVariant
                                        )
                                    }

                                    IconButton(
                                        onClick = { showDeleteDialog = true },
                                        enabled = selectedItems.isNotEmpty(),
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                if (selectedItems.isNotEmpty()) cs.errorContainer
                                                else cs.surfaceVariant
                                            )
                                    ) {
                                        Icon(
                                            Icons.Filled.Delete,
                                            contentDescription = "Delete",
                                            tint = if (selectedItems.isNotEmpty()) cs.error
                                            else cs.onSurfaceVariant.copy(alpha = 0.5f)
                                        )
                                    }
                                }
                            } else {
                                IconButton(
                                    onClick = { showSearch = !showSearch },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (showSearch) cs.primaryContainer
                                            else cs.surfaceVariant.copy(alpha = 0.5f)
                                        )
                                ) {
                                    Icon(
                                        if (showSearch) Icons.Filled.Close else Icons.Outlined.Search,
                                        contentDescription = "Search",
                                        tint = if (showSearch) cs.onPrimaryContainer else cs.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Search Bar
                        AnimatedVisibility(
                            visible = showSearch && !selectionMode,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = {
                                    Text(
                                        "Search coins...",
                                        color = cs.onSurfaceVariant
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        Icons.Filled.Search,
                                        contentDescription = "Search",
                                        tint = cs.primary
                                    )
                                },
                                trailingIcon = {
                                    if (searchQuery.isNotEmpty()) {
                                        IconButton(onClick = { searchQuery = "" }) {
                                            Icon(
                                                Icons.Filled.Clear,
                                                contentDescription = "Clear",
                                                tint = cs.onSurfaceVariant
                                            )
                                        }
                                    }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = cs.primary,
                                    unfocusedBorderColor = cs.outline.copy(alpha = 0.3f),
                                    focusedContainerColor = cs.surface,
                                    unfocusedContainerColor = cs.surface
                                )
                            )
                        }
                    }
                }
            }

            // Filter Chips
            if (!selectionMode) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(top = 12.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedFilter == "All",
                        onClick = { selectedFilter = "All" },
                        label = { Text("All") },
                        leadingIcon = {
                            Icon(
                                Icons.Filled.FilterList,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    )
                    FilterChip(
                        selected = selectedFilter == "Today",
                        onClick = { selectedFilter = "Today" },
                        label = { Text("Today") }
                    )
                    FilterChip(
                        selected = selectedFilter == "This Week",
                        onClick = { selectedFilter = "This Week" },
                        label = { Text("This Week") }
                    )
                    FilterChip(
                        selected = selectedFilter == "This Month",
                        onClick = { selectedFilter = "This Month" },
                        label = { Text("This Month") }
                    )
                }
            }

            // HISTORY CONTENT
            if (snapHistory.isEmpty()) {
                EmptyHistoryState(onIdentify = onOpenScanner)
            } else if (filteredHistory.isEmpty()) {
                NoResultsState()
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 12.dp,
                        bottom = if (selectionMode) 16.dp else 88.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    groupedHistory.forEach { (date, items) ->
                        item {
                            DateHeader(date = date)
                        }
                        itemsIndexed(
                            items = items,
                            key = { _, item -> item.id }
                        ) { _, item ->
                            EnhancedHistoryItemCard(
                                item = item,
                                isSelected = selectedItems.contains(item),
                                selectionMode = selectionMode,
                                onClick = {
                                    if (selectionMode) {
                                        selectedItems = if (selectedItems.contains(item)) {
                                            selectedItems - item
                                        } else {
                                            selectedItems + item
                                        }
                                    } else {
                                        onHistoryItemClick(item)
                                    }
                                },
                                onLongClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    selectionMode = true
                                    selectedItems = setOf(item)
                                }
                            )
                        }
                    }
                }
            }
        }

        // Extended FAB with "Scan Coin" text
        if (snapHistory.isNotEmpty() && !selectionMode) {
            ExtendedFloatingActionButton(
                onClick = onOpenScanner,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp),
                containerColor = cs.primary,
                contentColor = cs.onPrimary,
                elevation = FloatingActionButtonDefaults.elevation(
                    defaultElevation = 6.dp,
                    pressedElevation = 12.dp
                )
            ) {
                Icon(
                    Icons.Filled.CameraAlt,
                    contentDescription = "Scan Coin",
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Scan Coin",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    // Delete Confirmation Dialog
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = cs.surface,
            title = {
                Text(
                    "Delete ${selectedItems.size} item${if (selectedItems.size > 1) "s" else ""}?",
                    color = cs.error,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    "This will permanently delete the selected scan${if (selectedItems.size > 1) "s" else ""} from your history. This action cannot be undone.",
                    color = cs.onSurface
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteItems(selectedItems.toList())
                        selectionMode = false
                        selectedItems = emptySet()
                        showDeleteDialog = false
                    }
                ) {
                    Text(
                        "Delete",
                        color = cs.error,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel", color = cs.onSurfaceVariant)
                }
            }
        )
    }
}

// Rest of the composables remain the same...
@Composable
fun DateHeader(date: String) {
    val cs = MaterialTheme.colorScheme

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = date,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = cs.primary,
            modifier = Modifier.padding(end = 12.dp)
        )
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = cs.outline.copy(alpha = 0.3f)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun EnhancedHistoryItemCard(
    item: SnapHistoryItem,
    isSelected: Boolean = false,
    selectionMode: Boolean = false,
    onClick: () -> Unit,
    onLongClick: () -> Unit = {}
) {
    val cs = MaterialTheme.colorScheme
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "card_scale"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) cs.primaryContainer.copy(alpha = 0.5f)
            else cs.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isSelected) 6.dp else 3.dp,
            pressedElevation = 6.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Selection Checkbox
            if (selectionMode) {
                Checkbox(
                    checked = isSelected,
                    onCheckedChange = null,
                    colors = CheckboxDefaults.colors(
                        checkedColor = cs.primary,
                        uncheckedColor = cs.onSurfaceVariant
                    )
                )
                Spacer(modifier = Modifier.width(12.dp))
            }

            // Coin Icon/Image
            Box(
                modifier = Modifier
                    .size(70.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                cs.primary.copy(alpha = if (isSelected) 0.4f else 0.2f),
                                cs.secondary.copy(alpha = if (isSelected) 0.4f else 0.2f)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (item.imageUrl != null && File(item.imageUrl).exists()) {
                    // Show captured image
                    Image(
                        painter = rememberAsyncImagePainter(File(item.imageUrl)),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    // Fallback icon
                    Icon(
                        Icons.Filled.MonetizationOn,
                        contentDescription = null,
                        tint = cs.primary,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Coin Details
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.coinName,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = cs.onSurface,
                    maxLines = 2
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = cs.primaryContainer,
                        modifier = Modifier
                    ) {
                        Text(
                            text = item.referencePrice,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = cs.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = cs.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = item.timestamp,
                        fontSize = 12.sp,
                        color = cs.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Arrow indicator
            if (!selectionMode) {
                Icon(
                    Icons.Filled.ChevronRight,
                    contentDescription = "View details",
                    tint = cs.onSurfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

@Composable
fun NoResultsState() {
    val cs = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Outlined.SearchOff,
            contentDescription = null,
            modifier = Modifier.size(100.dp),
            tint = cs.onSurfaceVariant.copy(alpha = 0.3f)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            "No Results Found",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = cs.onSurface,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "Try adjusting your search or filters",
            fontSize = 14.sp,
            color = cs.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun EmptyHistoryState(onIdentify: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "icon_pulse"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(140.dp)
                .scale(scale)
                .clip(RoundedCornerShape(32.dp))
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            cs.primaryContainer,
                            cs.secondaryContainer
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Outlined.History,
                contentDescription = null,
                modifier = Modifier.size(70.dp),
                tint = cs.onPrimaryContainer
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            "No Scan History Yet",
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
            color = cs.onSurface,
            textAlign = TextAlign.Center,
            letterSpacing = (-0.5).sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            "Start identifying coins to build your\npersonal scan history",
            fontSize = 15.sp,
            color = cs.onSurfaceVariant,
            textAlign = TextAlign.Center,
            lineHeight = 22.sp,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onIdentify,
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = cs.primary,
                contentColor = cs.onPrimary
            ),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 4.dp,
                pressedElevation = 8.dp
            )
        ) {
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Filled.CameraAlt,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    "Scan Your First Coin",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun InfoCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    modifier: Modifier = Modifier,
    cs: ColorScheme
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = cs.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                icon,
                contentDescription = null,
                modifier = Modifier.size(32.dp),
                tint = cs.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = text,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = cs.onSurfaceVariant,
                textAlign = TextAlign.Center,
                lineHeight = 14.sp
            )
        }
    }
}