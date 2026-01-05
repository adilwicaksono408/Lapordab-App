package com.lapordab.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CreateReportRequest(
    @SerialName("user_id")
    val userId: String,

    @SerialName("category_id")
    val categoryId: Long,

    val title: String,

    val description: String? = null,

    @SerialName("photo_url")
    val photoUrl: String,

    val latitude: Double,

    val longitude: Double,

    val address: String? = null,

    val status: String = "menunggu"
)