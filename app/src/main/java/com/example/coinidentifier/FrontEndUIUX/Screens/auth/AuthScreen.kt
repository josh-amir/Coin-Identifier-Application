package com.example.coinidentifier

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.coinidentifier.data.AuthManager
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.okhttp.*
import io.ktor.client.plugins.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement

// ========== Supabase Auth Service ==========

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
        install(HttpTimeout) {
            requestTimeoutMillis = 30000
            connectTimeoutMillis = 30000
            socketTimeoutMillis = 30000
        }
    }

    @Serializable
    data class SignUpRequest(val email: String, val password: String)
    @Serializable
    data class SignInRequest(val email: String, val password: String)

    @Serializable
    data class AuthUser(
        val id: String,
        val email: String? = null,
        val aud: String? = null,
        val role: String? = null,
        val email_confirmed_at: String? = null,
        val phone: String? = null,
        val confirmed_at: String? = null,
        val last_sign_in_at: String? = null,
        val app_metadata: Map<String, JsonElement>? = null,
        val user_metadata: Map<String, JsonElement>? = null,
        val identities: List<JsonElement>? = null,
        val created_at: String? = null,
        val updated_at: String? = null
    )

    @Serializable
    data class AuthSession(
        val access_token: String? = null,
        val token_type: String? = null,
        val expires_in: Long? = null,
        val refresh_token: String? = null,
        val user: AuthUser? = null
    )

    @Serializable
    data class AuthError(
        val message: String? = null,
        val error: String? = null,
        val status: Int? = null
    )

    @Serializable
    data class AuthResponse(
        val access_token: String? = null,
        val token_type: String? = null,
        val expires_in: Long? = null,
        val refresh_token: String? = null,
        val user: AuthUser? = null,
        val error: String? = null,
        val message: String? = null
    )

    suspend fun signUp(email: String, password: String): Result<AuthUser> {
        return try {
            val response: HttpResponse = client.post("$SUPABASE_URL/auth/v1/signup") {
                contentType(ContentType.Application.Json)
                headers {
                    append("apikey", SUPABASE_KEY)
                    append("Authorization", "Bearer $SUPABASE_KEY")
                }
                setBody(SignUpRequest(email, password))
            }

            if (response.status.isSuccess()) {
                val authResponse = response.body<AuthResponse>()
                authResponse.user?.let { user ->
                    Result.success(user)
                } ?: run {
                    Result.success(AuthUser(id = "pending_${System.currentTimeMillis()}", email = email))
                }
            } else {
                val errorText = response.bodyAsText()
                Result.failure(Exception("Sign up failed: ${response.status} - $errorText"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Sign up failed: ${e.message}"))
        }
    }

    suspend fun signIn(email: String, password: String): Result<AuthUser> {
        return try {
            // Try the correct Supabase v1 signin endpoint with password grant
            val response: HttpResponse = client.post("$SUPABASE_URL/auth/v1/token?grant_type=password") {
                contentType(ContentType.Application.Json)
                headers {
                    append("apikey", SUPABASE_KEY)
                }
                setBody(mapOf(
                    "email" to email,
                    "password" to password
                ))
            }

            if (response.status.isSuccess()) {
                val authResponse = response.body<AuthResponse>()

                if (authResponse.user != null) {
                    Result.success(authResponse.user)
                } else if (authResponse.access_token != null) {
                    Result.success(AuthUser(
                        id = "user_${System.currentTimeMillis()}",
                        email = email
                    ))
                } else {
                    Result.failure(Exception("Sign in failed: No user data returned"))
                }
            } else {
                val errorText = response.bodyAsText()
                try {
                    val errorResponse = response.body<AuthError>()
                    val errorMsg = errorResponse.message ?: errorResponse.error ?: errorText
                    Result.failure(Exception("$errorMsg"))
                } catch (e: Exception) {
                    Result.failure(Exception("Sign in failed: $errorText"))
                }
            }
        } catch (e: Exception) {
            Result.failure(Exception("Sign in failed: ${e.message}"))
        }
    }
}

// ========== Auth Screen Composable ==========

@Composable
fun AuthScreen(
    onLoginSuccess: () -> Unit,
    onSkip: () -> Unit,
    authManager: AuthManager
) {
    var isLogin by remember { mutableStateOf(true) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = if (isLogin) "Welcome Back" else "Create Account",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (isLogin) "Sign in to continue" else "Sign up to get started",
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )

            Spacer(modifier = Modifier.height(32.dp))

            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                    errorMessage = null
                },
                label = { Text("Email") },
                leadingIcon = {
                    Icon(Icons.Filled.Email, contentDescription = "Email")
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading,
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    errorMessage = null
                },
                label = { Text("Password") },
                leadingIcon = {
                    Icon(Icons.Filled.Lock, contentDescription = "Password")
                },
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                            contentDescription = if (passwordVisible) "Hide password" else "Show password"
                        )
                    }
                },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading,
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            if (!isLogin) {
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = {
                        confirmPassword = it
                        errorMessage = null
                    },
                    label = { Text("Confirm Password") },
                    leadingIcon = {
                        Icon(Icons.Filled.Lock, contentDescription = "Confirm Password")
                    },
                    trailingIcon = {
                        IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                            Icon(
                                if (confirmPasswordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                contentDescription = if (confirmPasswordVisible) "Hide password" else "Show password"
                            )
                        }
                    },
                    visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading,
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
            }

            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (email.isBlank() || password.isBlank()) {
                        errorMessage = "Please fill in all fields"
                        return@Button
                    }

                    if (!isLogin && password != confirmPassword) {
                        errorMessage = "Passwords do not match"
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
                            val result = if (isLogin) {
                                SupabaseAuthService.signIn(email, password)
                            } else {
                                SupabaseAuthService.signUp(email, password)
                            }

                            result.fold(
                                onSuccess = { user ->
                                    // Save user to local storage
                                    authManager.setLoggedIn(true)
                                    // If AuthManager has a saveUser method, uncomment:
                                    // authManager.saveUser(user.id, user.email ?: email)
                                    onLoginSuccess()
                                },
                                onFailure = { error ->
                                    errorMessage = error.message ?: "Authentication failed"
                                    isLoading = false
                                }
                            )
                        } catch (e: Exception) {
                            errorMessage = e.message ?: "An error occurred"
                            isLoading = false
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = !isLoading,
                shape = RoundedCornerShape(12.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(
                        text = if (isLogin) "Sign In" else "Sign Up",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            TextButton(
                onClick = {
                    isLogin = !isLogin
                    errorMessage = null
                    confirmPassword = ""
                },
                enabled = !isLoading
            ) {
                Text(
                    text = if (isLogin)
                        "Don't have an account? Sign Up"
                    else
                        "Already have an account? Sign In",
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            TextButton(
                onClick = onSkip,
                enabled = !isLoading
            ) {
                Text(
                    text = "Skip for now",
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
            }
        }
    }
}