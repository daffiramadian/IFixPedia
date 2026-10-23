package com.ifixpedia.app.domain.repository

import com.ifixpedia.app.domain.model.User

// Hanya abstraksi. Implementasinya ada di data/repository/AuthRepositoryImpl
interface AuthRepository {
    val currentUid: String?

    suspend fun registerClient(
        name: String,
        email: String,
        phone: String,
        password: String
    ): Result<Unit>

    suspend fun registerTechnician(
        name: String,
        email: String,
        phone: String,
        password: String,
        shopName: String,
        bio: String,
        specialization: String,
        ktpNumber: String,
        latitude: Double,
        longitude: Double,
        photoBase64: String
    ): Result<Unit>

    suspend fun login(
        email: String,
        password: String
    ): Result<User>

    suspend fun getCurrentUser(): User?

    fun logout()
}
