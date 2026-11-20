package com.ifixpedia.app.feature.chat.data.repository

import com.ifixpedia.app.domain.model.ServiceStatus
import com.ifixpedia.app.feature.chat.data.remote.ChatRemoteDataSource
import com.ifixpedia.app.feature.chat.data.remote.dto.toDomain
import com.ifixpedia.app.feature.chat.data.remote.dto.toDto
import com.ifixpedia.app.feature.chat.domain.models.ChatRoomInfo
import com.ifixpedia.app.feature.chat.domain.models.Message
import com.ifixpedia.app.feature.chat.domain.models.MessageType
import com.ifixpedia.app.feature.chat.domain.models.OfferStatus
import com.ifixpedia.app.feature.chat.domain.repository.ChatRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ChatRepositoryImpl @Inject constructor(
    private val remoteDataSource: ChatRemoteDataSource,
    private val supabase: SupabaseClient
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
        require(chatId.isNotBlank()) { "ID ruang chat tidak valid." }
        val resolvedSenderId = supabase.auth.currentUserOrNull()?.id?.takeIf { it.isNotBlank() }
            ?: senderId.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Sesi pengguna tidak ditemukan. Silakan masuk terlebih dahulu.")

        val dto = message.toDto(
            chatId = chatId,
            senderId = resolvedSenderId
        )
        remoteDataSource.sendMessage(dto)
    }

    override suspend fun getChatRoomInfo(chatId: String, currentUserId: String): ChatRoomInfo {
        val dto = remoteDataSource.getRoomChatInfo(chatId)
        return dto.toDomain(currentUserId)
    }

    override suspend fun sendPriceProposal(
        roomId: String,
        offeredPrice: Long,
        description: String
    ) {
        require(roomId.isNotBlank()) { "ID ruang chat tidak valid." }
        val senderId = supabase.auth.currentUserOrNull()?.id?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Sesi pengguna tidak ditemukan. Silakan masuk terlebih dahulu.")

        val proposalMessage = Message(
            chatId = roomId,
            senderId = senderId,
            type = MessageType.PRICE_PROPOSAL,
            body = description,
            offerPrice = offeredPrice,
            offerStatus = OfferStatus.PENDING
        )

        val dto = proposalMessage.toDto(
            chatId = roomId,
            senderId = senderId
        )

        try {
            remoteDataSource.sendMessage(dto)
        } catch (e: Exception) {
            if (e.message?.contains("unique_active_price_proposal_per_room") == true ||
                e.message?.contains("23505") == true
            ) {
                throw IllegalStateException("Masih ada pengajuan harga yang menunggu persetujuan klien.")
            }
            throw e
        }
    }

    override suspend fun updateProposalStatus(
        chatId: String,
        messageId: String,
        isAccepted: Boolean,
        approvedPrice: Long?
    ) {
        require(chatId.isNotBlank()) { "ID ruang chat tidak valid." }
        require(messageId.isNotBlank()) { "ID pesan pengajuan tidak valid." }
        supabase.auth.currentUserOrNull()?.id?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Sesi pengguna tidak ditemukan. Silakan masuk terlebih dahulu.")

        if (isAccepted) {
            require(approvedPrice != null && approvedPrice > 0L) {
                "Nominal pengajuan harga tidak valid."
            }
        }

        val newStatus = if (isAccepted) OfferStatus.ACCEPTED else OfferStatus.REJECTED

        supabase.from("chat_messages").update(
            {
                set("offer_status", newStatus)
            }
        ) {
            filter {
                eq("id", messageId)
            }
        }

        if (isAccepted && approvedPrice != null) {
            supabase.from("service_requests").update(
                {
                    set("final_price", approvedPrice)
                    set("status", ServiceStatus.PRICE_AGREED)
                }
            ) {
                filter {
                    eq("id", chatId)
                }
            }
        }
    }
}
