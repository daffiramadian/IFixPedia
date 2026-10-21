package com.ifixpedia.app.data.remote.firestore

import com.google.firebase.Firebase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import com.ifixpedia.app.domain.model.User
import kotlinx.coroutines.tasks.await

class UserRemoteDataSource(
    private val db: FirebaseFirestore = Firebase.firestore
) {
    private val users = db.collection(FirestoreCollections.USERS)

    suspend fun getUser(uid: String): User? {
        val doc = users.document(uid).get().await()
        return doc.toObject(User::class.java)?.copy(id = doc.id)
    }

    suspend fun saveUser(uid: String, user: User) {
        users.document(uid).set(user.copy(id = uid)).await()
    }
}
