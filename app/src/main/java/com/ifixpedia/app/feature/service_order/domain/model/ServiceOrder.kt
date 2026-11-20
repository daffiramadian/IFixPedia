package com.ifixpedia.app.feature.service_order.domain.model

import com.ifixpedia.app.domain.model.DeviceCategory
import com.ifixpedia.app.domain.model.ServiceStatus
import java.text.NumberFormat
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class OrderFilterGroup {
    WAITING,
    ACTIVE,
    FINISHED
}

data class ServiceOrder(
    val id: String,
    val orderCode: String = "IFX-${id.take(6).uppercase(Locale.US)}",
    val clientId: String,
    val technicianId: String,
    val clientName: String = "",
    val technicianName: String = "",
    val shopName: String = "",
    val shopAddress: String? = null,
    val category: String,
    val description: String,
    val estimatedMin: Long? = null,
    val estimatedMax: Long? = null,
    val status: String,
    val finalPrice: Long? = null,
    val rejectionReason: String? = null,
    val completionNote: String? = null,
    val createdAt: String? = null,
    val acceptedAt: String? = null,
    val priceAgreedAt: String? = null,
    val deviceReceivedAt: String? = null,
    val inProgressAt: String? = null,
    val awaitingReturnAt: String? = null,
    val completedAt: String? = null,
    val cancelledAt: String? = null,
    val rejectedAt: String? = null
) {
    val isChatActive: Boolean
        get() = status !in setOf(
            ServiceStatus.PENDING,
            ServiceStatus.CANCELLED,
            ServiceStatus.REJECTED
        )

    val filterGroup: OrderFilterGroup
        get() = when (status) {
            ServiceStatus.PENDING -> OrderFilterGroup.WAITING
            ServiceStatus.NEGOTIATING,
            ServiceStatus.PRICE_AGREED,
            ServiceStatus.DEVICE_RECEIVED,
            ServiceStatus.IN_PROGRESS,
            ServiceStatus.AWAITING_RETURN -> OrderFilterGroup.ACTIVE
            ServiceStatus.COMPLETED,
            ServiceStatus.REJECTED,
            ServiceStatus.CANCELLED -> OrderFilterGroup.FINISHED
            else -> OrderFilterGroup.WAITING
        }

    val categoryLabel: String
        get() = if (category.equals(DeviceCategory.HP, ignoreCase = true)) "HP" else "Laptop"
}

data class OrderReviewSummary(
    val serviceRequestId: String,
    val rating: Int,
    val comment: String,
    val createdAt: String? = null
)

data class TechnicianOwnProfile(
    val id: String,
    val fullName: String,
    val email: String,
    val phone: String,
    val shopName: String,
    val bio: String,
    val specialization: String,
    val address: String?,
    val experienceLabel: String?,
    val serviceHours: String?,
    val photoPath: String?,
    val verificationStatus: String,
    val rejectionReason: String?,
    val avgRating: Double,
    val reviewCount: Int
)

fun serviceStatusLabel(status: String): String = when (status) {
    ServiceStatus.PENDING -> "Menunggu Konfirmasi"
    ServiceStatus.CANCELLED -> "Dibatalkan"
    ServiceStatus.REJECTED -> "Ditolak"
    ServiceStatus.NEGOTIATING -> "Negosiasi Harga"
    ServiceStatus.PRICE_AGREED -> "Harga Disepakati"
    ServiceStatus.DEVICE_RECEIVED -> "Perangkat Diterima"
    ServiceStatus.IN_PROGRESS -> "Sedang Dikerjakan"
    ServiceStatus.AWAITING_RETURN -> "Menunggu Pengembalian"
    ServiceStatus.COMPLETED -> "Selesai"
    else -> status
}

fun formatOrderTimestamp(iso: String?): String {
    if (iso.isNullOrBlank()) return ""
    return runCatching {
        val odt = OffsetDateTime.parse(iso.trim())
        val local = odt.atZoneSameInstant(ZoneId.systemDefault())
        local.format(DateTimeFormatter.ofPattern("d MMM yyyy · HH.mm", Locale.forLanguageTag("id-ID")))
    }.getOrDefault("")
}

fun formatOrderRupiah(amount: Long): String {
    val formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID")).apply {
        maximumFractionDigits = 0
    }
    return "Rp${formatter.format(amount)}"
}
