package com.ifixpedia.app.domain.model

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

// Collection: estimations/{id}
// Harga disimpan sebagai Long (rupiah, tanpa desimal)
data class Estimation(
    @DocumentId val id: String = "",
    val clientId: String = "",
    val category: String = DeviceCategory.HP,
    val description: String = "",
    val estimatedMin: Long = 0,
    val estimatedMax: Long = 0,
    @ServerTimestamp val createdAt: Date? = null
)
