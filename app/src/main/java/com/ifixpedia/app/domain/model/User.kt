package com.ifixpedia.app.domain.model

// Collection: users/{uid}
// Semua properti punya nilai default (wajib untuk Firestore)
data class User(
    val id: String = "",
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val role: String = Role.CLIENT,
    val createdAt: Long = 0
)
