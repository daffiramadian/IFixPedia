package com.ifixpedia.app.feature.chat.data.repository;

import com.ifixpedia.app.feature.chat.data.remote.ChatRemoteDataSource
import com.ifixpedia.app.feature.chat.data.remote.dto.toDomain
import com.ifixpedia.app.feature.chat.data.remote.dto.toDto
import com.ifixpedia.app.feature.chat.domain.models.ChatRoomInfo
import com.ifixpedia.app.feature.chat.domain.models.Message
import com.ifixpedia.app.feature.chat.domain.repository.ChatRepository;
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ChatRepositoryImpl @Inject constructor(
    private val remoteDataSource: ChatRemoteDataSource
): ChatRepository {
    override fun observeMessages(chatId: String): Flow<List<Message>> {
        return remoteDataSource.observeMessages(chatId).map { listDto ->
            listDto.map { it.toDomain() }
        }
    }

    override suspend fun sendMessage(
        chatId: String,
        senderId: String,
        message: Message
    ) {
        val dto = message.toDto(
            chatId = chatId,
            senderId = senderId
        )
        remoteDataSource.sendMessage(dto)
    }

    override suspend fun getChatRoomInfo(chatId: String, currentUserId: String): ChatRoomInfo {
        val dto = remoteDataSource.getRoomChatInfo(chatId)
        return dto.toDomain(currentUserId)
    }
}
