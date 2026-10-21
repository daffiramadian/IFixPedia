package com.ifixpedia.app.data.remote.firestore

import com.google.firebase.Firebase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import com.ifixpedia.app.domain.model.Technician
import com.ifixpedia.app.domain.model.TechnicianPrivate
import com.ifixpedia.app.domain.model.VerificationStatus
import kotlinx.coroutines.tasks.await

class TechnicianRemoteDataSource(
    private val db: FirebaseFirestore = Firebase.firestore
) {
    // Data publik dan data KTP ditulis sekaligus (berhasil keduanya atau gagal keduanya)
    suspend fun saveTechnician(
        uid: String,
        technician: Technician,
        privateData: TechnicianPrivate
    ) {
        val batch = db.batch()
        batch.set(
            db.collection(FirestoreCollections.TECHNICIANS).document(uid),
            technician.copy(id = uid)
        )
        batch.set(
            db.collection(FirestoreCollections.TECHNICIAN_PRIVATE).document(uid),
            privateData.copy(id = uid)
        )
        batch.commit().await()
    }

    // Query wajib memakai filter "active", kalau tidak akan ditolak oleh rules
    suspend fun getActiveTechnicians(): List<Technician> =
        db.collection(FirestoreCollections.TECHNICIANS)
            .whereEqualTo("verificationStatus", "active")
            .get().await()
            .documents
            .mapNotNull { it.toObject(Technician::class.java)?.copy(id = it.id) }
}
