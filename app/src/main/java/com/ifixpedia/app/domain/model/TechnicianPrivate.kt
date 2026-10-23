package com.ifixpedia.app.domain.model

import com.google.firebase.firestore.DocumentId

// Collection: technicianPrivate/{uid}  (hanya pemilik dan admin yang bisa baca)
data class TechnicianPrivate(
    val id: String = "",
    val ktpNumber: String = "",
    val ktpPhotoPath: String = ""
)
