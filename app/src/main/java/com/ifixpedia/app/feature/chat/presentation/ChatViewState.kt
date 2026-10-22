package com.ifixpedia.app.feature.chat.presentation

import com.ifixpedia.app.feature.chat.domain.models.Message

data class ChatViewState (
    val messages: List<Message> = emptyList(),
    val messageInput: String = "",
    val isLoading: Boolean = false,
    val error: String? = null
)
