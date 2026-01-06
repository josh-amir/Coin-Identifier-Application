package com.example.coinidentifier

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.okhttp.*
import io.ktor.client.plugins.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import com.example.coinidentifier.data.AuthManager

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

    /**
     * Sign up a new user
     */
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
                    // Email confirmation required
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

    /**
     * Sign in existing user - UPDATED for Supabase v2
     */
    suspend fun signIn(email: String, password: String): Result<AuthUser> {
        return try {
            val response: HttpResponse = client.post("$SUPABASE_URL/auth/v1/token?grant_type=password") {
                contentType(ContentType.Application.Json)
                headers {
                    append("apikey", SUPABASE_KEY)
                    append("Authorization", "Bearer $SUPABASE_KEY")
                }
                setBody(SignInRequest(email, password))
            }

            if (response.status.isSuccess()) {
                val authResponse = response.body<AuthResponse>()

                if (authResponse.user != null) {
                    // Successfully authenticated
                    Result.success(authResponse.user)
                } else if (authResponse.access_token != null) {
                    // We have a token but no user object - create a minimal user
                    Result.success(AuthUser(
                        id = "user_${System.currentTimeMillis()}",
                        email = email
                    ))
                } else {
                    Result.failure(Exception("Sign in failed: No user data returned"))
                }
            } else {
                // Try to parse error
                try {
                    val errorResponse = response.body<AuthError>()
                    val errorMsg = errorResponse.message ?: errorResponse.error ?: "Unknown error"
                    Result.failure(Exception("Sign in failed: $errorMsg"))
                } catch (e: Exception) {
                    Result.failure(Exception("Sign in failed: ${response.status}"))
                }
            }
        } catch (e: Exception) {
            Result.failure(Exception("Sign in failed: ${e.message}"))
        }
    }

    /**
     * Alternative sign-in method using the correct endpoint
     */
    suspend fun signInWithEmailPassword(email: String, password: String): Result<AuthUser> {
        return try {
            val response: HttpResponse = client.post("$SUPABASE_URL/auth/v1/signin") {
                contentType(ContentType.Application.Json)
                headers {
                    append("apikey", SUPABASE_KEY)
                    append("Authorization", "Bearer $SUPABASE_KEY")
                }
                setBody(mapOf(
                    "email" to email,
                    "password" to password
                ))
            }

            if (response.status.isSuccess()) {
                val authResponse = response.body<AuthResponse>()
                authResponse.user?.let { user ->
                    Result.success(user)
                } ?: run {
                    Result.failure(Exception("Sign in failed: No user data in response"))
                }
            } else {
                val errorText = response.bodyAsText()
                Result.failure(Exception("Sign in failed: ${response.status} - $errorText"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Sign in failed: ${e.message}"))
        }
    }
}