package com.ifixpedia.app.data.repository

import com.ifixpedia.app.data.remote.supabase.StorageRemoteDataSource
import com.ifixpedia.app.domain.repository.StorageRepository
import javax.inject.Inject

class StorageRepositoryImpl @Inject constructor(
    private val remote: StorageRemoteDataSource
) : StorageRepository {

    override suspend fun uploadProfilePhoto(bytes: ByteArray) =
        runCatching { remote.uploadAvatar(bytes) }

    override suspend fun uploadKtp(bytes: ByteArray) =
        runCatching { remote.uploadKtp(bytes) }

    override suspend fun uploadSelfie(bytes: ByteArray) =
        runCatching { remote.uploadSelfie(bytes) }

    override fun profilePhotoUrl(path: String) = remote.avatarUrl(path)

    override suspend fun downloadKtp(path: String) =
        runCatching { remote.downloadKtp(path) }

    override suspend fun deleteKtpFiles(paths: List<String>) =
        runCatching { remote.deleteKtpFiles(paths) }
}