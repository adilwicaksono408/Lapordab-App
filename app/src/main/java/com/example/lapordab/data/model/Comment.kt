package com.lapordab.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Comment(
    val id: Long? = null,
    @SerialName("report_id")
    val reportId: String = "",
    @SerialName("user_id")
    val userId: String = "",
    val content: String = "",
    @SerialName("is_official_response")
    val isOfficialResponse: Boolean = false,
    @SerialName("is_pinned")
    val isPinned: Boolean = false,
    @SerialName("created_at")
    val createdAt: String? = null,
    @SerialName("updated_at")
    val updatedAt: String? = null,

    // ✅ Gunakan User
    val profiles: User? = null
)