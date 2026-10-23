package com.ifixpedia.app.data.repository

import com.ifixpedia.app.data.remote.auth.AuthRemoteDataSource
import com.ifixpedia.app.data.remote.firestore.TechnicianRemoteDataSource
import com.ifixpedia.app.data.remote.firestore.UserRemoteDataSource
import com.ifixpedia.app.domain.model.Role
import com.ifixpedia.app.domain.model.Technician
import com.ifixpedia.app.domain.model.TechnicianPrivate
import com.ifixpedia.app.domain.model.User
import com.ifixpedia.app.domain.repository.AuthRepository

class AuthRepositoryImpl(
    private val authRemote: AuthRemoteDataSource = AuthRemoteDataSource(),
    private val userRemote: UserRemoteDataSource = UserRemoteDataSource(),
    private val technicianRemote: TechnicianRemoteDataSource = TechnicianRemoteDataSource()
) : AuthRepository {

    override val currentUid: String? get() = authRemote.currentUid

    override suspend fun registerClient(
        name: String,
        email: String,
        phone: String,
        password: String
    ): Result<Unit> = runCatching {
        val uid = authRemote.register(email, password)
        userRemote.saveUser(
            uid,
            User(
                fullName = name,
                email = email,
                phone = phone,
                role = Role.CLIENT,
                createdAt = System.currentTimeMillis()
            )
        )
    }

    override suspend fun registerTechnician(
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
    ): Result<Unit> = runCatching {
        // Validasi dulu sebelum akun dibuat, supaya tidak ada akun yatim
        require(photoBase64.isNotBlank()) { "Foto profil wajib diisi" }

        val now = System.currentTimeMillis()
        val uid = authRemote.register(email, password)

        userRemote.saveUser(
            uid,
            User(
                fullName = name,
                email = email,
                phone = phone,
                role = Role.TEKNISI,
                createdAt = now
            )
        )
        technicianRemote.saveTechnician(
            uid,
            Technician(
                shopName = shopName,
                bio = bio,
                specialization = specialization,
                latitude = latitude,
                longitude = longitude,
                photoBase64 = photoBase64,
                createdAt = now
            ),
            // ktpPhotoPath diisi nanti setelah fitur foto KTP jadi
            TechnicianPrivate(ktpNumber = ktpNumber)
        )
    }

    override suspend fun login(email: String, password: String): Result<User> = runCatching {
        val uid = authRemote.login(email, password)
        userRemote.getUser(uid) ?: error("Data pengguna tidak ditemukan")
    }

    // Untuk menentukan layar awal saat aplikasi dibuka
    override suspend fun getCurrentUser(): User? {
        val uid = authRemote.currentUid ?: return null
        return userRemote.getUser(uid)
    }

    override fun logout() = authRemote.logout()
}
