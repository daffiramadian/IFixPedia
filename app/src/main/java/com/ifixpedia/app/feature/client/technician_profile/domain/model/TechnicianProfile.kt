package com.ifixpedia.app.feature.client.technician_profile.domain.model

data class TechnicianProfile(
    val id: String,
    val shopName: String,
    val bio: String,
    val specialization: String,
    val latitude: Double,
    val longitude: Double,
    val photoPath: String?,
    val avgRating: Double,
    val reviewCount: Int
)
