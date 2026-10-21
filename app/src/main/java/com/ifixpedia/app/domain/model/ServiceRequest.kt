package com.ifixpedia.app.domain.model

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

// Collection: serviceRequests/{id}
// Nama dan estimasi disalin saat booking (Firestore tidak punya JOIN)
data class ServiceRequest(
    @DocumentId val id: String = "",
    val clientId: String = "",
    val technicianId: String = "",
    val clientName: String = "",
    val technicianName: String = "",
    val estimationId: String? = null,
    val category: String = DeviceCategory.HP,
    val description: String = "",
    val estimatedMin: Long = 0,
    val estimatedMax: Long = 0,
    val status: String = ServiceStatus.PENDING,
    val finalPrice: Long? = null,
    @ServerTimestamp val createdAt: Date? = null
)
