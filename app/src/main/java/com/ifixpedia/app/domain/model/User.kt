package com.ifixpedia.app.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

data class User(
    val id: String = "",
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val role: String = Role.CLIENT,
    val createdAt: Long = 0
)

/**
 * Representasi baris tabel `public.profiles` di Supabase.
 */
@Serializable
data class ProfileDto(
    val id: String,
    @SerialName("full_name") val fullName: String = "",
    val email: String = "",
    val phone: String? = null,
    val role: String = Role.CLIENT,
    @SerialName("created_at") val createdAt: String? = null
) {
    fun toDomain(): User = User(
        id = id,
        fullName = fullName,
        email = email,
        phone = phone.orEmpty(),
        role = role
    )
}
