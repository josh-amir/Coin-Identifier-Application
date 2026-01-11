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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.edit
import androidx.navigation.NavHostController
import coil.compose.rememberAsyncImagePainter
import com.example.coinidentifier.BuildConfig
import com.example.coinidentifier.backend.auth.AuthState
import com.example.coinidentifier.backend.services.SupabaseManager
import com.example.coinidentifier.utils.HistoryManager
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

// Define a data class for profile
@Serializable
data class Profile(
    val id: String,
    val username: String? = null,
    val full_name: String? = null,
    val phone: String? = null,
    val location: String? = null,
    val bio: String? = null,
    val avatar_url: String? = null,
    val created_at: String? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    navController: NavHostController,
    onBack: () -> Unit,
    onGoToAuth: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Use centralized Supabase client
    val supabaseClient = SupabaseManager.client

    // Get current user from Supabase
    val authUser by AuthState.currentUser.collectAsState()
    val isSignedIn = authUser != null
    var isLoading by remember { mutableStateOf(true) }
    var userProfile by remember { mutableStateOf<Profile?>(null) }
    var loadError by remember { mutableStateOf<String?>(null) }

    // Form states
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }
    var profilePhotoUri by remember { mutableStateOf<String?>(null) }

    var isEditing by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showPhotoOptions by remember { mutableStateOf(false) }
    var isUploadingPhoto by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    var tempCameraUri by remember { mutableStateOf<Uri?>(null) }

    // Load user profile from Supabase
    LaunchedEffect(authUser) {
        isLoading = true
        loadError = null

        if (authUser == null) {
            // Guest mode
            userProfile = null
            fullName = "Guest User"
            email = "guest@example.com"
            phoneNumber = "Not provided"
            location = "Not provided"
            bio = "Coin collector and enthusiast."
            profilePhotoUri = null
            isLoading = false
            return@LaunchedEffect
        }

        try {
            // Fetch profile from Supabase
            val profile = supabaseClient.postgrest
                .from("profiles")
                .select(columns = Columns.list("*")) {
                    filter { eq("id", authUser!!.id) }
                }
                .decodeSingleOrNull<Profile>()

            if (profile != null) {
                userProfile = profile
                // Populate form fields
                fullName = profile.full_name ?: ""
                email = authUser?.email ?: ""
                phoneNumber = profile.phone ?: ""
                location = profile.location ?: ""
                bio = profile.bio ?: ""
                profilePhotoUri = profile.avatar_url
            } else {
                // Profile doesn't exist yet, create it
                // Use a map instead of the data class to let Supabase handle created_at
                val newProfileData = mapOf(
                    "id" to authUser!!.id,
                    "username" to authUser?.email?.substringBefore("@"),
                    "full_name" to "",
                    "phone" to "",
                    "location" to "",
                    "bio" to ""
                    // Don't include created_at or avatar_url - let database defaults handle them
                )

                supabaseClient.postgrest
                    .from("profiles")
                    .insert(newProfileData)

                // Fetch the newly created profile to get the created_at value
                val createdProfile = supabaseClient.postgrest
                    .from("profiles")
                    .select(columns = Columns.list("*")) {
                        filter { eq("id", authUser!!.id) }
                    }
                    .decodeSingleOrNull<Profile>()

                userProfile = createdProfile
                email = authUser?.email ?: ""
            }
        } catch (e: Exception) {
            loadError = e.message
            Toast.makeText(
                context,
                "Failed to load profile: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        } finally {
            isLoading = false
        }
    }

    // Gallery picker
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            scope.launch {
                isUploadingPhoto = true
                try {
                    authUser?.let { user ->
                        // Read the image bytes from URI
                        val inputStream = context.contentResolver.openInputStream(it)
                        val bytes = inputStream?.readBytes()
                        inputStream?.close()

                        if (bytes != null) {
                            // Upload to Supabase Storage
                            val fileName = "avatars/${user.id}/avatar_${System.currentTimeMillis()}.jpg"

                            SupabaseManager.storage
                                .from(BuildConfig.SUPABASE_BUCKET_NAME)
                                .upload(fileName, bytes)

                            // Get the public URL
                            val publicUrl = SupabaseManager.storage
                                .from(BuildConfig.SUPABASE_BUCKET_NAME)
                                .publicUrl(fileName)

                            // Update profile with the public URL
                            SupabaseManager.postgrest
                                .from("profiles")
                                .update(
                                    mapOf("avatar_url" to publicUrl)
                                ) {
                                    filter { eq("id", user.id) }
                                }

                            profilePhotoUri = publicUrl
                            Toast.makeText(
                                context,
                                "Photo updated successfully!",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                } catch (e: Exception) {
                    Toast.makeText(
                        context,
                        "Failed to save photo: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                } finally {
                    isUploadingPhoto = false
                }
            }
        }
    }

    // Camera picker
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && tempCameraUri != null) {
            scope.launch {
                isUploadingPhoto = true
                try {
                    authUser?.let { user ->
                        // Read the image bytes from URI
                        val inputStream = context.contentResolver.openInputStream(tempCameraUri!!)
                        val bytes = inputStream?.readBytes()
                        inputStream?.close()

                        if (bytes != null) {
                            // Upload to Supabase Storage
                            val fileName = "avatars/${user.id}/avatar_${System.currentTimeMillis()}.jpg"

                            SupabaseManager.storage
                                .from(BuildConfig.SUPABASE_BUCKET_NAME)
                                .upload(fileName, bytes)

                            // Get the public URL
                            val publicUrl = SupabaseManager.storage
                                .from(BuildConfig.SUPABASE_BUCKET_NAME)
                                .publicUrl(fileName)

                            // Update profile with the public URL
                            SupabaseManager.postgrest
                                .from("profiles")
                                .update(
                                    mapOf("avatar_url" to publicUrl)
                                ) {
                                    filter { eq("id", user.id) }
                                }

                            profilePhotoUri = publicUrl
                            Toast.makeText(
                                context,
                                "Photo captured successfully!",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                } catch (e: Exception) {
                    Toast.makeText(
                        context,
                        "Failed to save photo: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                } finally {
                    isUploadingPhoto = false
                }
            }
        }
    }
    // Save profile data to Supabase
    fun saveProfile() {
        scope.launch {
            isSaving = true
            try {
                authUser?.let { user ->
                    val updatedProfile = mapOf(
                        "full_name" to fullName,
                        "phone" to phoneNumber,
                        "location" to location,
                        "bio" to bio,
                        "avatar_url" to profilePhotoUri
                    )

                    supabaseClient.postgrest
                        .from("profiles")
                        .update(updatedProfile) {
                            filter { eq("id", user.id) }
                        }

                    // Update local userProfile state
                    userProfile = userProfile?.copy(
                        full_name = fullName,
                        phone = phoneNumber,
                        location = location,
                        bio = bio,
                        avatar_url = profilePhotoUri
                    )

                    Toast.makeText(
                        context,
                        "Profile updated successfully!",
                        Toast.LENGTH_SHORT
                    ).show()
                    isEditing = false
                }
            } catch (e: Exception) {
                Toast.makeText(
                    context,
                    "Failed to update profile: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            } finally {
                isSaving = false
            }
        }
    }

    // Show loading state
    if (isLoading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(cs.background),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator()
                Spacer(modifier = Modifier.height(16.dp))
                Text("Loading profile...", color = cs.onSurfaceVariant)
            }
        }
        return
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
                if (authUser != null) "Edit Profile" else "Profile",
                modifier = Modifier.align(Alignment.Center),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = cs.onSurface
            )
        }

        // NOT SIGNED IN BANNER
        if (authUser == null) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = cs.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Filled.Lock,
                        contentDescription = null,
                        tint = cs.primary,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Sign In Required",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = cs.onPrimaryContainer,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "You need to sign in to view and edit your profile.",
                        fontSize = 14.sp,
                        color = cs.onPrimaryContainer.copy(alpha = 0.8f),
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            AuthState.UserAuthState.clearSkippedLogin()

                            navController.navigate("auth") {
                                popUpTo("profile") { inclusive = false }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = cs.primary)
                    ) {
                        Icon(Icons.Filled.Login, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Sign In", fontWeight = FontWeight.Bold)
                    }
                }
            }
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
                        .background(if (authUser != null) cs.primary else cs.surfaceVariant)
                        .border(4.dp, cs.surface, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (profilePhotoUri != null) {
                        Image(
                            painter = rememberAsyncImagePainter(
                                model = Uri.parse(profilePhotoUri)
                            ),
                            contentDescription = "Profile Photo",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        if (authUser != null) {
                            Text(
                                text = fullName.firstOrNull()?.toString()?.uppercase() ?: "U",
                                fontSize = 48.sp,
                                fontWeight = FontWeight.Bold,
                                color = cs.onPrimary
                            )
                        } else {
                            Icon(
                                Icons.Filled.Person,
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                tint = cs.onSurfaceVariant
                            )
                        }
                    }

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

                if (authUser != null) {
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
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                fullName.ifEmpty { "User" },
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = cs.onSurface
            )

            Spacer(modifier = Modifier.height(4.dp))

            userProfile?.created_at?.let { createdAt ->
                val year = createdAt.take(4)
                Text(
                    "Collector since $year",
                    fontSize = 12.sp,
                    color = cs.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // FORM SECTION (only show if signed in)
            if (authUser != null) {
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
                            enabled = false,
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
                                // Reload saved values from profile
                                userProfile?.let { profile ->
                                    fullName = profile.full_name ?: ""
                                    phoneNumber = profile.phone ?: ""
                                    location = profile.location ?: ""
                                    bio = profile.bio ?: ""
                                }
                                Toast.makeText(
                                    context,
                                    "Changes discarded",
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            enabled = !isSaving
                        ) {
                            Text("Cancel", fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { saveProfile() },
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            enabled = !isSaving
                        ) {
                            if (isSaving) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = cs.onPrimary,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text("Save Changes", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                } else {
                    Button(
                        onClick = { isEditing = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Edit Profile", fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // SIGN OUT BUTTON
                OutlinedButton(
                    onClick = {
                        scope.launch {
                            try {
                                supabaseClient.auth.signOut()
                                AuthState.clearUser()
                                AuthState.UserAuthState.setSkippedLogin(true)
                                val prefs = context.getSharedPreferences("coin_app_prefs", Context.MODE_PRIVATE)
                                prefs.edit {
                                    putBoolean("is_logged_in", false)
                                    remove("user_email")
                                }
                                Toast.makeText(
                                    context,
                                    "Signed out successfully",
                                    Toast.LENGTH_SHORT
                                ).show()

                                onBack()
                            } catch (e: Exception) {
                                Toast.makeText(
                                    context,
                                    "Sign out failed: ${e.message}",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Filled.Logout, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Sign Out", fontWeight = FontWeight.Bold)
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
                            )
                        ) {
                            Icon(Icons.Filled.DeleteForever, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Delete Account", fontWeight = FontWeight.Bold)
                        }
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
                        scope.launch {
                            try {
                                authUser?.let { user ->
                                    supabaseClient.postgrest
                                        .from("profiles")
                                        .delete {
                                            filter { eq("id", user.id) }
                                        }

                                    Toast.makeText(
                                        context,
                                        "Account deleted successfully",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    onBack()
                                }
                            } catch (e: Exception) {
                                Toast.makeText(
                                    context,
                                    "Failed to delete account: ${e.message}",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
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
                scope.launch {
                    try {
                        authUser?.let { user ->
                            if (profilePhotoUri != null) {
                                try {
                                    // Extract filename from URL
                                    val fileName = profilePhotoUri!!.substringAfterLast("/")
                                    SupabaseManager.storage
                                        .from(BuildConfig.SUPABASE_BUCKET_NAME)
                                        .delete(fileName)
                                } catch (e: Exception) {
                                    // Ignore deletion errors
                                }
                            }
                            supabaseClient.postgrest
                                .from("profiles")
                                .update(mapOf("avatar_url" to null)) {
                                    filter { eq("id", user.id) }
                                }

                            profilePhotoUri = null
                            Toast.makeText(
                                context,
                                "Photo removed",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(
                            context,
                            "Failed to remove photo: ${e.message}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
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
            Column(modifier = Modifier.padding(20.dp)) {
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