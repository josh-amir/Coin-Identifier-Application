package com.example.coinidentifier

import android.app.Activity
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Paid
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    onOpenTeam: () -> Unit,
    onOpenProfile: () -> Unit,
    darkThemeEnabled: Boolean,
    onDarkThemeEnabledChange: (Boolean) -> Unit,
    currentCurrency: String = "PHP",
    onCurrencyChange: (String) -> Unit = {},
    onContactSupport: () -> Unit = {},
    onClearScanHistory: () -> Unit,  // For local storage
    onDeleteAllUserCaptures: (suspend () -> Unit)? = null,  // For remote (optional)
    userId: String? = null,  // For remote deletion
    accessToken: String? = null  // For remote deletion
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var displayCurrency by remember { mutableStateOf(currentCurrency) }
    var currentLanguage by remember { mutableStateOf("English") }
    var soundEnabled by remember { mutableStateOf(true) }

    var showCurrencyDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showClearHistoryDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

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
            fontSize = 28.sp,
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
            value = currentLanguage,
            onClick = { showLanguageDialog = true }
        )

        SettingsSwitchItem(
            icon = Icons.Outlined.VolumeUp,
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
            value = "CSV",
            onClick = { Toast.makeText(context, "Exporting...", Toast.LENGTH_LONG).show() }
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
                onCurrencyChange(currencyCode) // UPDATE THE PARENT STATE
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
                currentLanguage = selected
                showLanguageDialog = false

                val code = when (selected) {
                    "Filipino (Tagalog)" -> "tl"
                    "Cebuano" -> "ceb"
                    else -> "en"
                }

                LocaleHelper.setLocale(context, code)

                Toast.makeText(context, "Changing language to $selected...", Toast.LENGTH_SHORT).show()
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
            text = {
                Text(
                    if (userId != null)
                        "This will delete ALL your coin captures from the cloud and local storage."
                    else
                        "This will delete your local scan history.",
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        // Call the deletion function
                        scope.launch() {
                            if (userId != null && accessToken != null && onDeleteAllUserCaptures != null) {
                                // Delete from cloud
                                onDeleteAllUserCaptures.invoke()
                            }
                            // Always clear local storage
                            onClearScanHistory()
                        }
                        showClearHistoryDialog = false
                        Toast.makeText(context, "History cleared.", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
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
fun ProfileSection(onOpenProfile: () -> Unit) { // Add parameter
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable { onOpenProfile() } // Make it clickable
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(60.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            Text("C", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text("Coin Hunter", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Text("Edit Profile", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp)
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
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Text(title, color = MaterialTheme.colorScheme.onSurface, fontSize = 16.sp, modifier = Modifier.weight(1f))
        if (value != null) {
            Text(value, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp, modifier = Modifier.padding(end = 8.dp))
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(14.dp)
        )
    }
}

@Composable
fun SettingsSwitchItem(
    icon: ImageVector,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Text(title, color = MaterialTheme.colorScheme.onSurface, fontSize = 16.sp, modifier = Modifier.weight(1f))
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
