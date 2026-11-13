package com.ifixpedia.app.feature.auth.data.repository

import com.ifixpedia.app.BuildConfig
import com.ifixpedia.app.domain.model.ProfileDto
import com.ifixpedia.app.domain.model.Role
import com.ifixpedia.app.domain.model.User
import com.ifixpedia.app.feature.auth.domain.repository.AuthRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.providers.builtin.IDToken
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.auth.user.UserInfo
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val supabase: SupabaseClient
) : AuthRepository {

    override val sessionUsers: Flow<User?> = supabase.auth.sessionStatus.map { status ->
        if (status is SessionStatus.Authenticated) {
            val authUser = supabase.auth.currentUserOrNull()
            if (authUser != null) {
                runCatching { syncProfileForAuthUser(authUser) }.getOrNull()
            } else {
                null
            }
        } else {
            null
        }
    }

    private fun ensureSupabaseConfigured() {
        check(BuildConfig.SUPABASE_URL.isNotBlank() && BuildConfig.SUPABASE_ANON_KEY.isNotBlank()) {
            "SUPABASE_ANON_KEY belum diisi di local.properties. Silakan salin anon public key dari dashboard Supabase."
        }
    }

    override suspend fun signInWithGoogle(): Result<Unit> = runCatching {
        ensureSupabaseConfigured()
        supabase.auth.signInWith(Google)
    }.recoverCatching { throwable ->
        throw IllegalStateException(mapAuthError(throwable), throwable)
    }

    override suspend fun signInWithGoogleIdToken(
        idToken: String,
        rawNonce: String,
        role: String
    ): Result<User> = runCatching {
        ensureSupabaseConfigured()
        supabase.auth.signInWith(IDToken) {
            this.idToken = idToken
            this.provider = Google
            this.nonce = rawNonce
        }
        val authUser = supabase.auth.currentUserOrNull()
            ?: error("Sesi Google tidak ditemukan setelah masuk.")
        syncProfileForAuthUser(
            authUser = authUser,
            fallbackEmail = authUser.email.orEmpty(),
            defaultRole = if (role == Role.TEKNISI) Role.TEKNISI else Role.CLIENT
        )
    }.recoverCatching { throwable ->
        throw IllegalStateException(mapAuthError(throwable), throwable)
    }

    private suspend fun syncProfileForAuthUser(
        authUser: UserInfo,
        fallbackEmail: String = "",
        defaultRole: String = Role.CLIENT
    ): User {
        val existingProfile = runCatching {
            supabase.from("profiles")
                .select {
                    filter { eq("id", authUser.id) }
                }
                .decodeSingleOrNull<ProfileDto>()
        }.getOrNull()

        if (existingProfile != null) {
            return existingProfile.toDomain()
        }

        val resolvedEmail = authUser.email?.ifBlank { fallbackEmail } ?: fallbackEmail
        val metaFullName = authUser.userMetadata?.get("full_name")?.jsonPrimitive?.contentOrNull
            ?.takeIf { it.isNotBlank() }
            ?: authUser.userMetadata?.get("name")?.jsonPrimitive?.contentOrNull
                ?.takeIf { it.isNotBlank() }
            ?: defaultNameFromEmail(resolvedEmail)
        val metaRole = authUser.userMetadata?.get("role")?.jsonPrimitive?.contentOrNull
            ?.takeIf { it.isNotBlank() }
            ?: defaultRole
        val profile = ProfileDto(
            id = authUser.id,
            fullName = metaFullName,
            email = resolvedEmail,
            role = metaRole
        )
        runCatching {
            supabase.from("profiles").upsert(profile)
        }
        return profile.toDomain()
    }

    override suspend fun signIn(
        email: String,
        password: String
    ): Result<User> = runCatching {
        ensureSupabaseConfigured()
        val cleanEmail = email.trim()
        supabase.auth.signInWith(Email) {
            this.email = cleanEmail
            this.password = password
        }
        val authUser = supabase.auth.currentUserOrNull()
            ?: error("Sesi login tidak ditemukan setelah masuk.")
        syncProfileForAuthUser(authUser, cleanEmail)
    }.recoverCatching { throwable ->
        throw IllegalStateException(mapAuthError(throwable), throwable)
    }

    override suspend fun signUp(
        email: String,
        password: String,
        role: String,
        fullName: String
    ): Result<User> = runCatching {
        ensureSupabaseConfigured()
        val cleanEmail = email.trim()
        val resolvedName = fullName.trim().ifBlank { defaultNameFromEmail(cleanEmail) }
        val resolvedRole = if (role == Role.TEKNISI) Role.TEKNISI else Role.CLIENT

        val createdUser = supabase.auth.signUpWith(Email) {
            this.email = cleanEmail
            this.password = password
            this.data = buildJsonObject {
                put("full_name", resolvedName)
                put("role", resolvedRole)
            }
        }

        val activeAuthUser = supabase.auth.currentUserOrNull()
        val uid = activeAuthUser?.id ?: createdUser?.id.orEmpty()
        val profile = ProfileDto(
            id = uid,
            fullName = resolvedName,
            email = cleanEmail,
            role = resolvedRole
        )

        if (activeAuthUser != null && uid.isNotBlank()) {
            runCatching {
                supabase.from("profiles").upsert(profile)
            }
        }

        profile.toDomain()
    }.recoverCatching { throwable ->
        throw IllegalStateException(mapAuthError(throwable), throwable)
    }

    override suspend fun resetPassword(email: String): Result<Unit> = runCatching {
        ensureSupabaseConfigured()
        supabase.auth.resetPasswordForEmail(email.trim())
    }.recoverCatching { throwable ->
        throw IllegalStateException(mapAuthError(throwable), throwable)
    }

    override suspend fun getCurrentUser(): Result<User?> = runCatching {
        if (BuildConfig.SUPABASE_URL.isBlank() || BuildConfig.SUPABASE_ANON_KEY.isBlank()) {
            return@runCatching null
        }
        supabase.auth.awaitInitialization()
        val authUser = supabase.auth.currentUserOrNull() ?: return@runCatching null
        val profile = runCatching {
            supabase.from("profiles")
                .select {
                    filter { eq("id", authUser.id) }
                }
                .decodeSingleOrNull<ProfileDto>()
        }.getOrNull()

        profile?.toDomain() ?: User(
            id = authUser.id,
            fullName = authUser.userMetadata?.get("full_name")?.jsonPrimitive?.contentOrNull
                ?: defaultNameFromEmail(authUser.email.orEmpty()),
            email = authUser.email.orEmpty(),
            role = authUser.userMetadata?.get("role")?.jsonPrimitive?.contentOrNull
                ?: Role.CLIENT
        )
    }

    override suspend fun updateProfileContact(
        fullName: String,
        phone: String
    ): Result<User> = runCatching {
        ensureSupabaseConfigured()
        val authUser = supabase.auth.currentUserOrNull()
            ?: error("Pengguna belum login.")
        val existing = runCatching {
            supabase.from("profiles")
                .select {
                    filter { eq("id", authUser.id) }
                }
                .decodeSingleOrNull<ProfileDto>()
        }.getOrNull()

        val updated = ProfileDto(
            id = authUser.id,
            fullName = fullName.trim().ifBlank { existing?.fullName ?: defaultNameFromEmail(authUser.email.orEmpty()) },
            email = existing?.email?.ifBlank { authUser.email.orEmpty() } ?: authUser.email.orEmpty(),
            phone = phone.trim().ifBlank { existing?.phone },
            role = existing?.role ?: Role.CLIENT
        )
        supabase.from("profiles").upsert(updated)
        updated.toDomain()
    }

    override suspend fun signOut(): Result<Unit> = runCatching {
        supabase.auth.signOut()
    }

    private fun defaultNameFromEmail(email: String): String {
        val localPart = email.substringBefore("@").ifBlank { "Pengguna" }
        return localPart
            .split(".", "_", "-")
            .filter { it.isNotBlank() }
            .joinToString(" ") { part ->
                part.replaceFirstChar { ch -> ch.uppercase() }
            }
            .ifBlank { "Pengguna" }
    }

    private fun mapAuthError(throwable: Throwable): String {
        val raw = throwable.message.orEmpty()
        val lower = raw.lowercase()
        return when {
            "supabase_anon_key" in lower -> raw
            "invalid login credentials" in lower -> "Password tidak cocok atau email belum terdaftar. Coba lagi."
            "email not confirmed" in lower -> "Email Anda belum dikonfirmasi. Silakan cek kotak masuk email Anda."
            "user already registered" in lower || "already been registered" in lower ->
                "Email ini sudah terdaftar. Silakan masuk dengan akun Anda."
            "password should be at least" in lower -> "Password minimal harus 8 karakter."
            "rate limit" in lower -> "Terlalu banyak percobaan. Silakan tunggu sebentar lalu coba lagi."
            "unable to resolve host" in lower || "timeout" in lower || "connect" in lower ->
                "Tidak dapat terhubung ke server Supabase. Periksa koneksi internet Anda."
            raw.isNotBlank() -> raw
            else -> "Terjadi kesalahan saat memproses autentikasi."
        }
    }
}
