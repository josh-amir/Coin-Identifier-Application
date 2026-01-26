package com.example.coinidentifier.FrontEndUIUX.Screens.auth
//AuthScreen.kt


import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Circle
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.coinidentifier.FrontEndUIUX.Theme.CoinDarkOlive
import com.example.coinidentifier.FrontEndUIUX.Theme.CoinGold
import com.example.coinidentifier.FrontEndUIUX.Theme.CoinTextDark
import com.example.coinidentifier.FrontEndUIUX.Screens.home.SubtitleStyle
import com.example.coinidentifier.FrontEndUIUX.Screens.home.TitleStyle
import com.example.coinidentifier.backend.auth.AuthState
import com.example.coinidentifier.backend.services.HistorySyncService
import com.example.coinidentifier.backend.services.SupabaseAuthService
import kotlinx.coroutines.launch
import com.example.coinidentifier.backend.services.AuthManager
import com.example.coinidentifier.backend.services.SupabaseManager
import com.example.coinidentifier.utils.HistoryManager

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun AuthScreen(
    navController: NavController,
    onLoginSuccess: () -> Unit,
    onSkip: () -> Unit
) {
    var authMode by remember { mutableStateOf("menu") } // menu, login, signup



    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Authentication", fontSize = 28.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = {
            // After auth success, go back to Settings or Home
            navController.popBackStack()
        }) {
            Text("Sign In")
        }
    }
    // Background Gradient (Subtle vertical fade)
    val bgGradient = Brush.verticalGradient(
        colors = listOf(Color(0xFF2C302E), CoinDarkOlive)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgGradient)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // ANIMATED TRANSITION
        AnimatedContent(
            targetState = authMode,
            transitionSpec = {
                if (targetState != "menu" && initialState == "menu") {
                    slideInHorizontally { width -> width } + fadeIn() togetherWith
                            slideOutHorizontally { width -> -width } + fadeOut()
                } else if (targetState == "menu") {
                    slideInHorizontally { width -> -width } + fadeIn() togetherWith
                            slideOutHorizontally { width -> width } + fadeOut()
                } else {
                    // Switching between Login <-> Signup
                    fadeIn() togetherWith fadeOut()
                }
            },
            label = "auth_transition"
        ) { mode ->
            when (mode) {
                "menu" -> AuthMenu(
                    onLoginClick = { authMode = "login" },
                    onSignUpClick = { authMode = "signup" },
                    onSkipClick = onSkip
                )
                "login" -> LoginForm(
                    onBack = { authMode = "menu" },
                    onGoToSignUp = { authMode = "signup" },
                    onSubmit = onLoginSuccess
                )
                "signup" -> SignUpForm(
                    onBack = { authMode = "menu" },
                    onGoToLogin = { authMode = "login" },
                    onSubmit = onLoginSuccess
                )
            }
        }
    }
}

// --- 1. MENU SCREEN ---
@Composable
fun AuthMenu(onLoginClick: () -> Unit, onSignUpClick: () -> Unit, onSkipClick: () -> Unit) {
    val context = LocalContext.current
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Spacer(modifier = Modifier.height(60.dp))

        // GLOWING LOGO
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(140.dp)
                    .clip(CircleShape)
                    .background(CoinGold.copy(alpha = 0.2f)) // Glow effect
            )
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .shadow(20.dp, CircleShape, spotColor = CoinGold)
                    .clip(CircleShape)
                    .background(CoinGold),
                contentAlignment = Alignment.Center
            ) {
                Text("₱", fontSize = 70.sp, fontWeight = FontWeight.Bold, color = Color(0xFF705000))
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        Text("Sinsilyo", style = TitleStyle.copy(color = Color.White, fontSize = 32.sp, letterSpacing = 2.sp))
        Text(
            "Identify. Collect. Learn.",
            style = SubtitleStyle.copy(color = CoinGold, fontWeight = FontWeight.SemiBold)
        )

        Spacer(modifier = Modifier.height(80.dp))

        // BIG BUTTONS
        Button(
            onClick = onLoginClick,
            colors = ButtonDefaults.buttonColors(containerColor = CoinGold),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().height(60.dp)
        ) {
            Text("Log In", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = CoinTextDark)
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = onSignUpClick,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().height(60.dp)
        ) {
            Text("Create Account", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Skip for now",
            color = Color.Gray,
            fontSize = 14.sp,
            modifier = Modifier.clickable {

                AuthState.UserAuthState.hasSkippedLogin.value = true
                // ✅ Trigger UI list clear
                //AuthState.onClearHistoryList?.invoke()

                onSkipClick()
            }.padding(8.dp)

        )
    }
}

