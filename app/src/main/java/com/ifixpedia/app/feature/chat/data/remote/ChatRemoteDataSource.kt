package com.ifixpedia.app.feature.chat.data.remote

import com.ifixpedia.app.feature.chat.data.remote.dto.ChatRoomInfoDto
import com.ifixpedia.app.feature.chat.data.remote.dto.MessageDto
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.filter.FilterOperation
import io.github.jan.supabase.annotations.SupabaseExperimental
import io.github.jan.supabase.postgrest.query.filter.FilterOperator
import io.github.jan.supabase.realtime.selectAsFlow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ChatRemoteDataSource @Inject constructor (
    private val supabase: SupabaseClient
) {
    @OptIn(SupabaseExperimental::class)
    fun observeMessages(chatId: String): Flow<List<MessageDto>> {
        return supabase.from("chat_messages")
            .selectAsFlow(
                primaryKey = MessageDto::id,
                filter = FilterOperation("service_request_id", FilterOperator.EQ, chatId)
            )
            .map { list ->
                list.sortedBy { it.createdAt }
            }
    }

    suspend fun sendMessage(dto: MessageDto) {
        supabase.from("chat_messages").insert(dto)
    }

    suspend fun getRoomChatInfo(chatId: String): ChatRoomInfoDto {
        return supabase.from("chat_room_info_view") // 👈 Diubah dari "chats"
            .select {
                filter {
                    eq("id", chatId)
                }
            }
            .decodeSingle<ChatRoomInfoDto>()
    }

    suspend fun updateOfferStatus(messageId: String, status: String) {
        supabase.from("chat_messages").update(
            { set("offer_status", status) }
        ) {
            filter { eq("id", messageId) }
        }
    }
}