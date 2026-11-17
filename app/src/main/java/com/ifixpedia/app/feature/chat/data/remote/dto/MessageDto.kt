package com.ifixpedia.app.feature.chat.data.remote.dto

import com.ifixpedia.app.feature.chat.domain.models.Message
import com.ifixpedia.app.feature.chat.domain.models.MessageType
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

@Serializable
data class MessageDto(
    @SerialName("id") val id: String? = null,
    @SerialName("service_request_id") val chatId: String? = null,
    @SerialName("sender_id") val senderId: String,
    @SerialName("type") val type: String = MessageType.TEXT,
    @SerialName("body") val body: String,
    @SerialName("offer_price") val offerPrice: Long? = null,
    @SerialName("offer_status") val offerStatus: String? = null,
    @SerialName("created_at") val createdAt: String? = null
)

// Extension Mapper: DTO -> Domain Model
fun MessageDto.toDomain(): Message {
    val parsedDate = this.createdAt?.let { dateString ->
        try {
            val format = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSSSSXXX", Locale.getDefault())
            format.timeZone = TimeZone.getTimeZone("UTC")
            format.parse(dateString)
        } catch (e: Exception) {
            null
        }
    }

    return Message(
        id = this.id.orEmpty(),
        chatId = this.chatId.orEmpty(),
        senderId = this.senderId,
        type = this.type,
        body = this.body,
        offerPrice = this.offerPrice,
        offerStatus = this.offerStatus,
        createdAt = parsedDate
    )
}

// Extension Mapper: Domain Model -> DTO
fun Message.toDto(chatId: String, senderId: String): MessageDto {
    val formattedDate = this.createdAt?.let { dateObj ->
        try {
            val format = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSSSSXXX", Locale.getDefault())
            format.timeZone = TimeZone.getTimeZone("UTC")
            format.format(dateObj)
        } catch (e: Exception) {
            null
        }
    }

    return MessageDto(
        id = if (this.id.isEmpty()) null else this.id,
        chatId = chatId,
        senderId = senderId,
        type = this.type,
        body = this.body,
        offerPrice = this.offerPrice,
        offerStatus = this.offerStatus,
        createdAt = formattedDate
    )
}