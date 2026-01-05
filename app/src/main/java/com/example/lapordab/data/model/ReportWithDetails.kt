package com.lapordab.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ReportWithDetails(
    val id: String = "",

    @SerialName("user_id")
    val userId: String = "",

    val title: String = "",
    val description: String? = null,

    @SerialName("category_id")
    val categoryId: Long? = null,

    val latitude: Double? = null,
    val longitude: Double? = null,
    val address: String? = null,

    @SerialName("photo_url")
    val photoUrl: String? = null,

    val status: String = "menunggu",  // ✅ Fixed

    @SerialName("upvote_count")
    val upvoteCount: Int = 0,

    @SerialName("comment_count")
    val commentCount: Int = 0,

    @SerialName("created_at")
    val createdAt: String = "",

    @SerialName("updated_at")
    val updatedAt: String? = null,

    // ✅ Gunakan User
    val categories: Category? = null,
    val profiles: User? = null
) {
    fun toReport(): Report {
        return Report(
            id = id,
            userId = userId,
            title = title,
            description = description,
            categoryId = categoryId,
            latitude = latitude,
            longitude = longitude,
            address = address,
            photoUrl = photoUrl,
            status = status,
            upvoteCount = upvoteCount,
            createdAt = createdAt,
            categories = categories,
            profiles = profiles
        )
    }
}