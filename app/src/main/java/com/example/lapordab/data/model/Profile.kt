/*
package com.lapordab.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Profile(
    val id: String = "",
    val email: String? = null,
    val username: String? = null,
    @SerialName("full_name")
    val fullName: String? = null,
    val phone: String? = null,
    @SerialName("avatar_url")
    val avatarUrl: String? = null,
    val role: String = "warga",
    @SerialName("reputation_score")
    val reputationScore: Int = 0,
    @SerialName("is_verified")
    val isVerified: Boolean = false,
    @SerialName("created_at")
    val createdAt: String? = null,
    @SerialName("updated_at")
    val updatedAt: String? = null
) {
    */
/**
     * Ambil inisial nama untuk avatar
     *//*

    fun getInitials(): String {
        return fullName?.split(" ")
            ?.take(2)
            ?.mapNotNull { it.firstOrNull()?.uppercaseChar() }
            ?.joinToString("")
            ?: email?.firstOrNull()?.uppercaseChar()?.toString()
            ?: "?"
    }

    */
/**
     * Cek apakah user adalah Pemda/Admin
     *//*

    fun isOfficial(): Boolean {
        return role == "pemda" || role == "admin"
    }

    */
/**
     * Nama tampilan (fallback ke email jika nama kosong)
     *//*

    fun getDisplayName(): String {
        return fullName?.takeIf { it.isNotBlank() }
            ?: username?.takeIf { it.isNotBlank() }
            ?: email?.substringBefore("@")
            ?: "Pengguna"
    }
}*/
