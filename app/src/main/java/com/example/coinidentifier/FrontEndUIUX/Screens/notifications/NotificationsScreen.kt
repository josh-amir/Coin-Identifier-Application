package com.example.coinidentifier.FrontEndUIUX.Screens.notifications

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.coinidentifier.utils.DailyTipsManager
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext


data class NotificationItem(
    val id: Int,
    val title: String,
    val message: String,
    val timestamp: String,
    val icon: ImageVector,
    val iconColor: Color,
    val isRead: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(onBack: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val context = LocalContext.current // ADD THIS

    // Sample notifications (welcome message + placeholders)
    val notifications = remember {
        mutableStateListOf(
            NotificationItem(
                id = 1,
                title = "Welcome to Sinsilyo! 🎉",
                message = "Start identifying coins with our powerful AI technology. Tap the scan button to begin your collecting journey!",
                timestamp = "Just now",
                icon = Icons.Filled.Celebration,
                iconColor = Color(0xFFFFCA28), // CoinGold
                isRead = false
            ),
            NotificationItem(
                id = 2,
                title = "New Feature Available",
                message = "Check out the updated Explore section with detailed coin history and facts.",
                timestamp = "2 hours ago",
                icon = Icons.Filled.NewReleases,
                iconColor = Color(0xFF0038A8), // PhilBlue
                isRead = false
            )
        )
    }

    // ADD THIS BLOCK - Automatically add daily tip
    LaunchedEffect(Unit) {
        val dailyTip = DailyTipsManager.checkAndGetDailyTip(context)

        if (dailyTip != null) {
            // Create notification from daily tip
            val tipNotification = NotificationItem(
                id = System.currentTimeMillis().toInt(), // Unique ID
                title = "Daily Tip: ${dailyTip.title}",
                message = dailyTip.message,
                timestamp = "Today",
                icon = dailyTip.icon,
                iconColor = when(dailyTip.category) {
                    "History" -> Color(0xFF0038A8) // Blue
                    "Tips" -> Color(0xFFFFCA28) // Gold
                    "Security" -> Color(0xFFCE1126) // Red
                    "Nature" -> Color(0xFF4CAF50) // Green
                    "App Tips" -> Color(0xFF2196F3) // Light Blue
                    else -> Color(0xFFFFCA28) // Default Gold
                },
                isRead = false
            )

            // Add at the beginning of the list
            notifications.add(0, tipNotification)
        }
    }

    var showClearDialog by remember { mutableStateOf(false) }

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
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .background(cs.surfaceVariant, CircleShape)
                            .size(40.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = cs.onSurface)
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            "Notifications",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = cs.onSurface
                        )
                        Text(
                            "${notifications.count { !it.isRead }} unread",
                            fontSize = 12.sp,
                            color = cs.onSurfaceVariant
                        )
                    }
                }

                // Clear All Button
                TextButton(
                    onClick = { showClearDialog = true },
                    enabled = notifications.isNotEmpty()
                ) {
                    Text(
                        "Clear All",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (notifications.isNotEmpty()) cs.primary else cs.onSurfaceVariant
                    )
                }
            }
        }

        // NOTIFICATIONS LIST
        if (notifications.isEmpty()) {
            // Empty State
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Filled.NotificationsNone,
                        contentDescription = null,
                        tint = cs.onSurfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.size(80.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "No notifications yet",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = cs.onSurfaceVariant
                    )
                    Text(
                        "We'll notify you when something new arrives",
                        fontSize = 14.sp,
                        color = cs.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(notifications, key = { it.id }) { notification ->
                    NotificationCard(
                        notification = notification,
                        onMarkAsRead = {
                            val index = notifications.indexOf(notification)
                            if (index != -1) {
                                notifications[index] = notification.copy(isRead = true)
                            }
                        },
                        onDelete = {
                            notifications.remove(notification)
                        }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(80.dp))
                }
            }
        }
    }

    // CLEAR ALL DIALOG
    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = cs.surface,
            title = {
                Text(
                    "Clear All Notifications?",
                    color = cs.onSurface,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    "This will remove all notifications from your inbox.",
                    color = cs.onSurfaceVariant,
                    lineHeight = 20.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        notifications.clear()
                        showClearDialog = false
                    }
                ) {
                    Text("Clear", color = cs.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Cancel", color = cs.onSurfaceVariant)
                }
            }
        )
    }
}

@Composable
private fun NotificationCard(
    notification: NotificationItem,
    onMarkAsRead: () -> Unit,
    onDelete: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    var showMenu by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                if (!notification.isRead) {
                    onMarkAsRead()
                }
            },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (notification.isRead) {
                cs.surface
            } else {
                cs.primaryContainer.copy(alpha = 0.15f)
            }
        ),
        border = ButtonDefaults.outlinedButtonBorder.copy(
            width = if (notification.isRead) 0.5.dp else 1.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Icon
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(notification.iconColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    notification.icon,
                    contentDescription = null,
                    tint = notification.iconColor,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Content
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = notification.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = cs.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    // Unread Indicator
                    if (!notification.isRead) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(cs.primary)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = notification.message,
                    fontSize = 13.sp,
                    color = cs.onSurfaceVariant,
                    lineHeight = 18.sp,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = notification.timestamp,
                        fontSize = 11.sp,
                        color = cs.onSurfaceVariant.copy(alpha = 0.7f)
                    )

                    // Action Menu
                    Box {
                        IconButton(
                            onClick = { showMenu = true },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                Icons.Filled.MoreVert,
                                contentDescription = "More options",
                                tint = cs.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false }
                        ) {
                            if (!notification.isRead) {
                                DropdownMenuItem(
                                    text = { Text("Mark as read") },
                                    onClick = {
                                        onMarkAsRead()
                                        showMenu = false
                                    },
                                    leadingIcon = {
                                        Icon(Icons.Filled.DoneAll, contentDescription = null)
                                    }
                                )
                            }
                            DropdownMenuItem(
                                text = { Text("Delete") },
                                onClick = {
                                    onDelete()
                                    showMenu = false
                                },
                                leadingIcon = {
                                    Icon(
                                        Icons.Filled.Delete,
                                        contentDescription = null,
                                        tint = cs.error
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}