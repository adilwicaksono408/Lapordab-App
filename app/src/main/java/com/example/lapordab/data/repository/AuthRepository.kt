// 📁 data/repository/AuthRepository.kt
package com.lapordab.app.data.repository

import com.lapordab.app.core.network.SupabaseClient
import com.lapordab.app.core.utils.Constants
import com.lapordab.app.data.model.User
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.gotrue.providers.builtin.Email
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class AuthRepository {

    private val supabase = SupabaseClient.client

    /**
     * Register user baru
     * autoSignIn = false agar tidak otomatis login setelah register
     */
    suspend fun signUp(
        email: String,
        password: String,
        fullName: String,
        role: String = Constants.UserRole.WARGA
    ): Result<Unit> {
        return try {
            supabase.auth.signUpWith(Email) {
                this.email = email
                this.password = password
                this.data = buildJsonObject {
                    put("full_name", fullName)
                    put("role", role)  // ✅ Role akan disimpan oleh trigger
                }
            }

            // ✅ Logout setelah register agar user harus login manual
            try {
                supabase.auth.signOut()
            } catch (e: Exception) {
                // Ignore jika gagal logout
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception(parseAuthError(e.message)))
        }
    }

    /**
     * Login user
     */
    suspend fun signIn(email: String, password: String): Result<Unit> {
        return try {
            supabase.auth.signInWith(Email) {
                this.email = email
                this.password = password
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception(parseAuthError(e.message)))
        }
    }

    /**
     * Logout user
     */
    suspend fun signOut(): Result<Unit> {
        return try {
            supabase.auth.signOut()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Cek status login
     */
    fun isLoggedIn(): Boolean = SupabaseClient.isUserLoggedIn()

    /**
     * Ambil user ID saat ini
     */
    fun getCurrentUserId(): String? = SupabaseClient.getCurrentUserId()

    /**
     * Ambil email user saat ini
     */
    fun getCurrentUserEmail(): String? = SupabaseClient.getCurrentUserEmail()

    /**
     * Ambil profil user dari database
     */
    suspend fun getCurrentUserProfile(): Result<User> {
        return try {
            val userId = getCurrentUserId()
                ?: throw Exception("User tidak login")

            val user = supabase
                .from(Constants.Tables.PROFILES)
                .select {
                    filter { eq("id", userId) }
                }
                .decodeSingle<User>()

            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Update profil user
     */
    suspend fun updateProfile(
        fullName: String? = null,
        username: String? = null,
        phone: String? = null,
        avatarUrl: String? = null
    ): Result<Unit> {
        return try {
            val userId = getCurrentUserId()
                ?: throw Exception("User tidak login")

            val updates = mutableMapOf<String, Any>()
            fullName?.let { updates["full_name"] = it }
            username?.let { updates["username"] = it }
            phone?.let { updates["phone"] = it }
            avatarUrl?.let { updates["avatar_url"] = it }

            if (updates.isNotEmpty()) {
                supabase
                    .from(Constants.Tables.PROFILES)
                    .update(updates) {
                        filter { eq("id", userId) }
                    }
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Parse error message dari Supabase ke bahasa Indonesia
     */
    private fun parseAuthError(message: String?): String {
        return when {
            message == null -> "Terjadi kesalahan"
            message.contains("Invalid login credentials") -> "Email atau password salah"
            message.contains("Email not confirmed") -> "Email belum dikonfirmasi. Cek inbox Anda"
            message.contains("User already registered") -> "Email sudah terdaftar"
            message.contains("Password should be") -> "Password minimal 6 karakter"
            message.contains("Invalid email") -> "Format email tidak valid"
            message.contains("Network") -> "Tidak ada koneksi internet"
            else -> message
        }
    }
}