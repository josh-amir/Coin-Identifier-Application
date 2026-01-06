package com.example.coinidentifier.FrontEndUIUX.Screens.auth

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.coinidentifier.BuildConfig
import com.example.coinidentifier.CoinDarkOlive
import com.example.coinidentifier.CoinGold
import com.example.coinidentifier.CoinTextDark
import com.example.coinidentifier.FrontEndUIUX.Screens.home.SubtitleStyle
import com.example.coinidentifier.FrontEndUIUX.Screens.home.TitleStyle
import com.example.coinidentifier.ui.theme.Theme.CoinDarkOlive
import com.example.coinidentifier.ui.theme.Theme.CoinGold
import com.example.coinidentifier.ui.theme.Theme.CoinTextDark
import com.example.coinidentifier.HomeScreen.SubtitleStyle
import com.example.coinidentifier.HomeScreen.TitleStyle
import com.example.coinidentifier.data.AuthManager

// Ktor imports
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.okhttp.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.json

// Serialization imports
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// Coroutines imports
import kotlinx.coroutines.launch

object SupabaseAuthService {
    private val SUPABASE_URL = BuildConfig.SUPABASE_URL
    private val SUPABASE_KEY = BuildConfig.SUPABASE_ANON_KEY

    private val client = HttpClient(OkHttp) {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                prettyPrint = true
                isLenient = true
            })
        }
        engine {
            config {
                connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                readTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                writeTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
            }
        }
    }

    private fun headers() = headersOf(
        "apikey" to listOf(SUPABASE_KEY),
        "Authorization" to listOf("Bearer $SUPABASE_KEY"),
        "Content-Type" to listOf(ContentType.Application.Json.toString())
    )

    @Serializable
    data class SignUpRequest(val email: String, val password: String)

    @Serializable
    data class SignInRequest(val email: String, val password: String)

    @Serializable
    data class SessionUser(val id: String? = null, val email: String? = null)

    @Serializable
    data class SessionData(
        val access_token: String? = null,
        val refresh_token: String? = null,
        val user: SessionUser? = null
    )

    @Serializable
    data class AuthResponse(
        val data: SessionData? = null,
        val error: AuthError? = null
    )

    @Serializable
    data class AuthError(val message: String? = null, val status: Int? = null)

    suspend fun signUp(email: String, password: String): Result<SessionData> {
        return try {
            val resp: HttpResponse = client.post("$SUPABASE_URL/auth/v1/signup") {
                setBody(SignUpRequest(email, password))
                headers.appendAll(headers())
            }

            val body = resp.body<AuthResponse>()

            when {
                body.error?.message != null -> {
                    Result.failure(Exception(body.error.message))
                }
                body.data != null -> {
                    Result.success(body.data)
                }
                else -> {
                    // Email confirmation might be required
                    Result.success(SessionData(null, null, SessionUser(null, email)))
                }
            }
        } catch (e: Exception) {
            Result.failure(Exception("Sign up failed: ${e.message}"))
        }
    }

    suspend fun signIn(email: String, password: String): Result<SessionData> {
        return try {
            val resp: HttpResponse = client.post("$SUPABASE_URL/auth/v1/token?grant_type=password") {
                setBody(SignInRequest(email, password))
                headers.appendAll(headers())
            }

            val body = resp.body<AuthResponse>()

            if (body.error?.message != null) {
                Result.failure(Exception(body.error.message))
            } else if (body.data != null) {
                Result.success(body.data)
            } else {
                Result.failure(Exception("Sign in failed: No data returned"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Sign in failed: ${e.message}"))
        }
    }
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun AuthScreen(onLoginSuccess: () -> Unit, onSkip: () -> Unit, authManager: AuthManager) {
    var authMode by remember { mutableStateOf("menu") } // menu, login, signup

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
                    onSubmit = onLoginSuccess,
                    authManager = authManager
                )
                "signup" -> SignUpForm(
                    onBack = { authMode = "menu" },
                    onGoToLogin = { authMode = "login" },
                    onSubmit = onLoginSuccess,
                    authManager = authManager
                )
            }
        }
    }
}

// --- 1. MENU SCREEN ---
@Composable
fun AuthMenu(onLoginClick: () -> Unit, onSignUpClick: () -> Unit, onSkipClick: () -> Unit) {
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
            modifier = Modifier.clickable { onSkipClick() }.padding(8.dp)
        )
    }
}