// --- 2. LOGIN FORM ---
@Composable
fun LoginForm(onBack: () -> Unit, onGoToSignUp: () -> Unit, onSubmit: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    Column(horizontalAlignment = Alignment.Start) {
        IconButton(onClick = onBack, modifier = Modifier.offset(x = (-12).dp)) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color.Gray)
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text("Welcome Back,", style = TitleStyle.copy(color = Color.White, fontSize = 28.sp))
        Text("Sign in to access your vault.", style = SubtitleStyle.copy(color = Color.Gray))

        Spacer(modifier = Modifier.height(32.dp))

        DarkTextField(value = email, onValueChange = { email = it; errorMessage = null }, label = "Email", icon = Icons.Default.Email)
        Spacer(modifier = Modifier.height(16.dp))
        DarkTextField(
            value = password, onValueChange = { password = it; errorMessage = null }, label = "Password", icon = Icons.Default.Lock,
            isPassword = true, passwordVisible = passwordVisible, onPasswordToggle = { passwordVisible = !passwordVisible }
        )

        // Error Message
        if (errorMessage != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(errorMessage!!, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
        }

        // Forgot Password Link
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
            Text(
                "Forgot Password?",
                color = CoinGold,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp).clickable { }
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                if (email.isBlank() || password.isBlank()) {
                    errorMessage = "Please fill in all fields"
                    return@Button
                }

                isLoading = true
                errorMessage = null

                scope.launch {
                    try {
                        val result = SupabaseAuthService.signIn(email, password)
                        result.fold(
                            onSuccess = { user ->
                                // ✅ GET REAL SESSION FIRST
                                val session = SupabaseManager.auth.currentSessionOrNull()
                                if (session == null) {
                                    errorMessage = "Failed to get session"
                                    isLoading = false
                                    return@fold
                                }

                                Log.d("Auth", "✅ Session obtained:")
                                Log.d("Auth", "  Access Token: ${session.accessToken.take(50)}...")
                                Log.d("Auth", "  Refresh Token: ${session.refreshToken?.take(50)}...")

                                // Update preferences
                                val prefs = context.getSharedPreferences("coin_app_prefs", Context.MODE_PRIVATE)
                                prefs.edit().apply {
                                    putBoolean("is_logged_in", true)
                                    putString("user_email", user.email)
                                    putBoolean("has_skipped_login", false)
                                    apply()
                                }

                                // Update AuthState
                                AuthState.setUser(user)
                                AuthState.UserAuthState.hasSkippedLogin.value = false

                                // ✅ SAVE REAL TOKENS (not fake ones)
                                val authManager = AuthManager(context)
                                authManager.saveSession(
                                    userId = user.id,
                                    email = user.email,
                                    accessToken = session.accessToken,      // ✅ Real token
                                    refreshToken = session.refreshToken     // ✅ Real refresh token
                                )

                                Log.d("Auth", "✅ Session saved with real tokens")

                                // ✅ Sync from cloud
                                try {
                                    val syncService = HistorySyncService(context)
                                    syncService.syncFromCloud().fold(
                                        onSuccess = { count ->
                                            Log.d("Auth", "✅ Synced $count captures from cloud")
                                            AuthState.onHistorySynced?.invoke()
                                            Toast.makeText(
                                                context.applicationContext,
                                                "Welcome back! Synced $count items from cloud",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        },
                                        onFailure = { error ->
                                            Log.e("Auth", "⚠️ Sync failed: ${error.message}")
                                            Toast.makeText(
                                                context.applicationContext,
                                                "Welcome back, ${user.email ?: "User"}!",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    )
                                } catch (e: Exception) {
                                    Log.e("Auth", "⚠️ Sync error: ${e.message}")
                                    Toast.makeText(
                                        context.applicationContext,
                                        "Welcome back, ${user.email ?: "User"}!",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }

                                isLoading = false
                                onSubmit()
                            },
                            onFailure = { error ->
                                errorMessage = error.message ?: "Login failed"
                                isLoading = false
                            }
                        )

                    } catch (e: Exception) {
                        errorMessage = e.message ?: "An error occurred"
                        isLoading = false
                    }
                }
            },
            enabled = !isLoading,
            colors = ButtonDefaults.buttonColors(containerColor = CoinGold),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), color = CoinTextDark)
            } else {
                Text("Sign In", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = CoinTextDark)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Social Login Divider
        SocialLoginDivider()

        Spacer(modifier = Modifier.height(24.dp))

        // Footer Switch
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            Text("Don't have an account? ", color = Color.Gray, fontSize = 14.sp)
            Text("Sign Up", color = CoinGold, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.clickable { onGoToSignUp() })
        }
    }
}

