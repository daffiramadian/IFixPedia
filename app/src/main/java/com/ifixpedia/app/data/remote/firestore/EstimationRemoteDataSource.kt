package com.ifixpedia.app.data.remote.firestore

import com.google.firebase.Firebase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore

class EstimationRemoteDataSource (
    private val db: FirebaseFirestore = Firebase.firestore
) {
}