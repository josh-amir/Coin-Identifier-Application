package com.example.coinidentifier.backend.services

import android.content.Context
import com.example.coinidentifier.backend.auth.AuthState
import com.example.coinidentifier.utils.HistoryManager
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.gotrue.providers.builtin.Email

object SupabaseAuthService {

    data class AuthUserWithTokens(
        val id: String,
        val email: String?,
        val accessToken: String?,
        val refreshToken: String?
    )

    /**
     * Sign up a new user with email and password using Supabase SDK
     */
    suspend fun signUp(email: String, password: String): Result<AuthState.AuthUser> {
        return try {
            // Use Supabase SDK's built-in signup
            SupabaseManager.auth.signUpWith(Email) {
                this.email = email
                this.password = password
            }

            // Get the current user after signup
            val user = SupabaseManager.auth.currentUserOrNull()




            if (user != null) {
                val authUser = AuthState.AuthUser(
                    id = user.id,
                    email = user.email
                )
                AuthState.setUser(authUser)
                Result.success(authUser)
            } else {
                Result.failure(Exception("Sign up failed: No user returned"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Sign up failed: ${e.message}"))
        }
    }

    /**
     * Sign in an existing user with email and password using Supabase SDK
     */
    suspend fun signIn(email: String, password: String): Result<AuthState.AuthUser> {
        return try {
            // Use Supabase SDK's built-in signin
            SupabaseManager.auth.signInWith(Email) {
                this.email = email
                this.password = password
            }

            // Get the current user after signin
            val user = SupabaseManager.auth.currentUserOrNull()


            if (user != null) {
                val authUser = AuthState.AuthUser(
                    id = user.id,
                    email = user.email
                )
                AuthState.setUser(authUser)
                Result.success(authUser)
            } else {
                Result.failure(Exception("Sign in failed: No user returned"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Sign in failed: ${e.message}"))
        }
    }

    /**
     * Sign out the current user
     */
    /**
     * Sign out the current user
     * @param clearCloudData - If true, deletes history from Supabase (PERMANENT!)
     *                       - If false, only clears local cache (cloud backup preserved)
     */
    suspend fun signOut(context: Context, clearCloudData: Boolean = false): Result<Unit> {
        return try {
            // Sign out from Supabase
            SupabaseManager.auth.signOut()


            // Clear history (local only or local + cloud)
            if (clearCloudData) {
                HistoryManager.clearHistorySuspend(
                    context,
                    clearCloudData = true
                )
            } else {
                HistoryManager.clearAllLocalData(context)
            }

            // Clear local session from SharedPreferences
            val prefs = context.getSharedPreferences("coin_app_prefs", Context.MODE_PRIVATE)
            prefs.edit().apply {
                remove("is_logged_in")
                remove("user_email")
                remove("user_full_name")
                apply()
            }

            // Clear auth state and history
            AuthState.clear(clearCloudData)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception("Sign out failed: ${e.message}"))
        }
    }
}