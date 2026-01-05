package com.lapordab.app.core.network

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.gotrue.FlowType
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.storage.Storage
import io.github.jan.supabase.storage.storage

/**
 * Singleton object untuk mengelola koneksi ke Supabase
 *
 * Penggunaan:
 * - SupabaseClient.client untuk akses client
 * - SupabaseClient.auth untuk autentikasi
 * - SupabaseClient.database untuk query database
 * - SupabaseClient.storage untuk upload file
 */
object SupabaseClient {

    // ==================== KONFIGURASI ====================

    private const val SUPABASE_URL = "https://asugwgxcahjiecfwwjnb.supabase.co"
    private const val SUPABASE_ANON_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImFzdWd3Z3hjYWhqaWVjZnd3am5iIiwicm9sZSI6ImFub24iLCJpYXQiOjE3Njc1MjY3NzYsImV4cCI6MjA4MzEwMjc3Nn0.fknrFf31aPHt3a6WSbjnSJN95j2fs9CJ5jD5Yj2uxSY"
    // ==================== CLIENT INSTANCE ====================

    /**
     * Lazy initialization Supabase Client
     * Client hanya dibuat sekali saat pertama kali diakses
     */
    val client: SupabaseClient by lazy {
        createSupabaseClient(
            supabaseUrl = "https://asugwgxcahjiecfwwjnb.supabase.co",
            supabaseKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImFzdWd3Z3hjYWhqaWVjZnd3am5iIiwicm9sZSI6ImFub24iLCJpYXQiOjE3Njc1MjY3NzYsImV4cCI6MjA4MzEwMjc3Nn0.fknrFf31aPHt3a6WSbjnSJN95j2fs9CJ5jD5Yj2uxSY"
        ) {
            // Modul Autentikasi (Login, Register, Logout)
            install(Auth) {
                flowType = FlowType.PKCE
                scheme = "lapordab"
                host = "login-callback"
            }

            // Modul Database (CRUD operations)
            install(Postgrest)

            // Modul Storage (Upload foto)
            install(Storage)
        }
    }

    // ==================== HELPER PROPERTIES ====================

    /**
     * Shortcut untuk mengakses Auth module
     * Contoh: SupabaseClient.auth.signInWith(...)
     */
    val auth get() = client.auth

    /**
     * Shortcut untuk mengakses Postgrest module (Database)
     * Contoh: SupabaseClient.database.from("reports").select()
     */
    val database get() = client.postgrest

    /**
     * Shortcut untuk mengakses Storage module
     * Contoh: SupabaseClient.storage.from("laporan-images").upload(...)
     */
    val storage get() = client.storage

    // ==================== HELPER FUNCTIONS ====================

    /**
     * Cek apakah user sedang login
     */
    fun isUserLoggedIn(): Boolean {
        return client.auth.currentUserOrNull() != null
    }

    /**
     * Ambil ID user yang sedang login
     */
    fun getCurrentUserId(): String? {
        return client.auth.currentUserOrNull()?.id
    }

    /**
     * Ambil email user yang sedang login
     */
    fun getCurrentUserEmail(): String? {
        return client.auth.currentUserOrNull()?.email
    }
}