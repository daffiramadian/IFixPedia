package com.ifixpedia.app.feature.chat.domain.repository

import com.ifixpedia.app.feature.chat.domain.models.Chat
import com.ifixpedia.app.feature.chat.domain.models.ChatRoomInfo
import com.ifixpedia.app.feature.chat.domain.models.Message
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
}