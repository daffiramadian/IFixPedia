package com.ifixpedia.app.feature.chat.presentation.client

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ifixpedia.app.feature.chat.presentation.ChatScreen
import com.ifixpedia.app.feature.chat.presentation.ChatViewModel
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun ClientChatScreen(
    viewModel: ChatViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ChatScreen(
        uiState = uiState,
        isTechnician = false,
        onMessageChange = viewModel::onMessageInputChange,
        onSendMessage = { /* panggil fungsi kirim pesan */ },
        onSendPriceOffer = {}
    )
}