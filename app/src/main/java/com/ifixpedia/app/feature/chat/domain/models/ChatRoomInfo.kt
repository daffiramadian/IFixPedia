package com.ifixpedia.app.feature.chat.domain.models

data class ChatRoomInfo(
    val currentUserRole: UserRole = UserRole.CLIENT,
    val partnerName: String = "",
    val partnerStatus: String = "",
    val orderCode: String = "",
    val categoryTag: String = "",
    val deviceName: String = "",
    val problemDescription: String = "",
    val estimatedPriceRange: String = "",
    val lowerEstimate: Double = 0.0,
    val upperEstimate: Double = 0.0,
    val orderDateText: String = "",
    val chatDateHeader: String = ""
)
