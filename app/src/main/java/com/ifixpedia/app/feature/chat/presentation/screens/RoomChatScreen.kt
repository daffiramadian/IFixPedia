package com.ifixpedia.app.feature.chat.presentation.screens

import com.ifixpedia.app.feature.chat.domain.models.Message
import com.ifixpedia.app.feature.chat.domain.models.UserRole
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ifixpedia.app.feature.chat.domain.models.ChatRoomInfo
import com.ifixpedia.app.feature.chat.domain.models.MessageType
import com.ifixpedia.app.feature.chat.domain.models.OfferStatus
import com.ifixpedia.app.feature.chat.presentation.utils.components.ChatBubble
import com.ifixpedia.app.feature.chat.presentation.utils.components.ChatInputBoxTechnician
import com.ifixpedia.app.feature.chat.presentation.utils.components.ChatTopBar
import com.ifixpedia.app.feature.chat.presentation.utils.components.DeviceOrderSummaryCard
import com.ifixpedia.app.feature.chat.presentation.utils.components.PriceOfferCard
import com.ifixpedia.app.feature.chat.presentation.utils.components.UserProfileHeader

@Composable
fun RoomChatScreen(
    roomInfo: ChatRoomInfo?,
    messages: List<Message>,
    messageInput: String,
    currentUserId: String,
    errorMessage: String?,
    onMessageInputChange: (String) -> Unit,
    onSendMessage: () -> Unit,
    onBackClick: () -> Unit,
    onFormPriceProposalClick: () -> Unit,
    onApproveProposal: (String) -> Unit,
    onNegotiateProposal: (String) -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
//    var textInput by remember { mutableStateOf("") }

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
                    ChatInputBoxTechnician(
                        value = messageInput,
                        onValueChange = onMessageInputChange,
                        onSendClick = onSendMessage,
                        onPriceProposalClick = onFormPriceProposalClick,
                        enabled = enabled
                    )
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier
    ) { paddingValues ->
        LazyColumn(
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
            items(messages) { message ->
                when (message.type) {
                    MessageType.PRICE_PROPOSAL -> {
                        PriceOfferCard(
                            price = message.offerPrice?.toDouble() ?: 0.0,
                            description = message.body,
                            lowerEstimate = roomInfo?.lowerEstimate ?: 0.0, // TODO: Integrate with LLM
                            upperEstimate = roomInfo?.upperEstimate ?: 0.0,
                            status = message.offerStatus ?: OfferStatus.PENDING,
                            showActionButtons = message.senderId != currentUserId,
                            onApprove = { onApproveProposal(message.id) },
                            onNegotiate = { onNegotiateProposal(message.id) },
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
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

// TODO: ADD PRICE PROPOSAL

//@Preview(showBackground = true, showSystemUi = true)
//@Composable
//private fun RoomChatScreenPreview() {
//    IFixPediaTheme {
//        RoomChatScreen(
//            messages = listOf(
//                Message(
//                    id = "1",
//                    senderId = "user_2",
//                    body = "Halo teknisi, laptop saya mati total setelah kena air.",
//                    createdAt = Date()
//                ),
//                Message(
//                    id = "2",
//                    senderId = "user_1",
//                    body = "Halo kak, berikut estimasi biaya perbaikannya.",
//                    createdAt = Date()
//                ),
//                Message(
//                    id = "3",
//                    senderId = "user_1",
//                    type = MessageType.PRICE_PROPOSAL,
//                    body = "Pembersihan korosi motherboard dan penggantian IC Power.",
//                    offerPrice = 750000L,
//                    createdAt = Date()
//                )
//            ),
//            messageInput = "Halo, mau tanya...",
//            currentUserId = "user_1",
//            onMessageInputChange = {},
//            onSendMessage = {},
//            onBackClick = {}
//        )
//    }
//}