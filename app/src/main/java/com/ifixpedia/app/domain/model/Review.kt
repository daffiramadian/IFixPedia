package com.ifixpedia.app.domain.model

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

// Collection: reviews/{serviceRequestId}
// ID dokumen = ID serviceRequest, jadi satu pesanan hanya punya satu ulasan
data class Review(
    @DocumentId val id: String = "",
    val clientId: String = "",
    val technicianId: String = "",
    val rating: Int = 0,
    val comment: String = "",
    @ServerTimestamp val createdAt: Date? = null
)
