package com.ifixpedia.app.domain.model

import java.util.Date

// Collection: reviews/{serviceRequestId}
// ID dokumen = ID serviceRequest, jadi satu pesanan hanya punya satu ulasan
data class Review(
    val id: String = "",
    val clientId: String = "",
    val technicianId: String = "",
    val rating: Int = 0,
    val comment: String = "",
    val createdAt: Date? = null
)
