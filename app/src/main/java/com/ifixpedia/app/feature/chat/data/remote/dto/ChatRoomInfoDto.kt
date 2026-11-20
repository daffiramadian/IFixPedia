package com.ifixpedia.app.feature.chat.data.remote.dto

import com.ifixpedia.app.feature.chat.domain.models.ChatRoomInfo
import com.ifixpedia.app.feature.chat.domain.models.UserRole
import com.ifixpedia.app.feature.chat.presentation.utils.formatChatDates
import com.ifixpedia.app.feature.chat.presentation.utils.toRupiah
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ChatRoomInfoDto(
    @SerialName("id") val id: String,
    @SerialName("client_id") val clientId: String,
    @SerialName("technician_id") val technicianId: String,
    @SerialName("client_name") val clientName: String = "",
    @SerialName("technician_name") val technicianName: String = "",
    @SerialName("partner_status") val partnerStatus: String = "",
    @SerialName("order_code") val orderCode: String = "",
    @SerialName("category_tag") val categoryTag: String = "",
    @SerialName("device_name") val deviceName: String = "",
    @SerialName("problem_description") val problemDescription: String = "",
    @SerialName("lower_estimate") val lowerEstimate: Double? = null,
    @SerialName("upper_estimate") val upperEstimate: Double? = null,
    @SerialName("created_at") val createdAt: String? = null
)

fun ChatRoomInfoDto.toDomain(currentUserId: String): ChatRoomInfo {
    val role = when (currentUserId) {
        this.clientId -> UserRole.CLIENT
        this.technicianId -> UserRole.TECHNICIAN
        else -> UserRole.ADMIN
    }
    val partnerName = if (role == UserRole.CLIENT) this.technicianName else this.clientName

    val lower = this.lowerEstimate ?: 0.0
    val upper = this.upperEstimate ?: 0.0
    val priceRangeText = if (lower > 0.0 || upper > 0.0) {
        "${lower.toRupiah()}–${upper.toRupiah()}"
    } else {
        "Menunggu estimasi"
    }

    val (orderDate, chatHeader) = formatChatDates(this.createdAt)

    return ChatRoomInfo(
        currentUserRole = role,
        partnerName = partnerName,
        partnerStatus = this.partnerStatus,
        orderCode = this.orderCode,
        categoryTag = this.categoryTag,
        deviceName = this.deviceName,
        problemDescription = this.problemDescription,
        estimatedPriceRange = priceRangeText,
        lowerEstimate = lower,
        upperEstimate = upper,
        orderDateText = orderDate,
        chatDateHeader = chatHeader
    )
}