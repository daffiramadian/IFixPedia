package com.ifixpedia.app.feature.chat.presentation.screens

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ifixpedia.app.feature.chat.domain.models.UserRole
import com.ifixpedia.app.feature.chat.presentation.ChatViewModel
import com.ifixpedia.app.feature.chat.presentation.client.ClientChatScreen
import com.ifixpedia.app.feature.chat.presentation.technician.TechnicianChatScreen

@Composable
fun RoomChatRoute (
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit,
    onNavigateToPriceProposal: (String) -> Unit,
    viewModel: ChatViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    when (uiState.roomInfo?.currentUserRole) {
        UserRole.CLIENT -> {
            ClientChatScreen(
                modifier = modifier,
                roomInfo = uiState.roomInfo,
                timelineItems = uiState.timelineItems,
                messageInput = uiState.messageInput,
                currentUserId = uiState.currentUserId,
                errorMessage = uiState.errorMessage,
                isSubmittingMeeting = uiState.isSubmittingMeeting,
                onMessageInputChange = viewModel::onMessageInputChange,
                onSendMessage = viewModel::sendMessage,
                onBackClick = onBackClick,
                onApproveProposal = viewModel::onApproveProposal,
                onNegotiateProposal = viewModel::onNegotiateProposal,
                onAcceptMeetingOffer = { offerId -> viewModel.respondMeetingOffer(offerId, "accepted") },
                onRejectMeetingOffer = { offerId -> viewModel.respondMeetingOffer(offerId, "rejected") }
            )
        }

        UserRole.TECHNICIAN -> {
            TechnicianChatScreen(
                modifier = modifier,
                roomInfo = uiState.roomInfo,
                timelineItems = uiState.timelineItems,
                messageInput = uiState.messageInput,
                currentUserId = uiState.currentUserId,
                errorMessage = uiState.errorMessage,
                onMessageInputChange = viewModel::onMessageInputChange,
                onSendMessage = viewModel::sendMessage,
                onBackClick = onBackClick,
                onFormPriceProposalClick = {
                    Log.d("ChatDebug", "chatId saat diklik: '${uiState.chatId}'")
                    if (uiState.canCreatePriceProposal && uiState.chatId.isNotBlank()) {
                        onNavigateToPriceProposal(uiState.chatId)
                    }
                },
                enabled = uiState.canCreatePriceProposal,
                canCreateMeetingOffer = uiState.canCreateMeetingOffer,
                isSubmittingMeeting = uiState.isSubmittingMeeting,
                defaultMeetingLocation = uiState.defaultMeetingLocation,
                onProposeMeetingOffer = viewModel::proposeMeetingOffer
            )
        }

        UserRole.ADMIN -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Mode Admin tidak memiliki akses ruang chat ini",
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        null -> {
            if (uiState.errorMessage != null) {
                ClientChatScreen(
                    modifier = modifier,
                    roomInfo = uiState.roomInfo,
                    timelineItems = uiState.timelineItems,
                    messageInput = uiState.messageInput,
                    currentUserId = uiState.currentUserId,
                    errorMessage = uiState.errorMessage,
                    isSubmittingMeeting = uiState.isSubmittingMeeting,
                    onMessageInputChange = viewModel::onMessageInputChange,
                    onSendMessage = viewModel::sendMessage,
                    onBackClick = onBackClick,
                    onApproveProposal = viewModel::onApproveProposal,
                    onNegotiateProposal = viewModel::onNegotiateProposal,
                    onAcceptMeetingOffer = { offerId -> viewModel.respondMeetingOffer(offerId, "accepted") },
                    onRejectMeetingOffer = { offerId -> viewModel.respondMeetingOffer(offerId, "rejected") }
                )
            } else {
                Box(
                    modifier = modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }
    }
}