package com.example.coinidentifier

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.coinidentifier.data.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

data class SnapHistoryItem(
    val id: String,
    val coinName: String,
    val referencePrice: String,
    val timestamp: String,
    val imageUrl: String? = null,
    val localPath: String? = null,
    val country: String? = null,
    val year: String? = null,
    val denomination: String? = null,
    val confidence: Float? = null
)

@Composable
fun CollectionsTabContent(
    collections: List<CollectionCoin>,
    totalValue: Double,
    totalCoins: Int,
    onAddCollection: () -> Unit,
    onCollectionClick: (CollectionCoin) -> Unit
) {
    val cs = MaterialTheme.colorScheme

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            PortfolioCard(
                totalValue = totalValue,
                totalCoins = totalCoins
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "My Collections",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = cs.onBackground
                )

                TextButton(onClick = onAddCollection) {
                    Text("Add New")
                }
            }
        }

        if (collections.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(cs.surfaceVariant.copy(alpha = 0.3f)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Filled.FolderOpen,
                            contentDescription = null,
                            tint = cs.onSurfaceVariant,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            "No collections yet",
                            fontSize = 16.sp,
                            color = cs.onSurfaceVariant
                        )
                        Text(
                            "Create your first collection",
                            fontSize = 14.sp,
                            color = cs.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        } else {
            val chunkedCollections = collections.chunked(2)

            items(chunkedCollections) { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    rowItems.forEach { collection ->
                        Box(modifier = Modifier.weight(1f)) {
                            CollectionCard(
                                collection = collection,
                                onClick = { onCollectionClick(collection) }
                            )
                        }
                    }

                    if (rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(64.dp))
        }
    }
}

@Composable
fun PortfolioCard(totalValue: Double, totalCoins: Int, onViewPortfolio: () -> Unit = {}) {
    val gradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF6A11CB),
            Color(0xFF2575FC)
        )
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .background(gradient)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        "Total Vault Value",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    Text(
                        "$${String.format("%.2f", totalValue)}",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            "Total Coins",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Text(
                            "$totalCoins",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f))
                            .clickable(onClick = onViewPortfolio)
                            .padding(horizontal = 12.dp, vertical = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "View Portfolio",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CollectionCard(
    collection: CollectionCoin,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp),
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = collection.iconColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                Icons.Filled.Folder,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )

            Column {
                Text(
                    collection.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    "${collection.coinCount} coins",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
        }
    }
}

@Composable
fun CreateCollectionDialog(
    onDismiss: () -> Unit,
    onCreate: (String) -> Unit
) {
    var collectionName by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create New Collection") },
        text = {
            OutlinedTextField(
                value = collectionName,
                onValueChange = { collectionName = it },
                label = { Text("Collection Name") },
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    if (collectionName.isNotBlank()) {
                        onCreate(collectionName)
                    }
                },
                enabled = collectionName.isNotBlank()
            ) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun CollectionsHelpDialog(
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Collections Help") },
        text = {
            Text(
                "Collections help you organize your coins by type, year, or value. " +
                        "You can create multiple collections and move coins between them."
            )
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Got it")
            }
        }
    )
}

