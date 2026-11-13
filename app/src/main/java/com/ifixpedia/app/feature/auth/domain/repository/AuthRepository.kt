package com.ifixpedia.app.feature.auth.domain.repository

import com.ifixpedia.app.domain.model.Role
import com.ifixpedia.app.domain.model.User
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val sessionUsers: Flow<User?>

    suspend fun signIn(
        email: String,
        password: String
    ): Result<User>

    suspend fun signInWithGoogle(): Result<Unit>

    suspend fun signInWithGoogleIdToken(
        idToken: String,
        rawNonce: String,
        role: String = Role.CLIENT
    ): Result<User>

    suspend fun signUp(
        email: String,
        password: String,
        role: String = Role.CLIENT,
        fullName: String = ""
    ): Result<User>

    suspend fun resetPassword(email: String): Result<Unit>

    suspend fun getCurrentUser(): Result<User?>

    suspend fun updateProfileContact(
        fullName: String,
        phone: String
    ): Result<User>

    suspend fun signOut(): Result<Unit>
}
