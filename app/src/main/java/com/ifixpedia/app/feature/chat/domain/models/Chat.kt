package com.ifixpedia.app.feature.chat.domain.models

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.ifixpedia.app.domain.model.User

data class Chat (
    @DocumentId val id: String = "",
    val participants: List<String> = emptyList(),
    val lastMessage: String = "",
    val updatedAt: Timestamp? = null,
    val createdAt: Timestamp? = null,
    val messages: List<Message> = emptyList()
)