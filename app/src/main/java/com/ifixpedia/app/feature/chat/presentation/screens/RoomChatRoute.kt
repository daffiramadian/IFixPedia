package com.ifixpedia.app.feature.chat.presentation.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ifixpedia.app.feature.chat.presentation.ChatViewModel

@Composable
fun RoomChatRoute (
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ChatViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    RoomChatScreen(
        roomInfo = uiState.roomInfo,
        messages = uiState.messages,
        messageInput = uiState.messageInput,
        currentUserId = uiState.currentUserId,
        errorMessage = uiState.errorMessage,
        onMessageInputChange = viewModel::onMessageInputChange,
        onSendMessage = viewModel::sendMessage,
        onBackClick = onBackClick
    )
}