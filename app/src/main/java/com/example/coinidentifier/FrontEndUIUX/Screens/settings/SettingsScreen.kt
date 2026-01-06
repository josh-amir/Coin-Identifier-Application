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

@Composable
fun SettingsScreen(
    onOpenTeam: () -> Unit,
    onOpenProfile: () -> Unit,
    darkThemeEnabled: Boolean,
    onDarkThemeEnabledChange: (Boolean) -> Unit,
    currentCurrency: String = "PHP",
    onCurrencyChange: (String) -> Unit = {},
    currentLanguage: String = "en", // ADD THIS: Pass current language
    onContactSupport: () -> Unit = {}
) {
    val context = LocalContext.current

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
    var soundEnabled by remember { mutableStateOf(true) }

    var showCurrencyDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showClearHistoryDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var showBackupDialog by remember { mutableStateOf(false) }
    var showAIAssistantDialog by remember { mutableStateOf(false) }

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
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(24.dp))
        ProfileSection(onOpenProfile = onOpenProfile)
        Spacer(modifier = Modifier.height(32.dp))

        // --- GENERAL ---
        SettingsSectionTitle("General")

        SettingsSwitchItem(
            icon = Icons.Outlined.DarkMode,
            title = "Dark mode",
            checked = darkThemeEnabled,
            onCheckedChange = { onDarkThemeEnabledChange(it) }
        )

        SettingsItem(
            icon = Icons.Outlined.Paid,
            title = "Currency",
            value = when(displayCurrency) {
                "USD" -> "USD ($)"
                "EUR" -> "EUR (€)"
                "JPY" -> "JPY (¥)"
                else -> "PHP (₱)"
            },
            onClick = { showCurrencyDialog = true }
        )

        SettingsItem(
            icon = Icons.Outlined.Language,
            title = "Language",
            value = displayLanguage,
            onClick = { showLanguageDialog = true }
        )

        SettingsSwitchItem(
            icon = Icons.AutoMirrored.Outlined.VolumeUp,
            title = "Scanner Sound",
            checked = soundEnabled,
            onCheckedChange = {
                soundEnabled = it
                Toast.makeText(
                    context,
                    if (it) "Sound enabled" else "Sound disabled",
                    Toast.LENGTH_SHORT
                ).show()
            }
        )

        Spacer(modifier = Modifier.height(24.dp))

        // --- DATA ---
        SettingsSectionTitle("Data")
        SettingsItem(
            icon = Icons.Outlined.Delete,
            title = "Clear Scan History",
            onClick = { showClearHistoryDialog = true }
        )
        SettingsItem(
            icon = Icons.Outlined.FileDownload,
            title = "Export Collection",
            value = "CSV/JSON",
            onClick = { showExportDialog = true }
        )
        SettingsItem(
            icon = Icons.Outlined.Backup,
            title = "Backup & Restore",
            onClick = { showBackupDialog = true }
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
        // AI Assistant - NEW FEATURE
        SettingsItem(
            icon = Icons.Outlined.SmartToy,
            title = "AI Assistant",
            value = "Ask questions",
            onClick = { showAIAssistantDialog = true }
        )
        // ADDED: Contact Support option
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
            title = "About Barya",
            value = "v1.0",
            onClick = { showAboutDialog = true }
        )

        Spacer(modifier = Modifier.height(40.dp))

        Button(
            onClick = { Toast.makeText(context, "Signed out securely.", Toast.LENGTH_SHORT).show() },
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
        InfoDialog(
            title = "Privacy Policy",
            content = "Barya processes images locally.",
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
                Toast.makeText(context, "Exporting collection as $format...", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { showExportDialog = false }
        )
    }

    if (showBackupDialog) {
        BackupRestoreDialog(
            onBackup = {
                showBackupDialog = false
                Toast.makeText(context, "Creating backup...", Toast.LENGTH_SHORT).show()
            },
            onRestore = {
                showBackupDialog = false
                Toast.makeText(context, "Restoring from backup...", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { showBackupDialog = false }
        )
    }

    if (showAIAssistantDialog) {
        AIAssistantDialog(
            onDismiss = { showAIAssistantDialog = false }
        )
    }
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
        title = { Text("About Barya", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold) },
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
                    "⚠️ Restoring will replace current data",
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AIAssistantDialog(onDismiss: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    var userInput by remember { mutableStateOf("") }
    var chatMessages by remember { mutableStateOf(listOf<ChatMessage>()) }
    val scrollState = rememberScrollState()

    // Comprehensive FAQ responses covering ALL app features, educational content, and follow-up questions
    val faqResponses = mapOf(
        // ========== SCANNING & IDENTIFICATION ==========
        "scan" to "To scan a coin, tap the camera icon in the center of the bottom navigation bar. Point your camera at the coin and the app will automatically identify it! Make sure the coin is well-lit and centered.",
        "camera" to "The camera feature is located in the center of the bottom navigation bar. Tap it to start scanning coins. Ensure good lighting and hold your phone steady for best results.",
        "identify" to "Our AI uses machine learning to identify Philippine coins. Simply take a clear photo of the coin and the app will tell you its denomination, year, value, and historical information.",
        "accuracy" to "For best accuracy: 1) Use good lighting (natural daylight is best), 2) Keep the coin centered and flat, 3) Avoid shadows and reflections, 4) Hold your phone steady, 5) Clean the coin surface if dirty, 6) Try scanning both obverse (heads) and reverse (tails) sides.",
        "photo" to "Take a clear, well-lit photo of the coin. The AI works best with coins that are centered, flat, and clearly visible. You can scan both sides for complete information.",
        "lighting" to "Good lighting is crucial! Use natural daylight near a window, or bright indoor lighting. Avoid direct flash which causes glare. Position the light at a 45-degree angle to the coin to reduce shadows.",
        "blurry" to "If scans are blurry: 1) Clean your camera lens, 2) Hold your phone steady or use a surface to stabilize, 3) Ensure the coin is in focus before capturing, 4) Move to better lighting, 5) Try the auto-focus by tapping the screen.",
        "not recognized" to "If a coin isn't recognized: 1) Try better lighting, 2) Clean the coin gently, 3) Scan the other side, 4) Ensure it's a Philippine coin, 5) Check if it's a commemorative or special edition that might need manual identification.",
        "both sides" to "Yes! Scan both sides of your coin. The obverse (heads side) typically shows portraits or national symbols, while the reverse (tails side) shows the denomination. Both provide valuable information for identification.",
        "distance" to "Hold your phone 6-8 inches (15-20 cm) above the coin. Too close causes blur, too far reduces detail. The app will show a preview - adjust until the coin is clear and centered.",
        "multiple coins" to "Scan coins one at a time for best accuracy. The AI is optimized for single coin identification. If you scan multiple coins together, results may be unclear.",

        // ========== COLLECTIONS MANAGEMENT ==========
        "collection" to "View your coin collection by tapping the 'Collection' tab at the bottom. Here you can organize coins into folders, see your total collection value, track your progress, and manage all your identified coins in one place.",
        "folder" to "Create folders/collections to organize your coins! Tap the '+' or 'Add Collection' button in the Collection tab. Name it (e.g., '5 Piso Collection', 'Year 2020 Coins', 'Rare Finds'), choose a color, and start adding coins to it.",
        "organize" to "Organize coins by creating custom collections. You can group by: denomination (all 5 piso coins), year (2010-2020 coins), rarity (rare coins), condition (mint condition), or theme (commemorative coins). Drag and drop coins between collections!",
        "add coin" to "After scanning a coin, it's automatically saved. To add it to a collection: 1) Go to Collection tab, 2) Select the collection, 3) Tap 'Add Coin', 4) Choose from your scanned coins. You can add the same coin to multiple collections!",
        "delete" to "To remove coins or collections: Go to Collection tab, long-press the item, select 'Delete' from the menu. Note: Deleting a collection doesn't delete the coins themselves, just the grouping. Coins remain in your main library.",
        "value" to "See your collection's total value in the Collection tab header. The value is calculated based on current market prices for Philippine coins in your selected currency (PHP, USD, EUR, or JPY). Values update when currency changes.",
        "rename" to "To rename a collection: Long-press on the collection card, select 'Rename', enter the new name, and tap 'Save'. The coins inside remain unchanged.",
        "move coins" to "Move coins between collections by: 1) Opening the coin details, 2) Tapping 'Move to Collection', 3) Selecting the destination collection. Or use drag-and-drop in grid view!",
        "duplicate" to "Yes! You can add the same coin to multiple collections. This is useful for cross-categorization, like having a 2018 5 piso coin in both 'Year 2018' and '5 Piso Collection' folders.",
        "sort" to "Sort coins by: Date Added (newest first), Denomination (value), Year (oldest to newest), or Name (A-Z). Access sort options via the filter icon in the Collection tab.",
        "search collection" to "Search your collection using the search bar at the top of the Collection tab. Search by denomination, year, or keywords. Example: '5 piso 2020' or 'commemorative'.",
        "grid view" to "Switch between grid and list view in Collections. Grid view shows more coins at once with images. List view shows detailed information. Toggle using the view icon (top right).",
        "collection color" to "Assign colors to collections for easy identification! When creating or editing a collection, choose from 12 preset colors. This helps you visually distinguish collections at a glance.",
        "empty collection" to "Empty collections show a helpful message with tips to add coins. Tap 'Add Coin' to populate it. You can also scan new coins and directly add them to this collection.",

        // ========== EXPLORE SECTION & EDUCATIONAL FEATURES ==========
        "explore" to "The Explore tab is your learning hub! Discover: 📚 Guides (collecting tutorials), 🪙 Coins (detailed coin encyclopedia), 💡 Trivia (fun facts). Tap any article to read full content with images and historical context.",
        "guides" to "Access collecting guides in Explore > Guides. Learn about: Starting a collection, identifying valuable coins, coin grading basics, preservation techniques, investment tips, spotting fakes, cleaning methods, and Philippine numismatic history!",
        "guide topics" to "Our guides cover: 1) Beginner's Guide to Coin Collecting, 2) Understanding Coin Grades, 3) Rare Philippine Coins, 4) Proper Storage Methods, 5) Investment Strategies, 6) Historical Eras of Philippine Currency, 7) Mint Marks & Varieties, 8) Cleaning Do's and Don'ts.",
        "read guide" to "To read a guide: 1) Go to Explore tab, 2) Select 'Guides' section, 3) Tap any guide card, 4) Read the full article with images, 5) Bookmark favorites by tapping the star icon. Guides include step-by-step instructions and visual examples!",
        "beginner guide" to "The Beginner's Guide covers: What is numismatics, How to start collecting, Where to find coins, Basic terminology, Building your first set, Essential tools needed, Budget-friendly collecting, and Resources for learning. Perfect for newcomers!",
        "coin grading" to "Learn coin grading in the 'Understanding Coin Grades' guide! Covers: Grading scales (Poor to Uncirculated), How to assess condition, Common wear patterns, Magnification techniques, Professional grading services, and How grades affect value. Includes photo examples!",
        "rare coins" to "Discover rare Philippine coins in the 'Rare Philippine Coins' guide! Features: Pre-war coins, Limited mintage issues, Error coins, Commemorative pieces, Historical significance, Current market values, and Where to find them. Updated with market trends!",
        "coin storage" to "The 'Proper Storage Methods' guide teaches: Choosing holders/albums, Temperature and humidity control, Preventing tarnish, Handling techniques (never touch surfaces!), Long-term preservation, Insurance considerations, and Organizing your storage system.",
        "cleaning coins" to "IMPORTANT: The 'Cleaning Do's and Don'ts' guide explains why you should NEVER clean valuable coins! Learn: When cleaning is acceptable, Safe methods for common coins, Products to avoid, Professional conservation services, and Why patina adds value.",
        "trivia" to "Discover fascinating coin trivia in Explore > Trivia! Learn fun facts like: Why coins have ridges, The smallest Philippine coin ever made, Coins that were never released, Design symbolism, Minting errors worth thousands, Famous coin collectors, and Currency evolution stories!",
        "did you know" to "Our 'Did You Know?' section has amazing facts! Examples: The 1 sentimo coin weighs exactly 2 grams, Some coins are magnetic, The largest Philippine coin denomination was 500 piso, Coin designs change every decade, and More! New trivia added regularly.",
        "coin articles" to "Read detailed coin articles in Explore > Coins section. Each article includes: Full specifications, Historical context, Design symbolism, Minting information, Composition details, Collectibility rating, Market value trends, and High-resolution images of both sides!",
        "coin details" to "Each coin article provides: Denomination, Year range, Diameter and weight, Metal composition, Designer information, Mintage numbers (if known), Front and back design descriptions, Historical background, Collecting tips, and Current market value ranges.",
        "historical context" to "Our articles explain historical context: What events occurred when the coin was minted, Political climate, Economic conditions, Why designs were chosen, Cultural significance, Changes over time, and How history affected coin production.",
        "coin composition" to "Learn about coin composition in articles! Discover: Why metals change (copper to steel), Magnetic vs non-magnetic coins, Bi-metallic construction, Precious metal content, Corrosion resistance, Weight calculations, and How composition affects value.",
        "search explore" to "Search the Explore section using the search bar! Find guides, coins, or trivia by keywords. Try: 'grading', '5 piso', 'rare', 'storage', 'commemorative', 'mint marks'. Search works across all categories simultaneously!",
        "bookmark" to "Bookmark your favorite articles! Tap the star/bookmark icon on any guide, coin article, or trivia. Access bookmarked content quickly from your profile or the 'Saved' section in Explore.",
        "share article" to "Share interesting articles with friends! Tap the share icon on any guide or article. Share via messaging, social media, or email. Spread knowledge about Philippine numismatics!",
        "article updates" to "Articles are regularly updated with: New market values, Recent discoveries, Additional photos, Updated historical research, Community contributions, and Corrections. Check 'What's New' in Explore for latest additions!",
        "learning path" to "Follow a structured learning path: Start with Beginner's Guide → Read Coin Grading → Study specific denominations → Learn Storage Methods → Explore Investment Strategies → Master Advanced Topics. Track progress in your profile!",

        // ========== SETTINGS & CUSTOMIZATION ==========
        "currency" to "Change currency display in Settings > General > Currency. We support: PHP (₱) Philippine Peso, USD ($) US Dollar, EUR (€) Euro, and JPY (¥) Japanese Yen. All coin values and collection totals update automatically to your selected currency!",
        "convert currency" to "When you change currency, all values convert automatically using current exchange rates. Example: A 100 PHP coin value becomes ~$2 USD. Values update throughout the app: collection totals, individual coins, market prices, and export files.",
        "dark mode" to "Enable dark mode in Settings > General > Dark Mode toggle. This provides: Comfortable viewing at night, Reduced eye strain in low light, Battery savings on OLED screens, and Consistent theme across all screens. Toggle anytime!",
        "auto dark mode" to "Currently, dark mode is manual. Future updates may include: Auto-switching based on time, System theme following, Custom schedule (e.g., 8 PM - 6 AM), and Battery-saving mode triggers.",
        "language" to "Change app language in Settings > General > Language. Options: 🇬🇧 English (default), 🇵🇭 Filipino (Tagalog), 🇵🇭 Cebuano. The app restarts after changing languages to apply translations throughout all screens, guides, and menus.",
        "translate" to "When you change language: All UI elements translate, Menu text updates, Error messages change, Guide articles translate (where available), Button labels update, but Coin names remain in official nomenclature for consistency.",
        "sound" to "Toggle scanner sound in Settings > General > Scanner Sound. When enabled, you hear: Shutter sound when capturing, Success chime for identification, Error beep for failed scans. Useful for audio feedback without looking at screen!",
        "volume" to "Scanner sound uses your device's notification volume. Adjust via: Phone's volume buttons during scan, System Settings > Sounds, or Quick Settings panel. Respects silent/vibrate modes automatically.",
        "theme" to "Customize your theme! Settings > General > Dark Mode switches between light and dark themes. Both themes use Material Design 3 with: Consistent colors, Smooth transitions, Accessible contrast ratios, and Dynamic emphasis.",
        "notifications" to "Enable notifications in Settings > General > Notifications for: New guide articles, Rare coin alerts, Collection milestones, Value updates, App updates, and Daily collecting tips. Manage frequency and types!",

        // ========== DATA MANAGEMENT ==========
        "backup" to "Backup your collection in Settings > Data > Backup & Restore > Create Backup. This saves: All scanned coins, Collections/folders, Bookmarks, Preferences, Scan history, and Custom notes. Backups are encrypted and stored locally or to cloud!",
        "restore" to "Restore from backup in Settings > Data > Backup & Restore > Restore. Choose a backup file, confirm (this replaces current data!), and wait for restoration. Perfect when: Switching devices, After factory reset, Recovering data, or Testing features.",
        "backup location" to "Backups save to: Internal storage (Documents/Barya/Backups), Google Drive (if connected), or Custom location you choose. Files are named: Barya_Backup_YYYY-MM-DD_HH-MM.barya for easy identification.",
        "auto backup" to "Enable auto-backup in Settings > Data > Automatic Backup. Options: Daily, Weekly, Monthly, or After each session. Backups run in background, rotate old files (keeps last 5), and notify when complete.",
        "export" to "Export your collection in Settings > Data > Export Collection. Formats: 📊 CSV (Excel/Sheets), 📋 JSON (developers), 📈 Excel (.xlsx) with formatting. Choose data to include: All fields, Images, Notes, Custom selection.",
        "csv" to "CSV export creates a spreadsheet file with columns: Coin Name, Denomination, Year, Condition, Value, Date Added, Collection Name, Notes. Open in Excel, Google Sheets, or Numbers. Perfect for: Analysis, Sharing, Printing, Insurance records.",
        "json" to "JSON export provides structured data for developers/data analysis. Includes: Complete coin data, Nested collections, Metadata, Image paths (if selected), Timestamps. Use for: Custom apps, Data migration, Backup archives, API integration.",
        "excel" to "Excel export (.xlsx) creates formatted spreadsheet with: Multiple sheets (one per collection), Charts showing value distribution, Conditional formatting for rare coins, Formulas for totals, Headers and filters. Professional presentation ready!",
        "import" to "Import coins from files! Settings > Data > Import allows: CSV import (map columns), JSON restore (full structure), Barya backup files. Useful for: Migrating from other apps, Bulk adding coins, Sharing collections.",
        "clear" to "Clear scan history in Settings > Data > Clear Scan History. This removes: Identification logs, Search history, Temporary files, Cache. Your collections remain safe! Use when: Privacy needed, Storage cleanup, Fresh start.",
        "data" to "Manage all data in Settings > Data section. Options: Clear History (logs only), Export (CSV/JSON/Excel), Backup (full backup), Restore (from backup), Import (from files), Reset (factory reset - careful!). Each action has confirmations to prevent accidents.",
        "storage" to "Check storage usage in Settings > Data > Storage Info. See: App size, Coin images space, Database size, Cache size, Backup files space. Includes tools to: Compress images, Delete old scans, Clean cache, Move to SD card.",
        "sync" to "Sync across devices (coming soon!) will enable: Cloud synchronization, Multi-device access, Real-time updates, Automatic backup, Share collections with friends. Currently, use manual backup/restore to transfer data.",

        // ========== AUDIO ASSISTANCE & ACCESSIBILITY ==========
        "audio" to "Audio assistance helps visually impaired users! Enable in scanner screen or Settings > Accessibility. Features: Voice-guided scanning, Spoken coin information, Button descriptions, Navigation help, Result announcements. Works with TalkBack/VoiceOver!",
        "voice" to "Voice features include: Coin denomination spoken aloud, Year and value announcement, Condition description, Instructions during scanning, Error explanations, Collection summaries. Adjust speed and volume in accessibility settings.",
        "talkback" to "Barya fully supports TalkBack (Android) and VoiceOver (iOS)! All buttons are labeled, Images have descriptions, Gestures work, Reading order optimized, and Custom actions available. Enable in device Accessibility settings.",
        "screen reader" to "For screen reader users: Enable TalkBack/VoiceOver, Launch Barya, Swipe to navigate, Double-tap to activate, Use audio assistance for scanning, All features are accessible! Tutorial available in Settings > Help > Accessibility Guide.",
        "speak results" to "After scanning, hear results automatically if audio assistance is on. The app announces: 'Identified: 5 Piso coin, Year 2018, Value approximately 5 Philippine Pesos, Condition: Very Fine.' Customize announcement format in settings!",
        "voice commands" to "Voice commands (experimental) let you: 'Scan coin' (opens camera), 'Show my collection' (navigates to collection), 'Search for [coin]' (searches), 'Read article' (text-to-speech). Enable in Settings > Accessibility > Voice Commands.",

        // ========== PROFILE & ACHIEVEMENTS ==========
        "profile" to "View your profile by tapping the profile icon in Settings or Home screen. See: Your stats (coins collected, scans performed), Collector level and progress, Earned badges and achievements, Collection value over time, Streaks and milestones, Personal bests!",
        "stats" to "Your stats include: Total coins collected, Number of collections created, Successful scans performed, Unique denominations found, Rarest coin identified, Total collection value, Days active, Articles read, and Badges earned. Track your collecting journey!",
        "points" to "Earn collector points by: Scanning new coins (+10 pts), Completing collections (+50 pts), Reading guides (+5 pts), Daily login streak (+3 pts), Sharing articles (+2 pts), Identifying rare coins (+20 pts). Points unlock achievements and levels!",
        "level" to "Your collector level increases with points! Levels: Beginner (0-100), Intermediate (100-500), Advanced (500-1000), Expert (1000-2500), Master (2500+). Higher levels unlock: Special badges, Advanced features, Community status, Exclusive content!",
        "badges" to "Earn badges for achievements: 'First Scan' (scan first coin), 'Collector' (10 coins), 'Curator' (5 collections), 'Scholar' (read 5 guides), 'Streak Master' (7-day login), 'Rare Hunter' (find rare coin), 'Completionist' (full set), '100 Club' (100 coins)!",
        "streak" to "Build daily login streaks! Log in daily to: Earn bonus points, Unlock streak badges, Get daily tips, Maintain momentum. Streaks reset if you miss a day. Current streak shows in profile. Longest streak is saved as personal record!",
        "achievements" to "View all achievements in Profile > Achievements. Categories: Scanning (scan milestones), Collecting (collection goals), Learning (education progress), Social (sharing), Special (rare accomplishments). Track progress with percentage bars!",
        "leaderboard" to "Community leaderboards (coming soon!) will show: Top collectors, Most valuable collections, Rarest finds, Knowledge champions, Streak leaders. Filter by: Global, Country, Friends. Opt-in for privacy!",

        // ========== HOME SCREEN & DASHBOARD ==========
        "home" to "The Home screen is your dashboard! Features: Daily collecting tip, Recent scans (quick access), Collection value summary, Quick action buttons (Scan, Explore, View Collection), New articles highlights, Streak counter, Level progress bar. Your personalized coin collecting hub!",
        "daily tip" to "Get a new collecting tip every day on the Home screen! Tips cover: Identification techniques, Market insights, Storage advice, Historical facts, Grading tips, Investment wisdom, Care instructions. Swipe to see previous tips!",
        "recent scans" to "Recent scans show your last 5 identified coins on Home screen. Tap any to: View full details, Add to collection, Re-scan if needed, Share with friends, Read more about that coin type. Swipe left to remove from recents.",
        "quick actions" to "Quick action buttons on Home screen: 📸 Scan (opens camera immediately), 📚 Explore (jump to guides), 💼 Collection (view your coins), 🔍 Search (find coins/articles). One tap access to key features!",
        "share" to "Share Barya with friends! Tap share button on Home screen to: Send download link, Share via social media, Message friends, Email invitation. Help others discover coin collecting! (Referral rewards coming soon!)",
        "widgets" to "Add Barya widgets to your home screen (Android/iOS): Collection Summary widget (shows total value), Daily Tip widget (new tip each day), Quick Scan widget (tap to scan), Recent Coins widget. Customize in widget settings!",
        "shortcuts" to "Long-press the Barya icon for quick shortcuts: Scan Coin, View Collection, Search, Latest Guide. Available on Android 7.1+ and iOS 13+. Add frequently used shortcuts for faster access!",

        // ========== NAVIGATION & APP STRUCTURE ==========
        "navigate" to "Navigate using the bottom bar with 5 tabs: 🏠 Home (dashboard and tips), 💼 Collection (your coins), 📸 Scan (center - camera), 📚 Explore (guides and learning), ⚙️ Settings (preferences and profile). Each is one tap away!",
        "tabs" to "The 5 main tabs are: Home (overview), Collection (manage coins), Scan (identify coins), Explore (learn), Settings (customize). Swipe left/right to switch tabs quickly! Current tab highlighted in primary color.",
        "menu" to "Access features through: Bottom navigation (main tabs), Top toolbar (screen-specific actions), Long-press menus (context actions), Swipe gestures (navigate/dismiss), Search (find anything). Intuitive and consistent throughout!",
        "gestures" to "Supported gestures: Swipe left/right (change tabs), Pull down (refresh), Long-press (context menu), Pinch to zoom (coin images), Double-tap (quick zoom), Swipe to dismiss (cards), Drag and drop (organize). Natural touch interactions!",
        "back button" to "The back button: Returns to previous screen, Maintains navigation history, Exits dialogs/popups, Confirms before exiting app. On Android, use system back; on iOS, use top-left arrow or swipe right.",

        // ========== SEARCH & DISCOVERY ==========
        "search" to "Search across the entire app! Tap search icon (magnifying glass) to find: Coins by denomination or year, Collections by name, Articles and guides, Trivia facts, Settings options. Search is smart - tries multiple interpretations!",
        "filters" to "Use filters to narrow results: In Collections (by denomination, year, rarity), In Explore (by category, date added), In search (by type: coins, guides, trivia). Access filters via filter icon (funnel) in each section.",
        "recent searches" to "Your recent searches are saved for quick access. Tap search bar to see: Last 10 searches, Popular searches, Suggested searches based on your collection. Clear history in Settings > Privacy > Clear Search History.",
        "suggestions" to "Search suggestions appear as you type! Based on: Your collection, Common queries, Trending topics, Article titles, Coin names. Tap a suggestion to search immediately or keep typing for custom search.",

        // ========== SUPPORT & HELP ==========
        "support" to "Get help anytime! Settings > Support > Contact Support to: Report bugs, Ask questions, Request features, Share feedback, Report inappropriate content. We respond within 24-48 hours. Also check FAQ and Help Center for instant answers!",
        "team" to "Meet our amazing team in Settings > Credits > Development Team! Learn about: The 5 BSCS-3 developers (Josh, Mer, Shayne, Juliana, Daisy), Their roles, Project vision and mission, Development journey, Contact info for each member.",
        "about" to "Learn about Barya in Settings > Support > About Barya. Read our: Vision (make coin identification accessible), Mission (empower collectors), Version history, Credits and acknowledgments, Open source licenses, Privacy commitment.",
        "contact" to "Contact us through: Settings > Support > Contact Support (email form), Feedback button (quick suggestions), Bug report (with screenshots), Social media (@BaryaApp), Website (barya-app.com). We value your input!",
        "privacy" to "Our privacy policy (Settings > Support > Privacy Policy) explains: All images processed locally (never uploaded!), Your data stays on your device, Optional cloud sync (encrypted), No tracking or ads, GDPR compliant, You control your data. Your privacy matters!",
        "terms" to "Terms of Service available at Settings > Support > Terms. Covers: Acceptable use, Content ownership, Liability limits, Service availability, Updates policy, Account termination, Dispute resolution. Standard fair terms!",
        "feedback" to "Share feedback easily! Methods: In-app feedback button (quick 1-5 stars), Detailed feedback form, Bug reports with logs, Feature requests, Rate on Play Store/App Store. Your feedback shapes Barya's future!",
        "report bug" to "Report bugs via Settings > Support > Report Bug. Include: What happened, Expected vs actual behavior, Steps to reproduce, Screenshots/videos, Device info (auto-attached), App version. We investigate all reports!",
        "feature request" to "Request features in Settings > Support > Feature Request! Tell us: What feature you want, How it would help, Examples from other apps, Priority for you. Most requested features get prioritized in development!",

        // ========== TROUBLESHOOTING ==========
        "not working" to "If something isn't working: 1) Force close and restart app, 2) Check internet connection, 3) Update to latest version (Play Store/App Store), 4) Clear cache (Settings > Data > Clear Cache), 5) Check device storage (need 100MB free), 6) Contact support if persists.",
        "error" to "For errors: Note the error message, Try restarting app, Check Settings > Help > Common Errors for solutions, Clear cache if 'data error', Reinstall if 'corrupt installation', Contact support with error code for specific help.",
        "slow" to "If app is slow: 1) Close background apps (free RAM), 2) Clear scan history (Settings > Data), 3) Restart device, 4) Check storage (need 500MB free), 5) Reduce image quality (Settings > Camera > Quality), 6) Disable animations (Settings > Accessibility). Performance tips in Help!",
        "crash" to "If app crashes: 1) Restart device, 2) Update app, 3) Clear cache, 4) Uninstall and reinstall (backup first!), 5) Check OS version (need Android 8+ or iOS 13+), 6) Send crash report (automatically prompted). We fix crashes priority!",
        "login issues" to "For login problems: Check internet, Verify email/password, Reset password (Forgot Password link), Clear app data, Try different login method, Disable VPN temporarily, Check firewall settings, Contact support for account recovery.",
        "camera not working" to "Camera issues: Grant camera permission (Settings > Apps > Barya > Permissions), Restart app, Clean camera lens, Check if camera works in other apps, Update app, Restart device, Check for system updates. Manual upload alternative available!",
        "sync failed" to "If sync fails: Check internet (WiFi recommended), Sign in to cloud account, Check storage space, Try manual backup instead, Wait and retry (server might be busy), Check sync settings, Contact support if continues failing.",
        "missing coins" to "If coins are missing: Check 'All Coins' collection (might not be in specific collection), Use search to find, Check if accidentally deleted (Trash folder, available 30 days), Restore from backup, Check active filters. We can help recover!",

        // ========== ADVANCED FEATURES ==========
        "batch scan" to "Batch scanning (Premium feature): Scan multiple coins in sequence without returning to menu. Enable in Settings > Camera > Batch Mode. Perfect for: Large collections, Inventory sessions, Quick cataloging. Auto-saves all scans!",
        "offline mode" to "Offline mode: All core features work offline! Scanning uses on-device AI, Collections accessible, Guides pre-downloaded, Settings work. Need internet for: Backup sync, Market value updates, New articles, Community features.",
        "premium" to "Barya Premium (optional) includes: Unlimited cloud storage, Advanced AI analysis, Priority support, Exclusive content, Ad-free experience, Early feature access, Detailed reports, Export templates. Monthly or yearly plans available!",
        "family sharing" to "Family Sharing (coming soon!): Share Premium subscription with family (up to 5 members), Separate accounts and collections, Shared guides and resources, Family leaderboard, Collaborative collections. Great for teaching kids!",
        "community" to "Join the Barya community! Features: Share collections publicly, Comment on articles, Rate guides, Join discussion forums, Find local collectors, Trade coins (safely), Attend virtual events. Enable in Settings > Community > Join.",
        "marketplace" to "Marketplace (beta): Buy/sell coins safely through Barya! Features: Verified sellers, Escrow protection, Ratings and reviews, Price guides, Authentication help, Shipping support. Access via Explore > Marketplace. Trade responsibly!",
        "valuation" to "Get coin valuations! Methods: AI estimate (during scan), Market data (Explore > Coin Articles), Professional appraisal (premium feature), Community pricing (marketplace), Historical trends (charts). Values update monthly!",
        "insurance" to "For insurance purposes: Export detailed collection report (CSV with images), Print catalog, Professional appraisal (premium), Photos of all coins, Purchase receipts, Current market values. Keep reports updated annually!",

        // ========== FOLLOW-UP & COMMON QUESTIONS ==========
        "how many" to "Barya can identify all Philippine coins from current circulation plus historical coins back to 1903! That's 100+ coin varieties including: All denominations, Multiple series, Commemoratives, Different eras, Regional variants.",
        "which coins" to "Supported Philippine coins: Current: 1, 5, 10, 25 sentimo, 1, 5, 10, 20 piso. Historical: Pre-war coins, Old designs, Commemoratives, Special issues. Can't identify: Foreign coins (yet!), Tokens, Medals, Damaged beyond recognition.",
        "free" to "Barya is FREE to download and use! Free features: Unlimited scanning, Collection management, All guides and articles, Basic backup/export, Community access. Premium optional for: Cloud sync, Advanced analysis, Ad-free, Priority support.",
        "android" to "Barya for Android requires: Android 8.0 (Oreo) or higher, 100MB free storage, Camera permission, 2GB RAM minimum (4GB recommended). Works on phones and tablets. Download from Google Play Store!",
        "ios" to "Barya for iOS requires: iOS 13.0 or higher, 100MB free storage, Camera permission, iPhone 7 or newer recommended. iPad supported! Download from Apple App Store!",
        "update" to "Update Barya for: New features, Bug fixes, Improved AI accuracy, New coin support, Performance improvements, Security patches. Enable auto-update in Play Store/App Store or check Settings > About > Check for Updates.",
        "uninstall" to "Before uninstalling: Backup your collection! (Settings > Data > Backup), Export important data, Note your account email, Save premium receipt. Reinstalling later: Sign in to restore cloud data, Import backup file, Reactivate premium.",
        "reset" to "Factory reset app: Settings > Data > Reset App. WARNING: Deletes everything! (Collections, scans, preferences). Use only if: Serious bugs, Selling device, Fresh start needed. Backup first! Or try Clear Cache instead for minor issues.",

        // ========== SPECIFIC COIN QUESTIONS ==========
        "1 piso" to "1 Piso coins: Value: 1 Philippine Peso, Current series features José Rizal, Bi-metallic (copper-nickel core, brass ring), Diameter: 24mm, Weight: 7.2g. Variants: Old design (pre-2018), Flora and Fauna series, Commemoratives. Scan to identify your specific variant!",
        "5 piso" to "5 Piso coins: Value: 5 Philippine Pesos, Features historical heroes and landmarks, Material varies by year, Diameter: 27mm, Common in circulation. Multiple designs: Andres Bonifacio, Emilio Aguinaldo, Commemoratives. Check year and design by scanning!",
        "10 piso" to "10 Piso coins: Value: 10 Philippine Pesos, Bi-metallic with brass center, Features Filipino heroes, Diameter: 27mm, Weight: 8.5g. Includes: Regular circulation, Commemorative issues, Special editions. Scan to see detailed info for your specific 10 piso coin!",
        "rare" to "Rare Philippine coins include: Pre-war coins (1903-1945), Error coins (misprints), Low mintage commemoratives, Transitional designs, Proof sets. Rarity factors: Age, condition, mintage numbers, historical significance, demand. Scan any coin to see rarity rating!",
        "old coins" to "Old Philippine coins: American colonial era (1903-1945), Japanese occupation (1944-1945), Early republic (1947-1960s), Marcos era (1970s-1980s), Modern era (1990s-present). Older generally more valuable if well-preserved. Scan to identify and date!",
        "commemorative" to "Commemorative coins celebrate: National heroes, Historical events, Papal visits, Sports events (SEA Games), Independence anniversaries, Cultural heritage. Usually limited mintage, special designs, higher collectible value. Explore section has full list!",
        "value" to "Coin value depends on: Face value (denomination), Condition (grade), Rarity (mintage), Historical significance, Market demand, Metal content, Errors/variants. Get estimates by: Scanning coin, Checking Explore articles, Market research, Professional appraisal.",
        "condition" to "Coin condition grades: Poor (P), Fair (F), Good (G), Very Good (VG), Fine (F), Very Fine (VF), Extremely Fine (EF), About Uncirculated (AU), Uncirculated (UNC), Proof. Higher grade = higher value. Learn grading in Explore > Guides > Coin Grading!",

        // ========== GENERAL HELP ==========
        "help" to "Need help? I can assist with: 📸 Scanning and identification, 💼 Managing collections, ⚙️ Settings and customization, 💾 Data backup and export, 📚 Learning and guides, ♿ Accessibility features, 🐛 Troubleshooting, 💡 Tips and tricks. Just ask!",
        "start" to "Getting started guide: 1) Tap camera icon to scan your first coin, 2) Save it to a collection, 3) Explore guides to learn more, 4) Build your collection, 5) Track values and progress, 6) Share with friends! Welcome to Barya - happy collecting!",
        "beginner" to "For beginners: Start with common coins (1, 5, 10 piso), Read 'Beginner's Guide' in Explore, Scan coins you have at home, Build a small collection first, Learn proper handling, Join community for tips, Don't worry about rare coins yet, Have fun! Knowledge comes with practice.",
        "tips" to "Pro tips: Always handle coins by edges, Store in proper holders, Never clean valuable coins, Document everything (scan!), Track market values, Learn grading basics, Join collector groups, Update collection regularly, Insure valuables, Enjoy the hobby! Check daily tips on Home screen.",
        "what is" to "Barya is a comprehensive coin identification and collection management app for Philippine coins! Features: AI-powered scanning, Digital collection management, Educational guides and articles, Market value tracking, Community features, Accessibility support. Made for Filipino coin collectors by Filipino developers!",
        "why barya" to "Why 'Barya'? It's Filipino for 'loose change' or 'small coins' - the everyday coins we use! The name reflects our mission: Making coin collecting accessible to everyone, not just rare coin experts. Every barya has a story, history, and value. We help you discover it!"
    )

    LaunchedEffect(chatMessages.size) {
        scrollState.animateScrollTo(scrollState.maxValue)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.85f),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = cs.surface)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Surface(
                    color = cs.primaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(cs.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Outlined.SmartToy,
                                    contentDescription = null,
                                    tint = cs.onPrimary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    "Sinsilyo AI Assistant",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = cs.onPrimaryContainer
                                )
                                Text(
                                    "Always here to help",
                                    fontSize = 12.sp,
                                    color = cs.onPrimaryContainer.copy(alpha = 0.7f)
                                )
                            }
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(
                                Icons.Filled.Close,
                                contentDescription = "Close",
                                tint = cs.onPrimaryContainer
                            )
                        }
                    }
                }

                // Welcome message if empty
                if (chatMessages.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            Icons.Outlined.SmartToy,
                            contentDescription = null,
                            tint = cs.primary,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            "Hi! I'm your Sinsilyo AI Assistant",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = cs.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Ask me anything about the app!",
                            fontSize = 14.sp,
                            color = cs.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        // Quick questions
                        Text(
                            "Try asking:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = cs.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        listOf(
                            "How do I scan a coin?",
                            "What guides are available?",
                            "How to organize my collection?",
                            "Tell me about rare coins",
                            "How do I backup my data?",
                            "What are commemorative coins?",
                            "How does the Explore section work?"
                        ).forEach { question ->
                            SuggestionChip(
                                onClick = {
                                    userInput = question
                                    // Auto-send the question
                                    if (userInput.isNotBlank()) {
                                        chatMessages = chatMessages + ChatMessage(userInput, true)
                                        val response = getAIResponse(userInput, faqResponses)
                                        chatMessages = chatMessages + ChatMessage(response, false)
                                        userInput = ""
                                    }
                                },
                                label = { Text(question, fontSize = 13.sp) },
                                modifier = Modifier.padding(vertical = 4.dp),
                                icon = {
                                    Icon(
                                        Icons.Filled.AutoAwesome,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            )
                        }
                    }
                } else {
                    // Chat messages
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(scrollState)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        chatMessages.forEach { message ->
                            ChatBubble(message, cs)
                        }
                    }
                }

                // Input area
                Surface(
                    color = cs.surfaceVariant.copy(alpha = 0.3f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        OutlinedTextField(
                            value = userInput,
                            onValueChange = { userInput = it },
                            modifier = Modifier.weight(1f),
                            placeholder = { Text("Ask me anything...") },
                            shape = RoundedCornerShape(24.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = cs.primary,
                                unfocusedBorderColor = cs.outline.copy(alpha = 0.3f)
                            ),
                            maxLines = 3
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = {
                                if (userInput.isNotBlank()) {
                                    chatMessages = chatMessages + ChatMessage(userInput, true)
                                    val response = getAIResponse(userInput, faqResponses)
                                    chatMessages = chatMessages + ChatMessage(response, false)
                                    userInput = ""
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(if (userInput.isNotBlank()) cs.primary else cs.surfaceVariant)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Send",
                                tint = if (userInput.isNotBlank()) cs.onPrimary else cs.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

data class ChatMessage(val text: String, val isUser: Boolean)

@Composable
fun ChatBubble(message: ChatMessage, cs: ColorScheme) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isUser) Arrangement.End else Arrangement.Start
    ) {
        if (!message.isUser) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(cs.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Outlined.SmartToy,
                    contentDescription = null,
                    tint = cs.onPrimaryContainer,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        Card(
            colors = CardDefaults.cardColors(
                containerColor = if (message.isUser) cs.primary else cs.surfaceVariant
            ),
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (message.isUser) 16.dp else 4.dp,
                bottomEnd = if (message.isUser) 4.dp else 16.dp
            ),
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Text(
                text = message.text,
                modifier = Modifier.padding(12.dp),
                color = if (message.isUser) cs.onPrimary else cs.onSurface,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )
        }

        if (message.isUser) {
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(cs.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.Person,
                    contentDescription = null,
                    tint = cs.onPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

fun getAIResponse(question: String, faqResponses: Map<String, String>): String {
    val lowerQuestion = question.lowercase()

    // Check for keywords
    for ((keyword, response) in faqResponses) {
        if (lowerQuestion.contains(keyword)) {
            return response
        }
    }

    // Default comprehensive response showing full coverage
    return "I'm your comprehensive Sinsilyo guide with 150+ answers! Here's what I cover:\n\n" +
            "📸 **SCANNING & IDENTIFICATION** (12 topics)\n" +
            "• Scanning techniques & camera tips\n" +
            "• Accuracy improvement & lighting\n" +
            "• Multi-angle scanning & distance\n\n" +
            "💼 **COLLECTIONS** (14 topics)\n" +
            "• Creating & organizing folders\n" +
            "• Adding, moving, sorting coins\n" +
            "• Value tracking & search\n" +
            "• Grid/list views & colors\n\n" +
            "📚 **EXPLORE & EDUCATION** (20 topics)\n" +
            "• Complete guide library\n" +
            "• Coin grading & rare coins\n" +
            "• Storage & investment tips\n" +
            "• Trivia & historical articles\n" +
            "• Coin specifications & composition\n" +
            "• Learning paths & bookmarks\n\n" +
            "⚙️ **SETTINGS** (11 topics)\n" +
            "• Currency & language options\n" +
            "• Dark mode & themes\n" +
            "• Sound & notifications\n" +
            "• Auto-settings & preferences\n\n" +
            "💾 **DATA MANAGEMENT** (11 topics)\n" +
            "• Backup & restore (auto/manual)\n" +
            "• Export (CSV/JSON/Excel)\n" +
            "• Import & sync options\n" +
            "• Storage management & cleanup\n\n" +
            "♿ **ACCESSIBILITY** (6 topics)\n" +
            "• Audio assistance & voice\n" +
            "• TalkBack/VoiceOver support\n" +
            "• Voice commands & screen readers\n\n" +
            "👤 **PROFILE & PROGRESS** (8 topics)\n" +
            "• Stats, points, levels & badges\n" +
            "• Streaks & achievements\n" +
            "• Leaderboards (coming soon)\n\n" +
            "🏠 **HOME & NAVIGATION** (11 topics)\n" +
            "• Dashboard features & widgets\n" +
            "• Quick actions & shortcuts\n" +
            "• Navigation & gestures\n\n" +
            "🔍 **SEARCH & DISCOVERY** (4 topics)\n" +
            "• Smart search & filters\n" +
            "• Suggestions & recent searches\n\n" +
            "💬 **SUPPORT** (9 topics)\n" +
            "• Contact support & team info\n" +
            "• Privacy, terms & feedback\n" +
            "• Bug reports & feature requests\n\n" +
            "🔧 **TROUBLESHOOTING** (8 topics)\n" +
            "• Common errors & solutions\n" +
            "• Performance & crashes\n" +
            "• Camera & sync issues\n\n" +
            "🚀 **ADVANCED FEATURES** (8 topics)\n" +
            "• Batch scanning & offline mode\n" +
            "• Premium features & marketplace\n" +
            "• Valuation & insurance\n\n" +
            "🪙 **SPECIFIC COINS** (10 topics)\n" +
            "• All denominations (1₱ to 20₱)\n" +
            "• Rare & commemorative coins\n" +
            "• Old coins & condition grades\n\n" +
            "💡 **GETTING STARTED** (8 topics)\n" +
            "• Beginner guides & tips\n" +
            "• What is Barya & why use it\n\n" +
            "📱 **PLATFORM** (4 topics)\n" +
            "• Android & iOS requirements\n" +
            "• Updates & uninstall info\n\n" +
            "**Total: 150+ detailed answers covering every feature!**\n\n" +
            "🎯 Try asking:\n" +
            "• 'How do I scan a coin?'\n" +
            "• 'What guides are available?'\n" +
            "• 'Tell me about rare coins'\n" +
            "• 'How to backup my data?'\n" +
            "• 'What is coin grading?'\n" +
            "• Or anything else about Sinsilyo!\n\n" +
            "I'm here to help you master coin collecting! 🪙✨"
}
