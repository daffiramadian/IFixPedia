package com.ifixpedia.app.feature.client.technician_profile.data.remote.dto

import com.ifixpedia.app.feature.client.technician_profile.domain.model.TechnicianProfile
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TechnicianPublicDto(
    @SerialName("id") val id: String,
    @SerialName("shop_name") val shopName: String,
    @SerialName("bio") val bio: String,
    @SerialName("specialization") val specialization: String,
    @SerialName("latitude") val latitude: Double,
    @SerialName("longitude") val longitude: Double,
    @SerialName("photo_path") val photoPath: String? = null,
    @SerialName("avg_rating") val avgRating: Double = 0.0,
    @SerialName("review_count") val reviewCount: Long = 0L
)

fun TechnicianPublicDto.toDomain(): TechnicianProfile = TechnicianProfile(
    id = id,
    shopName = shopName,
    bio = bio,
    specialization = specialization,
    latitude = latitude,
    longitude = longitude,
    photoPath = photoPath,
    avgRating = avgRating,
    reviewCount = reviewCount.toInt()
)
