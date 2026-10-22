package com.ifixpedia.app.feature.chat.data.remote

import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import com.ifixpedia.app.data.remote.firestore.FirestoreCollections
import com.ifixpedia.app.feature.chat.domain.models.Chat
import kotlinx.coroutines.tasks.await
import java.sql.Time
import javax.inject.Inject

class ChatRemoteDataSource @Inject constructor (
    private val db: FirebaseFirestore
) {

    val chats = db.collection(FirestoreCollections.CHATS)

    suspend fun getOrCreateChat(
        currentUserId: String,
        otherUserId: String
    ): String {
        val snapshot = chats
            .whereArrayContains("participants", currentUserId)
            .get()
            .await()

        val existingChat = snapshot.documents.firstOrNull { document ->
            val participants = document.get("participants") as? List<*>

            participants?.size == 2 &&
                    participants.contains(currentUserId) &&
                    participants.contains(otherUserId)
        }

        if (existingChat != null) {
            return existingChat.id
        }

        val timeNow = Timestamp.now()

        val chatId =  createChat(
            Chat(
                participants = listOf(currentUserId, otherUserId)
            )
        )

        return chatId
    }

    suspend fun getChat(
        chatId: String
    ): Chat? {
        val snapshot = chats
            .document(chatId)
            .get()
            .await()

        return snapshot.toObject(Chat::class.java)
    }

    suspend fun createChat(chat: Chat): String {
        val document = chats
            .add(chat)
            .await()

        return document.id
    }
}