// --- 3. SIGN UP FORM ---
@Composable
fun SignUpForm(onBack: () -> Unit, onGoToLogin: () -> Unit, onSubmit: () -> Unit) {
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var agreed by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    Column(horizontalAlignment = Alignment.Start) {
        IconButton(onClick = onBack, modifier = Modifier.offset(x = (-12).dp)) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color.Gray)
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text("Create Account", style = TitleStyle.copy(color = Color.White, fontSize = 28.sp))
        Text("Start your coin journey today.", style = SubtitleStyle.copy(color = Color.Gray))

        Spacer(modifier = Modifier.height(32.dp))

        DarkTextField(value = fullName, onValueChange = { fullName = it; errorMessage = null }, label = "Full Name", icon = Icons.Default.Person)
        Spacer(modifier = Modifier.height(16.dp))
        DarkTextField(value = email, onValueChange = { email = it; errorMessage = null }, label = "Email", icon = Icons.Default.Email)
        Spacer(modifier = Modifier.height(16.dp))
        DarkTextField(
            value = password, onValueChange = { password = it; errorMessage = null }, label = "Password", icon = Icons.Default.Lock,
            isPassword = true, passwordVisible = passwordVisible, onPasswordToggle = { passwordVisible = !passwordVisible }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Terms Checkbox
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.clickable { agreed = !agreed }
        ) {
            Icon(
                imageVector = if (agreed) Icons.Outlined.CheckCircle else Icons.Outlined.Circle,
                contentDescription = null,
                tint = if (agreed) CoinGold else Color.Gray,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("I agree to the Terms & Privacy Policy", color = Color.Gray, fontSize = 12.sp)
        }

        // Error Message
        if (errorMessage != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(errorMessage!!, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                if (fullName.isBlank() || email.isBlank() || password.isBlank()) {
                    errorMessage = "Please fill in all fields"
                    return@Button
                }

                if (!agreed) {
                    errorMessage = "Please agree to the Terms & Privacy Policy"
                    return@Button
                }

                if (password.length < 6) {
                    errorMessage = "Password must be at least 6 characters"
                    return@Button
                }

                isLoading = true
                errorMessage = null

                scope.launch {
                    try {
                        val result = SupabaseAuthService.signUp(email, password)
                        result.fold(
                            onSuccess = { user ->

                                val session = SupabaseManager.auth.currentSessionOrNull()
                                if (session == null) {
                                    errorMessage = "Failed to get session"
                                    isLoading = false
                                    return@fold
                                }
                                Log.d("Auth", "✅ Session obtained:")
                                Log.d("Auth", "  Access Token: ${session.accessToken.take(50)}...")
                                Log.d("Auth", "  Refresh Token: ${session.refreshToken?.take(50)}...")

                                // Update sign-in state in SharedPreferences
                                val prefs = context.getSharedPreferences("coin_app_prefs", Context.MODE_PRIVATE)
                                prefs.edit().apply {
                                    putBoolean("is_logged_in", true)
                                    putString("user_email", user.email)
                                    putString("user_full_name", fullName)
                                    putBoolean("has_skipped_login", false)
                                    apply()
                                }

                                // Update AuthState (this will automatically set isLoggedIn = true)
                                AuthState.setUser(user)
                                AuthState.UserAuthState.hasSkippedLogin.value = false

                                // ✅ SAVE REAL TOKENS from Supabase session
                                val authManager = AuthManager(context)
                                authManager.saveSession(
                                    userId = user.id,
                                    email = user.email,
                                    accessToken = session.accessToken,  // ✅ Real token
                                    refreshToken = session.refreshToken  // ✅ Real refresh token
                                )

                                Log.d("Auth", "✅ Session saved to AuthManager")


                                // ✅ SYNC FROM CLOUD
                                try {
                                    val syncService = HistorySyncService(context)
                                    syncService.syncFromCloud().fold(
                                        onSuccess = { count ->
                                            Log.d("Auth", "✅ Synced $count captures from cloud")

                                            // Trigger UI refresh
                                            AuthState.onHistorySynced?.invoke()

                                            Toast.makeText(
                                                context.applicationContext,
                                                "Welcome back! Synced $count items from cloud",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        },
                                        onFailure = { error ->
                                            Log.e("Auth", "⚠️ Sync failed: ${error.message}")
                                            Toast.makeText(
                                                context.applicationContext,
                                                "Welcome back, ${user.email ?: "User"}!",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    )
                                } catch (e: Exception) {
                                    Log.e("Auth", "⚠️ Sync error: ${e.message}")
                                    Toast.makeText(
                                        context.applicationContext,
                                        "Welcome back, ${user.email ?: "User"}!",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }

                                isLoading = false
                                onSubmit()
                            },
                            onFailure = { error ->
                                errorMessage = error.message ?: "Login failed"
                                isLoading = false
                            }
                        )
                    } catch (e: Exception) {
                        errorMessage = e.message ?: "An error occurred"
                        isLoading = false
                    }
                }
            },
            enabled = !isLoading,
            colors = ButtonDefaults.buttonColors(containerColor = CoinGold),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), color = CoinTextDark)
            } else {
                Text("Sign In", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = CoinTextDark)
            }
        }
        Spacer(modifier = Modifier.height(24.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            Text("Already have an account? ", color = Color.Gray, fontSize = 14.sp)
            Text("Log In", color = CoinGold, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.clickable { onGoToLogin() })
        }
    }
}

// --- HELPER COMPONENTS ---

@Composable
fun SocialLoginDivider() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(modifier = Modifier.weight(1f), color = Color.Gray.copy(alpha = 0.3f))
            Text("  Or continue with  ", color = Color.Gray, fontSize = 12.sp)
            HorizontalDivider(modifier = Modifier.weight(1f), color = Color.Gray.copy(alpha = 0.3f))
        }
        Spacer(modifier = Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            // Placeholder Social Buttons
            SocialButton(label = "G", color = Color.White, textColor = Color.Black) // Google
            SocialButton(label = "f", color = Color(0xFF1877F2), textColor = Color.White) // Facebook
        }
    }
}

@Composable
fun SocialButton(label: String, color: Color, textColor: Color) {
    Box(
        modifier = Modifier
            .size(50.dp)
            .clip(CircleShape)
            .background(color)
            .clickable { },
        contentAlignment = Alignment.Center
    ) {
        Text(label, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = textColor)
    }
}

@Composable
fun DarkTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onPasswordToggle: (() -> Unit)? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, color = Color.Gray) },
        leadingIcon = { Icon(icon, null, tint = CoinGold) },
        trailingIcon = if (isPassword && onPasswordToggle != null) {
            { IconButton(onClick = onPasswordToggle) { Icon(if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff, null, tint = Color.Gray) } }
        } else null,
        visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = if (isPassword) KeyboardOptions(keyboardType = KeyboardType.Password) else KeyboardOptions.Default,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = CoinGold,
            unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            cursorColor = CoinGold
        ),
        singleLine = true
    )
}