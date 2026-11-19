package com.ifixpedia.app.feature.chat.data.repository;

import com.ifixpedia.app.feature.chat.data.remote.ChatRemoteDataSource
import com.ifixpedia.app.feature.chat.data.remote.dto.toDomain
import com.ifixpedia.app.feature.chat.data.remote.dto.toDto
import com.ifixpedia.app.feature.chat.domain.models.ChatRoomInfo
import com.ifixpedia.app.feature.chat.domain.models.Message
import com.ifixpedia.app.feature.chat.domain.models.MessageType
import com.ifixpedia.app.feature.chat.domain.models.OfferStatus
import com.ifixpedia.app.feature.chat.domain.repository.ChatRepository;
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

    override suspend fun sendPriceProposal(
        roomId: String,
        offeredPrice: Long,
        description: String
    ) {
//        val senderId = supabase.auth.currentUserOrNull()?.id
//            ?: throw IllegalStateException("Sesi pengguna tidak ditemukan")

        val senderId = supabase.auth.currentUserOrNull()?.id
            ?: "d0f05796-3aa0-433c-97c6-6f1d88fa6dd4"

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
                    set("status", "price_agreed") // ✅ Ubah status dari negotiating ke price_agreed
                }
            ) {
                filter {
                    eq("id", chatId)
                }
            }
        }
    }
}
