package com.lapordab.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Upvote(
    val id: Long? = null,
    @SerialName("user_id")
    val userId: String = "",
    @SerialName("report_id")
    val reportId: String = "",
    @SerialName("created_at")
    val createdAt: String? = null
)