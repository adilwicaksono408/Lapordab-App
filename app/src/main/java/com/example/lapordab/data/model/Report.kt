package com.lapordab.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Report(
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

    val status: String = "menunggu",  // ✅ Fixed: sesuai database

    @SerialName("upvote_count")
    val upvoteCount: Int = 0,

    @SerialName("created_at")
    val createdAt: String = "",

    // ✅ Gunakan User
    val categories: Category? = null,
    val profiles: User? = null
)