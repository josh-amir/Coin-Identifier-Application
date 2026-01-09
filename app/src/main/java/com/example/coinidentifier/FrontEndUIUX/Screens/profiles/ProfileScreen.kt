package com.example.coinidentifier.FrontEndUIUX.Screens.profile

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.rememberAsyncImagePainter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(onBack: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("user_profile", Context.MODE_PRIVATE)

    // Load saved data or use defaults
    var fullName by remember { mutableStateOf(prefs.getString("full_name", "Coin Hunter") ?: "Coin Hunter") }
    var email by remember { mutableStateOf(prefs.getString("email", "hunter@sinsilyo.ph") ?: "hunter@sinsilyo.ph") }
    var phoneNumber by remember { mutableStateOf(prefs.getString("phone_number", "+63 912 345 6789") ?: "+63 912 345 6789") }
    var location by remember { mutableStateOf(prefs.getString("location", "Manila, Philippines") ?: "Manila, Philippines") }
    var bio by remember { mutableStateOf(prefs.getString("bio", "Passionate coin collector and history enthusiast.") ?: "Passionate coin collector and history enthusiast.") }
    var profilePhotoUri by remember { mutableStateOf<String?>(prefs.getString("profile_photo_uri", null)) }

    var isEditing by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showPhotoOptions by remember { mutableStateOf(false) }
    var isUploadingPhoto by remember { mutableStateOf(false) }
    var tempCameraUri by remember { mutableStateOf<Uri?>(null) }

    // Gallery picker
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            isUploadingPhoto = true
            profilePhotoUri = it.toString()
            prefs.edit().putString("profile_photo_uri", it.toString()).apply()
            isUploadingPhoto = false
            Toast.makeText(context, "Photo updated successfully!", Toast.LENGTH_SHORT).show()
        }
    }

    // Camera picker
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && tempCameraUri != null) {
            isUploadingPhoto = true
            profilePhotoUri = tempCameraUri.toString()
            prefs.edit().putString("profile_photo_uri", tempCameraUri.toString()).apply()
            isUploadingPhoto = false
            Toast.makeText(context, "Photo captured successfully!", Toast.LENGTH_SHORT).show()
        }
    }

    // Save profile data to SharedPreferences
    fun saveProfile() {
        prefs.edit().apply {
            putString("full_name", fullName)
            putString("email", email)
            putString("phone_number", phoneNumber)
            putString("location", location)
            putString("bio", bio)
            apply()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(cs.background)
            .verticalScroll(rememberScrollState())
    ) {
        // TOP BAR
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(cs.surface)
                .padding(16.dp)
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
                "Edit Profile",
                modifier = Modifier.align(Alignment.Center),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = cs.onSurface
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            // PROFILE PICTURE SECTION
            Box(contentAlignment = Alignment.BottomEnd) {
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                        .background(cs.primary)
                        .border(4.dp, cs.surface, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (profilePhotoUri != null) {
                        // Display uploaded photo
                        Image(
                            painter = rememberAsyncImagePainter(
                                model = Uri.parse(profilePhotoUri)
                            ),
                            contentDescription = "Profile Photo",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        // Display initials
                        Text(
                            text = fullName.firstOrNull()?.toString()?.uppercase() ?: "C",
                            fontSize = 48.sp,
                            fontWeight = FontWeight.Bold,
                            color = cs.onPrimary
                        )
                    }

                    // Upload overlay
                    if (isUploadingPhoto) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(cs.surface.copy(alpha = 0.7f)),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(32.dp),
                                color = cs.primary
                            )
                        }
                    }
                }

                // Camera Icon button
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(cs.primary)
                        .clickable { showPhotoOptions = true },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.CameraAlt,
                        contentDescription = "Change Photo",
                        tint = cs.onPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Collector since 2024",
                fontSize = 12.sp,
                color = cs.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(32.dp))

            // FORM SECTION
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = cs.surface)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    ProfileTextField(
                        label = "Full Name",
                        value = fullName,
                        onValueChange = { fullName = it },
                        icon = Icons.Filled.Person,
                        enabled = isEditing
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    ProfileTextField(
                        label = "Email",
                        value = email,
                        onValueChange = { email = it },
                        icon = Icons.Filled.Email,
                        enabled = isEditing,
                        keyboardType = KeyboardType.Email
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    ProfileTextField(
                        label = "Phone Number",
                        value = phoneNumber,
                        onValueChange = { phoneNumber = it },
                        icon = Icons.Filled.Phone,
                        enabled = isEditing,
                        keyboardType = KeyboardType.Phone
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    ProfileTextField(
                        label = "Location",
                        value = location,
                        onValueChange = { location = it },
                        icon = Icons.Filled.LocationOn,
                        enabled = isEditing
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    ProfileTextField(
                        label = "Bio",
                        value = bio,
                        onValueChange = { bio = it },
                        icon = Icons.Filled.Info,
                        enabled = isEditing,
                        maxLines = 3
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // ACTION BUTTONS
            if (isEditing) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            isEditing = false
                            // Reload saved values
                            fullName = prefs.getString("full_name", "Coin Hunter") ?: "Coin Hunter"
                            email = prefs.getString("email", "hunter@sinsilyo.ph") ?: "hunter@sinsilyo.ph"
                            phoneNumber = prefs.getString("phone_number", "+63 912 345 6789") ?: "+63 912 345 6789"
                            location = prefs.getString("location", "Manila, Philippines") ?: "Manila, Philippines"
                            bio = prefs.getString("bio", "Passionate coin collector and history enthusiast.") ?: "Passionate coin collector and history enthusiast."
                            Toast.makeText(context, "Changes discarded", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = cs.onSurface
                        )
                    ) {
                        Text("Cancel", fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            isEditing = false
                            saveProfile()
                            Toast.makeText(context, "Profile updated successfully!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = cs.primary)
                    ) {
                        Text("Save Changes", fontWeight = FontWeight.Bold, color = cs.onPrimary)
                    }
                }
            } else {
                Button(
                    onClick = { isEditing = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = cs.primary)
                ) {
                    Icon(Icons.Filled.Edit, contentDescription = null, tint = cs.onPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Edit Profile", fontWeight = FontWeight.Bold, color = cs.onPrimary)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // DANGER ZONE
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = cs.errorContainer.copy(alpha = 0.15f)
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Danger Zone",
                        color = cs.error,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Once you delete your account, there is no going back. Please be certain.",
                        color = cs.onSurfaceVariant,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = { showDeleteDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = cs.error
                        ),
                        border = ButtonDefaults.outlinedButtonBorder.copy(width = 1.dp)
                    ) {
                        Icon(Icons.Filled.DeleteForever, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Delete Account", fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(80.dp))
        }
    }

    // DELETE CONFIRMATION DIALOG
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = cs.surface,
            title = {
                Text("Delete Account?", color = cs.error, fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    "This action cannot be undone. All your coins, collections, and data will be permanently deleted.",
                    color = cs.onSurface,
                    lineHeight = 20.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        prefs.edit().clear().apply()
                        Toast.makeText(context, "Account data cleared", Toast.LENGTH_SHORT).show()
                        onBack()
                    }
                ) {
                    Text("Delete", color = cs.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel", color = cs.onSurfaceVariant)
                }
            }
        )
    }

    // PHOTO OPTIONS DIALOG
    if (showPhotoOptions) {
        PhotoOptionsDialog(
            onDismiss = { showPhotoOptions = false },
            onTakePhoto = {
                showPhotoOptions = false
                val photoFile = java.io.File(
                    context.cacheDir,
                    "profile_${System.currentTimeMillis()}.jpg"
                )
                val uri = androidx.core.content.FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    photoFile
                )
                tempCameraUri = uri
                cameraLauncher.launch(uri)
            },
            onChooseGallery = {
                showPhotoOptions = false
                galleryLauncher.launch("image/*")
            },
            onRemovePhoto = {
                showPhotoOptions = false
                profilePhotoUri = null
                prefs.edit().remove("profile_photo_uri").apply()
                Toast.makeText(context, "Photo removed", Toast.LENGTH_SHORT).show()
            },
            hasPhoto = profilePhotoUri != null
        )
    }
}

@Composable
private fun PhotoOptionsDialog(
    onDismiss: () -> Unit,
    onTakePhoto: () -> Unit,
    onChooseGallery: () -> Unit,
    onRemovePhoto: () -> Unit,
    hasPhoto: Boolean
) {
    val cs = MaterialTheme.colorScheme

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = cs.surface)
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    "Profile Photo",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = cs.onSurface
                )

                Spacer(modifier = Modifier.height(20.dp))

                PhotoOptionItem(
                    icon = Icons.Filled.CameraAlt,
                    text = "Take Photo",
                    onClick = onTakePhoto
                )

                Spacer(modifier = Modifier.height(12.dp))

                PhotoOptionItem(
                    icon = Icons.Filled.PhotoLibrary,
                    text = "Choose from Gallery",
                    onClick = onChooseGallery
                )

                if (hasPhoto) {
                    Spacer(modifier = Modifier.height(12.dp))

                    PhotoOptionItem(
                        icon = Icons.Filled.Delete,
                        text = "Remove Photo",
                        onClick = onRemovePhoto,
                        isDestructive = true
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Cancel", color = cs.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun PhotoOptionItem(
    icon: ImageVector,
    text: String,
    onClick: () -> Unit,
    isDestructive: Boolean = false
) {
    val cs = MaterialTheme.colorScheme
    val color = if (isDestructive) cs.error else cs.primary

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.1f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = text,
                tint = color,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = text,
                color = cs.onSurface,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun ProfileTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    icon: ImageVector,
    enabled: Boolean,
    keyboardType: KeyboardType = KeyboardType.Text,
    maxLines: Int = 1
) {
    val cs = MaterialTheme.colorScheme

    Column {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = cs.primary
        )
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            leadingIcon = {
                Icon(icon, contentDescription = null, tint = cs.primary)
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = cs.primary,
                unfocusedBorderColor = cs.outline.copy(alpha = 0.35f),
                disabledBorderColor = cs.outline.copy(alpha = 0.2f),
                focusedTextColor = cs.onSurface,
                unfocusedTextColor = cs.onSurface,
                disabledTextColor = cs.onSurfaceVariant,
                cursorColor = cs.primary
            ),
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            maxLines = maxLines
        )
    }
}
