package com.ifixpedia.app.domain.repository

// Hanya abstraksi. Implementasinya ada di data/repository/StorageRepositoryImpl
interface StorageRepository {
    // Mengembalikan PATH file (bukan URL), untuk disimpan di database
    suspend fun uploadProfilePhoto(bytes: ByteArray): Result<String>
    suspend fun uploadKtp(bytes: ByteArray): Result<String>
    suspend fun uploadSelfie(bytes: ByteArray): Result<String>

    fun profilePhotoUrl(path: String): String

    // Khusus admin
    suspend fun downloadKtp(path: String): Result<ByteArray>
    suspend fun deleteKtpFiles(paths: List<String>): Result<Unit>
}
