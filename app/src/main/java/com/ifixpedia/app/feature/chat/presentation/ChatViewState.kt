package com.ifixpedia.app.feature.chat.presentation

import com.ifixpedia.app.domain.model.ServiceStatus
import com.ifixpedia.app.feature.chat.domain.models.ChatRoomInfo
import com.ifixpedia.app.feature.chat.domain.models.Message
import com.ifixpedia.app.feature.chat.domain.models.MessageType
import com.ifixpedia.app.feature.chat.domain.models.OfferStatus
import com.ifixpedia.app.feature.service_order.domain.model.MeetingOffer
import com.ifixpedia.app.feature.service_order.domain.model.parseIsoTimestampMillis

sealed interface ChatTimelineItem {
    val stableKey: String
    val sortTimeMillis: Long

    data class MessageItem(
        val message: Message,
        override val sortTimeMillis: Long
    ) : ChatTimelineItem {
        override val stableKey: String = "msg_${message.id.ifBlank { sortTimeMillis.toString() }}"
    }

    data class MeetingOfferItem(
        val offer: MeetingOffer,
        override val sortTimeMillis: Long
    ) : ChatTimelineItem {
        override val stableKey: String = "meet_${offer.id}"
    }
}

fun buildChatTimeline(
    messages: List<Message>,
    meetingOffers: List<MeetingOffer>
): List<ChatTimelineItem> {
    val combined = buildList(messages.size + meetingOffers.size) {
        messages.forEach { msg ->
            add(ChatTimelineItem.MessageItem(msg, msg.createdAt?.time ?: 0L))
        }
        meetingOffers.forEach { offer ->
            add(ChatTimelineItem.MeetingOfferItem(offer, parseIsoTimestampMillis(offer.createdAt)))
        }
    }
    return combined.sortedBy { it.sortTimeMillis }
}

data class ChatViewState(
    val chatId: String = "",
    val currentUserId: String = "",
    val roomInfo: ChatRoomInfo? = null,
    val serviceStatus: String? = null,
    val defaultMeetingLocation: String = "",
    val messages: List<Message> = emptyList(),
    val meetingOffers: List<MeetingOffer> = emptyList(),
    val messageInput: String = "",
    val isLoading: Boolean = false,
    val isSubmittingMeeting: Boolean = false,
    val errorMessage: String? = null
) {
    val timelineItems: List<ChatTimelineItem>
        get() = buildChatTimeline(messages, meetingOffers)

    val canCreatePriceProposal: Boolean
        get() {
            val statusAllows = serviceStatus == null ||
                serviceStatus.equals(ServiceStatus.NEGOTIATING, ignoreCase = true)
            val hasActiveOrAcceptedOffer = messages.any { message ->
                message.type == MessageType.PRICE_PROPOSAL && (
                    message.offerStatus.equals(OfferStatus.PENDING, ignoreCase = true) ||
                        message.offerStatus.equals(OfferStatus.ACCEPTED, ignoreCase = true)
                    )
            }
            return statusAllows && !hasActiveOrAcceptedOffer
        }

    val canCreateMeetingOffer: Boolean
        get() = serviceStatus.equals(ServiceStatus.PRICE_AGREED, ignoreCase = true) &&
            meetingOffers.none { it.status.equals("pending", ignoreCase = true) }
}
