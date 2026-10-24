package com.ifixpedia.app.domain.model

import java.util.Date

// Collection: estimations/{id}
// Harga disimpan sebagai Long (rupiah, tanpa desimal)
data class Estimation(
    val id: String = "",
    val clientId: String = "",
    val category: String = DeviceCategory.HP,
    val description: String = "",
    val estimatedMin: Long = 0,
    val estimatedMax: Long = 0,
    val createdAt: Date? = null
)
