package com.ifixpedia.app.domain.model

import java.util.Date

// Subcollection: serviceRequests/{requestId}/messages/{msgId}
// offerPrice dan offerStatus hanya terisi jika type == PRICE_OFFER
data class ChatMessage(
    val id: String = "",
    val senderId: String = "",
    val type: String = MessageType.TEXT,
    val body: String = "",
    val offerPrice: Long? = null,
    val offerStatus: String? = null,
    val createdAt: Date? = null
)
