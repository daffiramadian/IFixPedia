package com.ifixpedia.app.feature.chat.domain.models

import com.ifixpedia.app.domain.model.MessageType
import java.util.Date

// Subcollection: serviceRequests/{requestId}/messages/{msgId}
// offerPrice dan offerStatus hanya terisi jika type == PRICE_OFFER
data class Message(
    val id: String = "",
    val senderId: String = "",
    val type: String = MessageType.TEXT,
    val body: String = "",
    val offerPrice: Long? = null,
    val offerStatus: String? = null,
    val createdAt: Date? = null
)
