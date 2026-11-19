package com.ifixpedia.app.feature.chat.domain.repository

import com.ifixpedia.app.feature.chat.domain.models.Chat
import com.ifixpedia.app.feature.chat.domain.models.ChatRoomInfo
import com.ifixpedia.app.feature.chat.domain.models.Message
import com.ifixpedia.app.feature.chat.domain.models.OfferStatus
import kotlinx.coroutines.flow.Flow

interface ChatRepository {

    fun observeMessages(
        chatId: String
    ): Flow<List<Message>>

    suspend fun sendMessage(
        chatId: String,
        senderId: String,
        message: Message
    )

    suspend fun getChatRoomInfo(chatId: String, currentUserId: String): ChatRoomInfo
    suspend fun sendPriceProposal(roomId: String, offeredPrice: Long, description: String)
    suspend fun updateProposalStatus(
        chatId: String,
        messageId: String,
        isAccepted: Boolean,
        approvedPrice: Long? = null
    )
}