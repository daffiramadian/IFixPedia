package com.ifixpedia.app.data.remote.supabase

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.storage.storage
import io.ktor.http.ContentType
import javax.inject.Inject

// SupabaseClient disuplai Hilt dari SupabaseModule (di/). Tidak ada nilai default.
class StorageRemoteDataSource @Inject constructor(
    private val supabase: SupabaseClient
) {
    private val avatars get() = supabase.storage.from("avatars")
    private val ktp get() = supabase.storage.from("ktp")

    // UID pengguna yang sedang login. Path file WAJIB diawali UID ini (diperiksa policy).
    private fun uid(): String =
        supabase.auth.currentUserOrNull()?.id ?: error("Belum login")

    // Foto profil: bucket publik. Mengembalikan PATH untuk disimpan di technicians.photo_path
    suspend fun uploadAvatar(bytes: ByteArray): String {
        val path = "${uid()}/profile.jpg"
        avatars.upload(path, bytes) {
            upsert = true
            contentType = ContentType.Image.JPEG
        }
        return path
    }

    fun avatarUrl(path: String): String = avatars.publicUrl(path)

    // KTP dan selfie: bucket privat
    suspend fun uploadKtp(bytes: ByteArray): String {
        val path = "${uid()}/ktp.jpg"
        ktp.upload(path, bytes) {
            upsert = true
            contentType = ContentType.Image.JPEG
        }
        return path
    }

    suspend fun uploadSelfie(bytes: ByteArray): String {
        val path = "${uid()}/selfie.jpg"
        ktp.upload(path, bytes) {
            upsert = true
            contentType = ContentType.Image.JPEG
        }
        return path
    }

    // Dipakai admin untuk melihat KTP. Hasilnya byte gambar, lalu didecode jadi Bitmap.
    suspend fun downloadKtp(path: String): ByteArray {
        val cleanPath = path.trim().removePrefix("/")

        require(cleanPath.isNotBlank()) {
            "Path KTP tidak boleh kosong"
        }

        return ktp.downloadAuthenticated(cleanPath)
    }

    // Hapus foto KTP setelah verifikasi selesai
    suspend fun deleteKtpFiles(paths: List<String>) {
        ktp.delete(paths)
    }
}