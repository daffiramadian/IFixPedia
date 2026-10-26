package com.ifixpedia.app.domain.model


// Collection: technicians/{uid}  (data publik, tampil di Map View)
data class Technician(
    val id: String = "",
    val shopName: String = "",
    val bio: String = "",
    val specialization: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val photoBase64: String = "",
    val verificationStatus: String = VerificationStatus.PENDING,
    val createdAt: Long = 0
)
