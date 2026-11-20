package com.ifixpedia.app.feature.chat.domain.models

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class Message(
    val id: String = "",
    val chatId: String = "",
    val senderId: String = "",
    val type: String = MessageType.TEXT,
    val body: String = "",
    val offerPrice: Long? = null,
    val offerStatus: String? = null,
    val createdAt: Date? = null
){
    val formattedTime: String
        get() {
            val date = createdAt ?: return ""
            return SimpleDateFormat("HH.mm", Locale("id", "ID")).format(date)
        }
}

object MessageType {
    const val TEXT = "text"
    const val PRICE_PROPOSAL = "price_offer"
}

object OfferStatus {
    const val PENDING = "pending"
    const val ACCEPTED = "accepted"
    const val REJECTED = "rejected"
}
