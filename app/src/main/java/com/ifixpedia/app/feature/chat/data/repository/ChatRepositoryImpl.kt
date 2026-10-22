package com.ifixpedia.app.feature.chat.data.repository;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query
import com.ifixpedia.app.data.remote.firestore.FirestoreCollections
import com.ifixpedia.app.feature.chat.domain.models.Message
import com.ifixpedia.app.feature.chat.domain.repository.ChatRepository;
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject

class ChatRepositoryImpl @Inject constructor(
    private val db:FirebaseFirestore
): ChatRepository {

    private fun messagesCollection(chatId: String) =
        db.collection(FirestoreCollections.CHATS)
            .document(chatId)
            .collection("messages")

    override fun observeMessages(chatId: String): Flow<List<Message>> = callbackFlow {
        val registration = messagesCollection(chatId)
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshots, exception ->
                if (exception != null) {
                    close(exception)
                    return@addSnapshotListener
                }

                val messages = snapshots
                    ?.toObjects(Message::class.java)
                    .orEmpty()

                trySend(messages)
            }
        awaitClose {
            registration.remove()
        }
    }


    override suspend fun sendMessage(
        chatId: String,
        senderId: String,
        message: Message
    ) {
        messagesCollection(chatId)
            .add(message.copy(id = "", createdAt = null))
            .await()
    }
}
