package com.ifixpedia.app.feature.chat.presentation.technician

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ifixpedia.app.feature.chat.presentation.ChatScreen
import com.ifixpedia.app.feature.chat.presentation.ChatViewModel

@Composable
fun TechnicianChatScreen (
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