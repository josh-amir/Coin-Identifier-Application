package com.example.coinidentifier.FrontEndUIUX.Screens.settings

import android.app.Activity
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.coinidentifier.MainActivity
import com.example.coinidentifier.utils.LocaleHelper
import com.example.coinidentifier.ai.AIAssistantDialog
import com.example.coinidentifier.utils.SettingsManager
import com.example.coinidentifier.utils.ExportManager
// import com.example.coinidentifier.utils.HapticFeedbackHelper
import com.example.coinidentifier.utils.SoundHelper
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    onOpenTeam: () -> Unit,
    onOpenProfile: () -> Unit,
    darkThemeEnabled: Boolean,
    onDarkThemeEnabledChange: (Boolean) -> Unit,
    currentCurrency: String = "PHP",
    onCurrencyChange: (String) -> Unit = {},
    currentLanguage: String = "en",
    onContactSupport: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Initialize managers
    val settingsManager = remember { SettingsManager.getInstance(context) }
    val exportManager = remember { ExportManager(context) }
    // val hapticHelper = remember { HapticFeedbackHelper(context) }
    val soundHelper = remember { SoundHelper(context) }

    // Collect settings state
    val soundEnabled by settingsManager.soundEnabled.collectAsState()
    val autoSaveEnabled by settingsManager.autoSaveEnabled.collectAsState()
    val highQualityCamera by settingsManager.highQualityCamera.collectAsState()
    val autoIdentify by settingsManager.autoIdentify.collectAsState()
    val showGrid by settingsManager.showGrid.collectAsState()
    val notificationsEnabled by settingsManager.notificationsEnabled.collectAsState()
    val hapticFeedback by settingsManager.hapticFeedback.collectAsState()
    val confidenceThreshold by settingsManager.confidenceThreshold.collectAsState()

    var displayCurrency by remember { mutableStateOf(currentCurrency) }
    var displayLanguage by remember {
        mutableStateOf(
            when(currentLanguage) {
                "tl" -> "Filipino (Tagalog)"
                "ceb" -> "Cebuano"
                else -> "English"
            }
        )
    }

    var showCurrencyDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showClearHistoryDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var showBackupDialog by remember { mutableStateOf(false) }
    var showAIAssistantDialog by remember { mutableStateOf(false) }
    var showConfidenceDialog by remember { mutableStateOf(false) }

    // Cleanup
    DisposableEffect(Unit) {
        onDispose {
            soundHelper.release()
        }
    }

    // Update display values when props change
    LaunchedEffect(currentCurrency) {
        displayCurrency = currentCurrency
    }

    LaunchedEffect(currentLanguage) {
        displayLanguage = when(currentLanguage) {
            "tl" -> "Filipino (Tagalog)"
            "ceb" -> "Cebuano"
            else -> "English"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Settings",
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 32.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.5).sp
        )

        Spacer(modifier = Modifier.height(24.dp))
        ProfileSection(onOpenProfile = onOpenProfile)
        Spacer(modifier = Modifier.height(32.dp))

        // --- APPEARANCE ---
        SettingsSectionTitle("Appearance")

        SettingsSwitchItem(
            icon = Icons.Outlined.DarkMode,
            title = "Dark Mode",
            checked = darkThemeEnabled,
            onCheckedChange = {
                // if (hapticFeedback) // hapticHelper.performHapticFeedback()
                onDarkThemeEnabledChange(it)
            }
        )

        SettingsItem(
            icon = Icons.Outlined.Language,
            title = "Language",
            value = displayLanguage,
            onClick = {
                // if (hapticFeedback) // hapticHelper.performHapticFeedback()
                showLanguageDialog = true
            }
        )

        Spacer(modifier = Modifier.height(24.dp))

        // --- CAMERA & SCANNING ---
        SettingsSectionTitle("Camera & Scanning")

        SettingsSwitchItem(
            icon = Icons.Outlined.CameraAlt,
            title = "High Quality Camera",
            checked = highQualityCamera,
            onCheckedChange = {
                // if (hapticFeedback) // hapticHelper.performHapticFeedback()
                settingsManager.setHighQualityCamera(it)
                Toast.makeText(
                    context,
                    if (it) "High quality mode enabled" else "Standard quality mode",
                    Toast.LENGTH_SHORT
                ).show()
            }
        )

        SettingsSwitchItem(
            icon = Icons.Outlined.GridOn,
            title = "Camera Grid Overlay",
            checked = showGrid,
            onCheckedChange = {
                // if (hapticFeedback) // hapticHelper.performHapticFeedback()
                settingsManager.setShowGrid(it)
                Toast.makeText(
                    context,
                    if (it) "Grid overlay enabled" else "Grid overlay disabled",
                    Toast.LENGTH_SHORT
                ).show()
            }
        )

        SettingsSwitchItem(
            icon = Icons.Outlined.AutoAwesome,
            title = "Auto-Identify",
            checked = autoIdentify,
            onCheckedChange = {
                // if (hapticFeedback) // hapticHelper.performHapticFeedback()
                settingsManager.setAutoIdentify(it)
                Toast.makeText(
                    context,
                    if (it) "Will auto-identify after capture" else "Manual identification",
                    Toast.LENGTH_SHORT
                ).show()
            }
        )

        SettingsItem(
            icon = Icons.Outlined.Speed,
            title = "Identification Confidence",
            value = "${(confidenceThreshold * 100).toInt()}%",
            onClick = {
                // if (hapticFeedback) // hapticHelper.performHapticFeedback()
                showConfidenceDialog = true
            }
        )

        SettingsSwitchItem(
            icon = Icons.AutoMirrored.Outlined.VolumeUp,
            title = "Scanner Sound",
            checked = soundEnabled,
            onCheckedChange = {
                // if (hapticFeedback) // hapticHelper.performHapticFeedback()
                settingsManager.setSoundEnabled(it)
                if (it) soundHelper.playScanSound()
                Toast.makeText(
                    context,
                    if (it) "Sound enabled" else "Sound disabled",
                    Toast.LENGTH_SHORT
                ).show()
            }
        )

        SettingsSwitchItem(
            icon = Icons.Outlined.Vibration,
            title = "Haptic Feedback",
            checked = hapticFeedback,
            onCheckedChange = {
                // hapticHelper.performHapticFeedback()
                settingsManager.setHapticFeedback(it)
                Toast.makeText(
                    context,
                    if (it) "Haptic feedback enabled" else "Haptic feedback disabled",
                    Toast.LENGTH_SHORT
                ).show()
            }
        )

        Spacer(modifier = Modifier.height(24.dp))

        // --- DATA & STORAGE ---
        SettingsSectionTitle("Data & Storage")

        SettingsSwitchItem(
            icon = Icons.Outlined.Save,
            title = "Auto-Save Scans",
            checked = autoSaveEnabled,
            onCheckedChange = {
                // if (hapticFeedback) // hapticHelper.performHapticFeedback()
                settingsManager.setAutoSaveEnabled(it)
                Toast.makeText(
                    context,
                    if (it) "Auto-save enabled" else "Manual save only",
                    Toast.LENGTH_SHORT
                ).show()
            }
        )

        SettingsItem(
            icon = Icons.Outlined.Paid,
            title = "Currency Display",
            value = when(displayCurrency) {
                "USD" -> "USD ($)"
                "EUR" -> "EUR (€)"
                "JPY" -> "JPY (¥)"
                else -> "PHP (₱)"
            },
            onClick = {
                // if (hapticFeedback) // hapticHelper.performHapticFeedback()
                showCurrencyDialog = true
            }
        )

        SettingsItem(
            icon = Icons.Outlined.Delete,
            title = "Clear Scan History",
            onClick = {
                // if (hapticFeedback) // hapticHelper.performHapticFeedback()
                showClearHistoryDialog = true
            }
        )

        SettingsItem(
            icon = Icons.Outlined.FileDownload,
            title = "Export Collection",
            value = "CSV/JSON",
            onClick = {
                // if (hapticFeedback) // hapticHelper.performHapticFeedback()
                showExportDialog = true
            }
        )

        SettingsItem(
            icon = Icons.Outlined.Backup,
            title = "Backup & Restore",
            onClick = {
                // if (hapticFeedback) // hapticHelper.performHapticFeedback()
                showBackupDialog = true
            }
        )

        Spacer(modifier = Modifier.height(24.dp))

        // --- NOTIFICATIONS ---
        SettingsSectionTitle("Notifications")

        SettingsSwitchItem(
            icon = Icons.Outlined.Notifications,
            title = "Push Notifications",
            checked = notificationsEnabled,
            onCheckedChange = {
                // if (hapticFeedback) // hapticHelper.performHapticFeedback()
                settingsManager.setNotificationsEnabled(it)
                Toast.makeText(
                    context,
                    if (it) "Notifications enabled" else "Notifications disabled",
                    Toast.LENGTH_SHORT
                ).show()
            }
        )

        Spacer(modifier = Modifier.height(24.dp))

        // --- CREDITS ---
        SettingsSectionTitle("Credits")
        SettingsItem(
            icon = Icons.Filled.Group,
            title = "Development Team",
            value = "5 Members",
            onClick = onOpenTeam
        )

        Spacer(modifier = Modifier.height(24.dp))

        // --- SUPPORT ---
        SettingsSectionTitle("Support")

        SettingsItem(
            icon = Icons.Outlined.SmartToy,
            title = "AI Assistant",
            value = "Ask questions",
            onClick = { showAIAssistantDialog = true }
        )

        SettingsItem(
            icon = Icons.Outlined.Email,
            title = "Contact Support",
            onClick = onContactSupport
        )

        SettingsItem(
            icon = Icons.Outlined.PrivacyTip,
            title = "Privacy Policy",
            onClick = { showPrivacyDialog = true }
        )

        SettingsItem(
            icon = Icons.Outlined.Info,
            title = "About Sinsilyo",
            value = "v1.0",
            onClick = { showAboutDialog = true }
        )

        Spacer(modifier = Modifier.height(40.dp))

        Button(
            onClick = {
                // if (hapticFeedback) // hapticHelper.performHapticFeedback()
                Toast.makeText(context, "Signed out securely.", Toast.LENGTH_SHORT).show()
            },
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text("Sign Out", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onError)
        }

        Spacer(modifier = Modifier.height(80.dp))
    }

    // --- DIALOGS ---
    if (showCurrencyDialog) {
        SimpleOptionDialog(
            title = "Select Currency",
            options = listOf("PHP (₱)", "USD ($)", "EUR (€)", "JPY (¥)"),
            onOptionSelected = { selected ->
                val currencyCode = when(selected) {
                    "USD ($)" -> "USD"
                    "EUR (€)" -> "EUR"
                    "JPY (¥)" -> "JPY"
                    else -> "PHP"
                }
                displayCurrency = currencyCode
                onCurrencyChange(currencyCode)
                showCurrencyDialog = false
                Toast.makeText(context, "Currency changed to $currencyCode", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { showCurrencyDialog = false }
        )
    }

    if (showLanguageDialog) {
        SimpleOptionDialog(
            title = "Select Language",
            options = listOf("English", "Filipino (Tagalog)", "Cebuano"),
            onOptionSelected = { selected ->
                displayLanguage = selected
                showLanguageDialog = false

                val code = when (selected) {
                    "Filipino (Tagalog)" -> "tl"
                    "Cebuano" -> "ceb"
                    else -> "en"
                }

                // Set locale and restart app
                LocaleHelper.setLocale(context, code)

                Toast.makeText(context, "Restarting app to apply language...", Toast.LENGTH_SHORT).show()

                // Restart the app
                val intent = Intent(context, MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                context.startActivity(intent)
                (context as? Activity)?.finish()
            },
            onDismiss = { showLanguageDialog = false }
        )
    }

    if (showClearHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showClearHistoryDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Clear History?", color = MaterialTheme.colorScheme.primary) },
            text = { Text("This will delete your logs.", color = MaterialTheme.colorScheme.onSurface) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearHistoryDialog = false
                        Toast.makeText(context, "Cleared.", Toast.LENGTH_SHORT).show()
                    }
                ) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showClearHistoryDialog = false }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }

    if (showPrivacyDialog) {
        PrivacyPolicyDialog(
            onDismiss = { showPrivacyDialog = false }
        )
    }

    if (showAboutDialog) {
        AboutDialog(
            appVersion = "v1.0",
            developers = listOf(
                "Created with love by dedicated BSCS-3 Developers",
                "Josh",
                "Mer",
                "Shayne",
                "Juliana",
                "Daisy"
            ),
            vision = "To make coin identification fast, accessible, and educational for everyone.",
            mission = listOf(
                "Help users identify coins using a simple scanning experience.",
                "Encourage learning by showing coin details and history.",
                "Support collecting by organizing identified coins in one place."
            ),
            onDismiss = { showAboutDialog = false }
        )
    }

    if (showExportDialog) {
        ExportDialog(
            onExport = { format ->
                showExportDialog = false
                scope.launch {
                    val uri = when(format) {
                        "CSV" -> exportManager.exportToCSV()
                        "JSON" -> exportManager.exportToJSON()
                        else -> exportManager.exportToExcel()
                    }

                    if (uri != null) {
                        if (soundEnabled) soundHelper.playSuccessSound()
                        // if (hapticFeedback) hapticHelper.performHapticFeedback(HapticFeedbackHelper.HapticType.SUCCESS)

                        val mimeType = when(format) {
                            "CSV" -> "text/csv"
                            "JSON" -> "application/json"
                            else -> "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                        }
                        exportManager.shareFile(uri, mimeType)

                        Toast.makeText(context, "Collection exported successfully!", Toast.LENGTH_SHORT).show()
                    } else {
                        // if (hapticFeedback) hapticHelper.performHapticFeedback(HapticFeedbackHelper.HapticType.ERROR)
                        Toast.makeText(context, "Export failed", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            onDismiss = { showExportDialog = false }
        )
    }

    if (showBackupDialog) {
        BackupRestoreDialog(
            onBackup = {
                showBackupDialog = false
                scope.launch {
                    val uri = exportManager.createBackup()
                    if (uri != null) {
                        if (soundEnabled) soundHelper.playSuccessSound()
                        // if (hapticFeedback) hapticHelper.performHapticFeedback(HapticFeedbackHelper.HapticType.SUCCESS)
                        exportManager.shareFile(uri, "application/octet-stream")
                        Toast.makeText(context, "Backup created successfully!", Toast.LENGTH_SHORT).show()
                    } else {
                        // if (hapticFeedback) hapticHelper.performHapticFeedback(HapticFeedbackHelper.HapticType.ERROR)
                        Toast.makeText(context, "Backup failed", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            onRestore = {
                showBackupDialog = false
                // if (hapticFeedback) hapticHelper.performHapticFeedback()
                Toast.makeText(context, "Select backup file to restore", Toast.LENGTH_SHORT).show()
                // TODO: Implement file picker for restore
            },
            onDismiss = { showBackupDialog = false }
        )
    }

    if (showAIAssistantDialog) {
        AIAssistantDialog(
            onDismiss = { showAIAssistantDialog = false }
        )
    }

    if (showConfidenceDialog) {
        ConfidenceThresholdDialog(
            currentThreshold = confidenceThreshold,
            onSave = { newThreshold ->
                // if (hapticFeedback) // hapticHelper.performHapticFeedback()
                settingsManager.setConfidenceThreshold(newThreshold)
                showConfidenceDialog = false
                Toast.makeText(context, "Confidence threshold updated to ${(newThreshold * 100).toInt()}%", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { showConfidenceDialog = false }
        )
    }
}

@Composable
fun ConfidenceThresholdDialog(
    currentThreshold: Float,
    onSave: (Float) -> Unit,
    onDismiss: () -> Unit
) {
    var threshold by remember { mutableFloatStateOf(currentThreshold) }
    val cs = MaterialTheme.colorScheme

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = cs.surface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Outlined.Speed,
                    contentDescription = null,
                    tint = cs.primary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Confidence Threshold", color = cs.onSurface, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column {
                Text(
                    "Minimum confidence for auto-identification",
                    color = cs.onSurfaceVariant,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                Text(
                    "${(threshold * 100).toInt()}%",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = cs.primary,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                Slider(
                    value = threshold,
                    onValueChange = { threshold = it },
                    valueRange = 0.5f..0.95f,
                    colors = SliderDefaults.colors(
                        thumbColor = cs.primary,
                        activeTrackColor = cs.primary,
                        inactiveTrackColor = cs.surfaceVariant
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("50%", fontSize = 12.sp, color = cs.onSurfaceVariant)
                    Text("95%", fontSize = 12.sp, color = cs.onSurfaceVariant)
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    "💡 Higher threshold = more accurate but fewer auto-identifications",
                    fontSize = 12.sp,
                    color = cs.onSurfaceVariant,
                    lineHeight = 16.sp
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(threshold) },
                colors = ButtonDefaults.buttonColors(containerColor = cs.primary)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = cs.onSurfaceVariant)
            }
        }
    )
}


/* ---------------------------
   Helper composables
---------------------------- */

@Composable
fun SimpleOptionDialog(
    title: String,
    options: List<String>,
    onOptionSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text(title, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                options.forEach { option ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOptionSelected(option) }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = false,
                            onClick = null,
                            colors = RadioButtonDefaults.colors(
                                selectedColor = MaterialTheme.colorScheme.primary,
                                unselectedColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(option, color = MaterialTheme.colorScheme.onSurface, fontSize = 16.sp)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}

@Composable
fun InfoDialog(
    title: String,
    content: String,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text(title, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold) },
        text = { Text(content, color = MaterialTheme.colorScheme.onSurface, lineHeight = 22.sp) },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = MaterialTheme.colorScheme.primary)
            }
        }
    )
}

@Composable
fun AboutDialog(
    appVersion: String,
    developers: List<String>,
    vision: String,
    mission: List<String>,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("About Sinsilyo", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Text(appVersion, color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp)
                Spacer(Modifier.height(12.dp))

                Text("Credits", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(Modifier.height(8.dp))
                developers.forEach { dev ->
                    Row(verticalAlignment = Alignment.Top) {
                        Text("• ", color = MaterialTheme.colorScheme.onSurface)
                        Text(dev, color = MaterialTheme.colorScheme.onSurface, lineHeight = 20.sp)
                    }
                }

                Spacer(Modifier.height(16.dp))
                Text("Vision", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(Modifier.height(6.dp))
                Text(vision, color = MaterialTheme.colorScheme.onSurface, lineHeight = 20.sp)

                Spacer(Modifier.height(16.dp))
                Text("Mission", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(Modifier.height(6.dp))
                mission.forEach { item ->
                    Row(verticalAlignment = Alignment.Top) {
                        Text("• ", color = MaterialTheme.colorScheme.onSurface)
                        Text(item, color = MaterialTheme.colorScheme.onSurface, lineHeight = 20.sp)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = MaterialTheme.colorScheme.primary)
            }
        }
    )
}

@Composable
fun ProfileSection(onOpenProfile: () -> Unit) {
    val cs = MaterialTheme.colorScheme

    // Premium gradient background
    val gradientBrush = Brush.linearGradient(
        colors = listOf(
            cs.primary.copy(alpha = 0.15f),
            cs.secondary.copy(alpha = 0.1f),
            cs.tertiary.copy(alpha = 0.08f)
        )
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(20.dp))
            .clickable { onOpenProfile() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = cs.surface)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(gradientBrush)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Avatar with border and badge
                Box {
                    Box(
                        modifier = Modifier
                            .size(70.dp)
                            .clip(CircleShape)
                            .border(3.dp, cs.primary, CircleShape)
                            .background(cs.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "C",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = cs.onPrimary
                        )
                    }

                    // Verified badge
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(cs.primary)
                            .border(2.dp, cs.surface, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.Verified,
                            contentDescription = null,
                            tint = cs.onPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Coin Hunter",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = cs.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.Stars,
                            contentDescription = null,
                            tint = cs.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            "Elite Collector",
                            fontSize = 13.sp,
                            color = cs.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    // Stats row
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        StatItem("24", "Coins", cs)
                        StatItem("5", "Collections", cs)
                        StatItem("89", "Points", cs)
                    }
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                    contentDescription = null,
                    tint = cs.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun StatItem(value: String, label: String, cs: ColorScheme) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            value,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = cs.onSurface
        )
        Text(
            label,
            fontSize = 11.sp,
            color = cs.onSurfaceVariant
        )
    }
}

@Composable
fun SettingsSectionTitle(text: String) {
    Text(
        text = text,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
fun SettingsItem(
    icon: ImageVector,
    title: String,
    value: String? = null,
    onClick: () -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }

    val backgroundColor by animateColorAsState(
        targetValue = if (isPressed)
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        else
            Color.Transparent,
        animationSpec = tween(100)
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable {
                isPressed = true
                onClick()
            },
        color = backgroundColor
    ) {
        Row(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Text(
                title,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f)
            )

            if (value != null) {
                Text(
                    value,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(end = 8.dp)
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.size(16.dp)
            )
        }
    }

    LaunchedEffect(isPressed) {
        if (isPressed) {
            kotlinx.coroutines.delay(100)
            isPressed = false
        }
    }
}

@Composable
fun SettingsSwitchItem(
    icon: ImageVector,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp)),
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (checked) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = if (checked) MaterialTheme.colorScheme.onPrimaryContainer
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Text(
                title,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f)
            )

            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                    checkedTrackColor = MaterialTheme.colorScheme.primary,
                    uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            )
        }
    }
}

@Composable
fun ExportDialog(
    onExport: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedFormat by remember { mutableStateOf("CSV") }
    val formats = listOf("CSV", "JSON", "Excel (.xlsx)")
    val cs = MaterialTheme.colorScheme

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = cs.surface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Outlined.FileDownload,
                    contentDescription = null,
                    tint = cs.primary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Export Collection", color = cs.onSurface, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column {
                Text(
                    "Choose export format:",
                    color = cs.onSurfaceVariant,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                formats.forEach { format ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { selectedFormat = format }
                            .background(
                                if (selectedFormat == format) cs.primaryContainer.copy(alpha = 0.5f)
                                else Color.Transparent
                            )
                            .padding(vertical = 12.dp, horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedFormat == format,
                            onClick = { selectedFormat = format },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = cs.primary,
                                unselectedColor = cs.onSurfaceVariant
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                format,
                                color = cs.onSurface,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                when (format) {
                                    "CSV" -> "Comma-separated values"
                                    "JSON" -> "JavaScript Object Notation"
                                    else -> "Microsoft Excel format"
                                },
                                color = cs.onSurfaceVariant,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onExport(selectedFormat) },
                colors = ButtonDefaults.buttonColors(containerColor = cs.primary)
            ) {
                Icon(Icons.Outlined.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Export")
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
fun PrivacyPolicyDialog(
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.9f),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = cs.surface)
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(cs.primaryContainer)
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Outlined.PrivacyTip,
                            contentDescription = null,
                            tint = cs.primary,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            "Privacy Policy",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = cs.onSurface
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            Icons.Filled.Close,
                            contentDescription = "Close",
                            tint = cs.onSurfaceVariant
                        )
                    }
                }

                // Content
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp)
                ) {
                    Text(
                        "Last Updated: January 2025",
                        fontSize = 13.sp,
                        color = cs.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    PrivacySectionInDialog(
                        title = "Introduction",
                        content = "Welcome to Sinsilyo. We are committed to protecting your privacy and ensuring the security of your personal information. This Privacy Policy explains how we collect, use, store, and protect your information when you use our Coin Identifier app."
                    )

                    PrivacySectionInDialog(
                        title = "Information We Collect",
                        content = """
                            • Camera and Photos: To identify coins through image recognition
                            • User Collections: To maintain your personal coin collections
                            • Device Information: To ensure app functionality
                            • Usage Analytics: To improve app features (optional)
                        """.trimIndent()
                    )

                    PrivacySectionInDialog(
                        title = "Data Storage",
                        content = "All your personal data, including photos and collections, is stored locally on your device. We do not store your photos or collection data on our servers. You maintain full control over your data."
                    )

                    PrivacySectionInDialog(
                        title = "Data Sharing",
                        content = "We DO NOT sell, trade, or rent your personal information to third parties. Your data remains private and secure on your device."
                    )

                    PrivacySectionInDialog(
                        title = "Your Rights",
                        content = """
                            • Access: View all data stored within the app
                            • Deletion: Delete specific items or your entire collection
                            • Opt-Out: Disable analytics in settings
                            • Camera Permissions: Revoke access in device settings
                        """.trimIndent()
                    )

                    PrivacySectionInDialog(
                        title = "Contact Us",
                        content = "If you have questions about this Privacy Policy, please contact us at support@sinsilyo.app"
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    // Close button at bottom
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = cs.primary)
                    ) {
                        Text("I Understand", fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun PrivacySectionInDialog(
    title: String,
    content: String
) {
    val cs = MaterialTheme.colorScheme

    Column(modifier = Modifier.padding(bottom = 18.dp)) {
        Text(
            title,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = cs.onSurface
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            content,
            fontSize = 14.sp,
            color = cs.onSurfaceVariant,
            lineHeight = 20.sp
        )
    }
}

@Composable
fun BackupRestoreDialog(
    onBackup: () -> Unit,
    onRestore: () -> Unit,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = cs.surface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Outlined.Backup,
                    contentDescription = null,
                    tint = cs.primary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Backup & Restore", color = cs.onSurface, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "Manage your data:",
                    color = cs.onSurfaceVariant,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                // Backup Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = cs.primaryContainer.copy(alpha = 0.3f)
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.CloudUpload,
                                contentDescription = null,
                                tint = cs.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Create Backup",
                                fontWeight = FontWeight.Bold,
                                color = cs.onSurface
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Save all your collections and data",
                            fontSize = 12.sp,
                            color = cs.onSurfaceVariant
                        )
                    }
                }

                // Restore Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = cs.secondaryContainer.copy(alpha = 0.3f)
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.CloudDownload,
                                contentDescription = null,
                                tint = cs.secondary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Restore from Backup",
                                fontWeight = FontWeight.Bold,
                                color = cs.onSurface
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Load previously saved data",
                            fontSize = 12.sp,
                            color = cs.onSurfaceVariant
                        )
                    }
                }

                Text(
                    "⚠ Restoring will replace current data",
                    fontSize = 12.sp,
                    color = cs.error,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onRestore) {
                    Icon(Icons.Filled.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Restore")
                }
                Button(
                    onClick = onBackup,
                    colors = ButtonDefaults.buttonColors(containerColor = cs.primary)
                ) {
                    Icon(Icons.Filled.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Backup")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = cs.onSurfaceVariant)
            }
        }
    )
}
