package com.ifixpedia.app.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.util.Date

data class Estimation(
    val id: String = "",
    val clientId: String = "",
    val category: String = DeviceCategory.HP,
    val description: String = "",
    val estimatedMin: Long = 0,
    val estimatedMax: Long = 0,
    val createdAt: Date? = null,
    val brand: String = "",
    val model: String = "",
    val urgency: String = "Cukup mendesak",
    val problemHeadline: String = "",
    val aiSummary: String = "",
    val costFactors: List<String> = emptyList(),
    val contactName: String = "",
    val contactPhone: String = ""
)

/**
 * Payload insert ke tabel `public.cost_estimations` di Supabase.
 */
@Serializable
data class CostEstimationInsertDto(
    @SerialName("client_id") val clientId: String,
    val category: String,
    val description: String,
    @SerialName("estimated_min") val estimatedMin: Long,
    @SerialName("estimated_max") val estimatedMax: Long
)

/**
 * Representasi baris tabel `public.cost_estimations` dari Supabase.
 */
@Serializable
data class CostEstimationDto(
    val id: String = "",
    @SerialName("client_id") val clientId: String = "",
    val category: String = DeviceCategory.HP,
    val description: String = "",
    @SerialName("estimated_min") val estimatedMin: Long = 0,
    @SerialName("estimated_max") val estimatedMax: Long = 0,
    @SerialName("created_at") val createdAt: String? = null
)
