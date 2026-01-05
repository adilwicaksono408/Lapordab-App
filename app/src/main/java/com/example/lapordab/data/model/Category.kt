package com.lapordab.app.data.model

import androidx.compose.ui.graphics.Color
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Category(
    val id: Long = 0,
    val name: String = "",
    val description: String? = null,
    @SerialName("icon_name")
    val iconName: String? = null,
    val color: String = "#4CAF50",
    @SerialName("is_active")
    val isActive: Boolean = true,
    @SerialName("created_at")
    val createdAt: String? = null
) {
    /**
     * Convert hex color string ke Compose Color
     */
    fun getComposeColor(): Color {
        return try {
            Color(android.graphics.Color.parseColor(color))
        } catch (e: Exception) {
            Color(0xFF4CAF50) // Default hijau
        }
    }
}