// --- 2. LOGIN FORM ---
@Composable
fun LoginForm(
    onBack: () -> Unit,
    onGoToSignUp: () -> Unit,
    onSubmit: () -> Unit,
    authManager: AuthManager
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var passwordVisible by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    Column(horizontalAlignment = Alignment.Start) {
        IconButton(onClick = onBack, modifier = Modifier.offset(x = (-12).dp)) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color.Gray)
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text("Welcome Back,", style = TitleStyle.copy(color = Color.White, fontSize = 28.sp))
        Text("Sign in to access your vault.", style = SubtitleStyle.copy(color = Color.Gray))

        Spacer(modifier = Modifier.height(32.dp))

        DarkTextField(value = email, onValueChange = { email = it }, label = "Email", icon = Icons.Default.Email)
        Spacer(modifier = Modifier.height(16.dp))
        DarkTextField(
            value = password,
            onValueChange = { password = it },
            label = "Password",
            icon = Icons.Default.Lock,
            isPassword = true,
            passwordVisible = passwordVisible,
            onPasswordToggle = { passwordVisible = !passwordVisible }
        )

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
                loading = true
                errorMsg = null
                coroutineScope.launch {
                    val res = SupabaseAuthService.signIn(email.trim(), password)
                    loading = false
                    if (res.isSuccess) {
                        val userData = res.getOrNull()
                        val userId = userData?.user?.id ?: "user_${System.currentTimeMillis()}"

                        // Save to AuthManager
                        authManager.saveUserData(userId, email)

                        // Now navigate
                        onSubmit()
                    } else {
                        errorMsg = res.exceptionOrNull()?.message ?: "Sign in failed"
                    }
                }
            },
            enabled = !loading,
            colors = ButtonDefaults.buttonColors(containerColor = CoinGold),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = Color.Black,
                    strokeWidth = 2.dp
                )
            } else {
                Text("Sign In", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = CoinTextDark)
            }
        }

        if (errorMsg != null) {
            Text(
                errorMsg!!,
                color = Color.Red,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Social Login Divider
        SocialLoginDivider()

        Spacer(modifier = Modifier.height(24.dp))

        // Footer Switch
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            Text("Don't have an account? ", color = Color.Gray, fontSize = 14.sp)
            Text(
                "Sign Up",
                color = CoinGold,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                modifier = Modifier.clickable { onGoToSignUp() }
            )
        }
    }
}

// --- 3. SIGN UP FORM ---
@Composable
fun SignUpForm(
    onBack: () -> Unit,
    onGoToLogin: () -> Unit,
    onSubmit: () -> Unit,
    authManager: AuthManager
) {
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var agreed by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    val coroutineScope = rememberCoroutineScope()

    Column(horizontalAlignment = Alignment.Start) {
        IconButton(onClick = onBack, modifier = Modifier.offset(x = (-12).dp)) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color.Gray)
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text("Create Account", style = TitleStyle.copy(color = Color.White, fontSize = 28.sp))
        Text("Start your coin journey today.", style = SubtitleStyle.copy(color = Color.Gray))

        Spacer(modifier = Modifier.height(32.dp))

        DarkTextField(value = fullName, onValueChange = { fullName = it }, label = "Full Name", icon = Icons.Default.Person)
        Spacer(modifier = Modifier.height(16.dp))
        DarkTextField(value = email, onValueChange = { email = it }, label = "Email", icon = Icons.Default.Email)
        Spacer(modifier = Modifier.height(16.dp))
        DarkTextField(
            value = password,
            onValueChange = { password = it },
            label = "Password",
            icon = Icons.Default.Lock,
            isPassword = true,
            passwordVisible = passwordVisible,
            onPasswordToggle = { passwordVisible = !passwordVisible }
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

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                if (!agreed) {
                    errorMsg = "Please agree to the Terms & Privacy Policy"
                    return@Button
                }

                loading = true
                errorMsg = null
                coroutineScope.launch {
                    val res = SupabaseAuthService.signUp(email.trim(), password)
                    loading = false
                    if (res.isSuccess) {
                        val userData = res.getOrNull()
                        val userId = userData?.user?.id ?: "user_${System.currentTimeMillis()}"

                        // Save to AuthManager
                        authManager.saveUserData(userId, email)

                        // Now navigate
                        onSubmit()
                    } else {
                        errorMsg = res.exceptionOrNull()?.message ?: "Sign up failed"
                    }
                }
            },
            enabled = !loading && agreed,
            colors = ButtonDefaults.buttonColors(containerColor = CoinGold),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = Color.Black,
                    strokeWidth = 2.dp
                )
            } else {
                Text("Sign Up", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = CoinTextDark)
            }
        }

        if (errorMsg != null) {
            Text(
                errorMsg!!,
                color = Color.Red,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            Text("Already have an account? ", color = Color.Gray, fontSize = 14.sp)
            Text(
                "Log In",
                color = CoinGold,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                modifier = Modifier.clickable { onGoToLogin() }
            )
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
            {
                IconButton(onClick = onPasswordToggle) {
                    Icon(
                        if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        null,
                        tint = Color.Gray
                    )
                }
            }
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