package com.ifixpedia.app.feature.chat.presentation.client

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ifixpedia.app.feature.chat.domain.models.ChatRoomInfo
import com.ifixpedia.app.feature.chat.domain.models.MessageType
import com.ifixpedia.app.feature.chat.domain.models.OfferStatus
import com.ifixpedia.app.feature.chat.domain.models.UserRole
import com.ifixpedia.app.feature.chat.presentation.ChatTimelineItem
import com.ifixpedia.app.feature.chat.presentation.utils.components.ChatBubble
import com.ifixpedia.app.feature.chat.presentation.utils.components.ChatInputBoxClient
import com.ifixpedia.app.feature.chat.presentation.utils.components.ChatTopBar
import com.ifixpedia.app.feature.chat.presentation.utils.components.DeviceOrderSummaryCard
import com.ifixpedia.app.feature.chat.presentation.utils.components.PriceOfferCard
import com.ifixpedia.app.feature.chat.presentation.utils.components.UserProfileHeader
import com.ifixpedia.app.feature.service_order.presentation.ChatMeetingOfferCard

@Composable
fun ClientChatScreen(
    roomInfo: ChatRoomInfo?,
    timelineItems: List<ChatTimelineItem>,
    messageInput: String,
    currentUserId: String,
    errorMessage: String?,
    isSubmittingMeeting: Boolean = false,
    onMessageInputChange: (String) -> Unit,
    onSendMessage: () -> Unit,
    onBackClick: () -> Unit,
    onApproveProposal: (String) -> Unit,
    onNegotiateProposal: (String) -> Unit,
    onAcceptMeetingOffer: (String) -> Unit = {},
    onRejectMeetingOffer: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    var isFirstLoad by remember { mutableStateOf(true) }
    val isImeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0

    LaunchedEffect(timelineItems.size, isImeVisible) {
        if (timelineItems.isNotEmpty()) {
            val headerItemCount = (if (errorMessage != null) 1 else 0) + (if (roomInfo != null) 2 else 0)
            val lastIndex = headerItemCount + timelineItems.size - 1

            if (isFirstLoad) {
                listState.scrollToItem(lastIndex)
                isFirstLoad = false
            } else {
                listState.animateScrollToItem(lastIndex)
            }
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Surface(color = MaterialTheme.colorScheme.background) {
                Column {
                    ChatTopBar(
                        role = if (roomInfo?.currentUserRole == UserRole.CLIENT) UserRole.TECHNICIAN else UserRole.CLIENT,
                        title = roomInfo?.partnerName ?: "Memuat...",
                        onBackClick = onBackClick
                    )
                    UserProfileHeader(
                        name = roomInfo?.partnerName ?: "Memuat...",
                        statusText = roomInfo?.partnerStatus ?: "Menghubungkan..."
                    )
                }
            }
        },
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.background) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    ChatInputBoxClient(
                        value = messageInput,
                        onValueChange = onMessageInputChange,
                        onSendClick = onSendMessage
                    )
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier
    ) { paddingValues ->
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(bottom = 12.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .consumeWindowInsets(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            errorMessage?.let { err ->
                item {
                    Text(
                        text = err,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }
            roomInfo?.let { info ->
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = info.chatDateHeader,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                }

                item {
                    DeviceOrderSummaryCard(
                        orderCode = info.orderCode,
                        categoryTag = info.categoryTag,
                        deviceName = info.deviceName,
                        problemDescription = info.problemDescription,
                        estimatedPriceRange = info.estimatedPriceRange,
                        dateText = info.orderDateText
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
            items(timelineItems, key = { it.stableKey }) { timelineItem ->
                when (timelineItem) {
                    is ChatTimelineItem.MeetingOfferItem -> {
                        val offer = timelineItem.offer
                        ChatMeetingOfferCard(
                            offer = offer,
                            isFromMe = offer.proposedBy == currentUserId,
                            showClientActions = offer.proposedBy != currentUserId,
                            isBusy = isSubmittingMeeting,
                            onAccept = { onAcceptMeetingOffer(offer.id) },
                            onReject = { onRejectMeetingOffer(offer.id) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    is ChatTimelineItem.MessageItem -> {
                        val message = timelineItem.message
                        val footerInfo = when {
                            message.offerStatus.equals(OfferStatus.ACCEPTED, ignoreCase = true) ->
                                "Disetujui Anda · ${message.formattedTime}"
                            message.offerStatus.equals(OfferStatus.REJECTED, ignoreCase = true) ->
                                "Ditolak · ${message.formattedTime}"
                            else -> null
                        }
                        when (message.type) {
                            MessageType.PRICE_PROPOSAL -> {
                                PriceOfferCard(
                                    price = message.offerPrice?.toDouble() ?: 0.0,
                                    description = message.body,
                                    lowerEstimate = roomInfo?.lowerEstimate ?: 0.0,
                                    upperEstimate = roomInfo?.upperEstimate ?: 0.0,
                                    status = message.offerStatus ?: OfferStatus.PENDING,
                                    showActionButtons = message.senderId != currentUserId,
                                    onApprove = { onApproveProposal(message.id) },
                                    onNegotiate = { onNegotiateProposal(message.id) },
                                    footerText = footerInfo,
                                    isFromMe = message.senderId == currentUserId,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            else -> {
                                ChatBubble(
                                    message = message.body,
                                    timestamp = message.formattedTime,
                                    isFromMe = message.senderId == currentUserId
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}
