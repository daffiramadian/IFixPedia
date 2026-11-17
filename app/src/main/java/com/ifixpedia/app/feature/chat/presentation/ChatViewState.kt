package com.ifixpedia.app.feature.chat.presentation

import com.ifixpedia.app.feature.chat.domain.models.ChatRoomInfo
import com.ifixpedia.app.feature.chat.domain.models.Message
import com.ifixpedia.app.feature.chat.domain.models.MessageType
import com.ifixpedia.app.feature.chat.domain.models.OfferStatus

data class ChatViewState (
    val chatId: String = "",
    val currentUserId: String = "",
    val roomInfo: ChatRoomInfo? = null,
    val messages: List<Message> = emptyList(),
    val messageInput: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
) {
    val canCreatePriceProposal: Boolean
        get() = messages.none { message ->
            message.type == MessageType.PRICE_PROPOSAL &&
                    message.offerStatus.equals(OfferStatus.PENDING, ignoreCase = true)
        }
}