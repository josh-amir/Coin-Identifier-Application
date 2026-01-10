package com.example.coinidentifier.backend.services

import com.example.coinidentifier.backend.auth.AuthState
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
    suspend fun signOut(): Result<Unit> {
        return try {
            SupabaseManager.auth.signOut()
            AuthState.clear()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception("Sign out failed: ${e.message}"))
        }
    }
}