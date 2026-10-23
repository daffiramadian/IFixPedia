package com.ifixpedia.app.domain.model

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.GeoPoint
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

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