// NEW: Clear History Confirmation Dialog
@Composable
fun ClearHistoryDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                Icons.Filled.Delete,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error
            )
        },
        title = { Text("Clear History?") },
        text = {
            Text(
                "Are you sure you want to clear all snap history? This action cannot be undone.",
                textAlign = TextAlign.Center
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text("Clear All")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun CollectionScreen(
    onOpenScanner: () -> Unit,
    onOpenCollectionDetail: (CollectionCoin) -> Unit = {},
    onSnapHistoryItemClick: (SnapHistoryItem) -> Unit = {},
    initialTab: Int = 0
) {
    val cs = MaterialTheme.colorScheme
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val authManager = remember { AuthManager(context) }
    val coinCaptureService = remember { CoinCaptureService(context) }
    val localStorage = remember { LocalCoinStorage(context) }

    var selectedTab by remember { mutableStateOf(initialTab) }
    val tabs = listOf("Collections", "Snap history")

    var showCreateDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var showClearHistoryDialog by remember { mutableStateOf(false) }  // NEW

    var snapHistory by remember { mutableStateOf<List<SnapHistoryItem>>(emptyList()) }
    var isLoadingHistory by remember { mutableStateOf(false) }
    var isClearingHistory by remember { mutableStateOf(false) }  // NEW
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var refreshTrigger by remember { mutableStateOf(0) }

    val collections = remember {
        mutableStateListOf(
            CollectionCoin(1, "Saved", 0, Color(0xFFFFCA28))
        )
    }

    val totalVaultValue = 371.55
    val totalCoins = snapHistory.size

    // Load snap history
    val loadSnapHistory = {
        scope.launch {
            isLoadingHistory = true
            errorMessage = null

            try {
                val accessToken = authManager.getAccessToken()
                val userId = authManager.getUserId()

                if (!accessToken.isNullOrEmpty() && !userId.isNullOrEmpty()) {
                    val result = coinCaptureService.getUserCoinCaptures(
                        accessToken = accessToken,
                        userId = userId
                    )

                    result.fold(
                        onSuccess = { captures ->
                            snapHistory = captures.map { capture ->
                                SnapHistoryItem(
                                    id = capture.id,
                                    coinName = capture.coin_name,
                                    referencePrice = capture.reference_price,
                                    timestamp = formatTimestamp(capture.created_at),
                                    imageUrl = capture.image_url,
                                    localPath = capture.local_path,
                                    country = capture.country,
                                    year = capture.year,
                                    denomination = capture.denomination,
                                    confidence = capture.confidence
                                )
                            }.sortedByDescending { it.id }
                            errorMessage = null
                        },
                        onFailure = { error ->
                            errorMessage = when {
                                error.message?.contains("JWT") == true -> 
                                    "Authentication error. Please log in again."
                                error.message?.contains("network") == true -> 
                                    "Network error. Check your connection."
                                else -> 
                                    "Failed to load: ${error.message}"
                            }
                        }
                    )
                } else {
                    val localCaptures = localStorage.getAll()
                    snapHistory = localCaptures.map { local ->
                        SnapHistoryItem(
                            id = local.id,
                            coinName = local.coinName,
                            referencePrice = local.referencePrice,
                            timestamp = formatLocalTimestamp(local.timestamp),
                            imageUrl = null,
                            localPath = local.localPath,
                            country = local.country,
                            year = local.year,
                            denomination = local.denomination,
                            confidence = local.confidence
                        )
                    }.sortedByDescending { it.id }
                    errorMessage = null
                }
            } catch (e: Exception) {
                e.printStackTrace()
                errorMessage = "Unexpected error: ${e.localizedMessage}"
            } finally {
                isLoadingHistory = false
            }
        }
    }

    // NEW: Clear history function
    val clearHistory = {
        scope.launch {
            isClearingHistory = true
            try {
                val accessToken = authManager.getAccessToken()
                val userId = authManager.getUserId()

                if (!accessToken.isNullOrEmpty() && !userId.isNullOrEmpty()) {
                    // Clear from Supabase
                    val result = coinCaptureService.deleteAllUserCaptures(
                        accessToken = accessToken,
                        userId = userId
                    )
                    
                    result.fold(
                        onSuccess = {
                            snapHistory = emptyList()
                            showClearHistoryDialog = false
                        },
                        onFailure = { error ->
                            errorMessage = "Failed to clear history: ${error.message}"
                        }
                    )
                } else {
                    // Clear from local storage
                    localStorage.clearAll()
                    snapHistory = emptyList()
                    showClearHistoryDialog = false
                }
            } catch (e: Exception) {
                e.printStackTrace()
                errorMessage = "Failed to clear history: ${e.localizedMessage}"
            } finally {
                isClearingHistory = false
            }
        }
    }

    LaunchedEffect(selectedTab, refreshTrigger) {
        if (selectedTab == 1) {
            loadSnapHistory()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(cs.background)
    ) {
        // TOP BAR with Clear History option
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

            Row {
                // Show clear history button only when on snap history tab and has items
                if (selectedTab == 1 && snapHistory.isNotEmpty()) {
                    IconButton(onClick = { showClearHistoryDialog = true }) {
                        Icon(
                            Icons.Filled.DeleteSweep,
                            contentDescription = "Clear History",
                            tint = cs.onSurfaceVariant
                        )
                    }
                }
                
                IconButton(onClick = { showHelpDialog = true }) {
                    Icon(
                        Icons.Filled.Help,
                        contentDescription = "Help",
                        tint = cs.onSurfaceVariant
                    )
                }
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

        // CONTENT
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
                    isLoading = isLoadingHistory,
                    errorMessage = errorMessage,
                    onIdentify = onOpenScanner,
                    onHistoryItemClick = onSnapHistoryItemClick,
                    onRetry = {
                        refreshTrigger++
                    }
                )
            }

            // Show loading overlay when clearing
            if (isClearingHistory) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(cs.background.copy(alpha = 0.7f)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        CircularProgressIndicator(color = cs.primary)
                        Text(
                            "Clearing history...",
                            color = cs.onBackground,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }

    // Dialogs
    if (showCreateDialog) {
        CreateCollectionDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { collectionName ->
                collections.add(
                    CollectionCoin(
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

    if (showHelpDialog) {
        CollectionsHelpDialog(onDismiss = { showHelpDialog = false })
    }

    // NEW: Clear history confirmation dialog
    if (showClearHistoryDialog) {
        ClearHistoryDialog(
            onDismiss = { showClearHistoryDialog = false },
            onConfirm = clearHistory
        )
    }
}

@Composable
fun SnapHistoryTabContent(
    snapHistory: List<SnapHistoryItem>,
    isLoading: Boolean,
    errorMessage: String?,
    onIdentify: () -> Unit,
    onHistoryItemClick: (SnapHistoryItem) -> Unit,
    onRetry: () -> Unit
) {
    val cs = MaterialTheme.colorScheme

    Box(modifier = Modifier.fillMaxSize()) {
        when {
            isLoading -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(color = cs.primary)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Loading your coins...",
                        color = cs.onSurfaceVariant
                    )
                }
            }

            errorMessage != null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        Icons.Filled.Error,
                        contentDescription = null,
                        tint = cs.error,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Oops!",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = cs.onBackground
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        errorMessage,
                        fontSize = 14.sp,
                        color = cs.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = onRetry) {
                        Text("Retry")
                    }
                }
            }

            snapHistory.isEmpty() -> {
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
            }

            else -> {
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
        }

        // FAB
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
                if (item.imageUrl != null || item.localPath != null) {
                    AsyncImage(
                        model = item.imageUrl ?: item.localPath,
                        contentDescription = "Coin image",
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        Icons.Filled.MonetizationOn,
                        contentDescription = null,
                        tint = Color.Gray,
                        modifier = Modifier.size(32.dp)
                    )
                }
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

                    item.confidence?.let { conf ->
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "${(conf * 100).toInt()}%",
                            fontSize = 12.sp,
                            color = cs.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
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

fun formatTimestamp(isoDate: String): String {
    return try {
        val formats = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSSSSSXXX",
            "yyyy-MM-dd'T'HH:mm:ss.SSSSSS",
            "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
            "yyyy-MM-dd'T'HH:mm:ss.SSS",
            "yyyy-MM-dd'T'HH:mm:ssXXX",
            "yyyy-MM-dd'T'HH:mm:ss",
            "yyyy-MM-dd HH:mm:ss"
        )
        
        var date: Date? = null
        for (format in formats) {
            try {
                val inputFormat = SimpleDateFormat(format, Locale.getDefault()).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }
                date = inputFormat.parse(isoDate)
                if (date != null) break
            } catch (e: Exception) {
                continue
            }
        }
        
        if (date == null) return "Unknown"

        val now = Calendar.getInstance()
        val captureDate = Calendar.getInstance().apply { time = date }

        val diffInDays = ((now.timeInMillis - captureDate.timeInMillis) / (1000 * 60 * 60 * 24)).toInt()

        when {
            diffInDays == 0 -> "Today"
            diffInDays == 1 -> "Yesterday"
            diffInDays < 7 -> "$diffInDays days ago"
            else -> SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(date)
        }
    } catch (e: Exception) {
        "Unknown"
    }
}

fun formatLocalTimestamp(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diffInDays = ((now - timestamp) / (1000 * 60 * 60 * 24)).toInt()

    return when {
        diffInDays == 0 -> "Today"
        diffInDays == 1 -> "Yesterday"
        diffInDays < 7 -> "$diffInDays days ago"
        else -> SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(timestamp))
    }
}
