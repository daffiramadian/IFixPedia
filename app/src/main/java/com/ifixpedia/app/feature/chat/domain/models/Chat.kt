package com.ifixpedia.app.feature.chat.domain.models

import java.sql.Timestamp

data class Chat (
    val id: String = "",
    val participants: List<String> = emptyList(),
    val lastMessage: String = "",
    val updatedAt: Timestamp? = null,
    val createdAt: Timestamp? = null,
    val messages: List<Message> = emptyList()
)