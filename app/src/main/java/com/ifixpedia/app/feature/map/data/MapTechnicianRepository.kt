package com.ifixpedia.app.feature.map.data

import com.ifixpedia.app.domain.model.Role
import com.ifixpedia.app.feature.map.domain.MapTechnician
import com.ifixpedia.app.feature.map.domain.MapUserIdentity
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
private data class MapTechnicianRow(
    val id: String,
    @SerialName("shop_name") val shopName: String? = null,
    val bio: String? = null,
    val specialization: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    @SerialName("photo_path") val photoPath: String? = null,
    @SerialName("verification_status") val verificationStatus: String? = null,
    val profiles: MapProfileSummary? = null
)

@Serializable
private data class MapProfileSummary(
    @SerialName("full_name") val fullName: String? = null,
    val role: String? = null
)

@Serializable
private data class MapProfileRole(val role: String? = null)

@Serializable
private data class UpdatedTechnicianId(val id: String)

@Singleton
class MapTechnicianRepository @Inject constructor(
    private val supabase: SupabaseClient
) {
    suspend fun getCurrentUserIdentity(): MapUserIdentity? {
        val user = supabase.auth.currentUserOrNull() ?: return null
        val role = supabase.from("profiles").select(columns = Columns.list("role")) {
            filter { eq("id", user.id) }
        }.decodeSingleOrNull<MapProfileRole>()?.role
        return MapUserIdentity(id = user.id, role = role)
    }

    suspend fun getActiveTechnicians(): List<MapTechnician> {
        val rows = supabase.from("technicians").select(
            columns = Columns.raw(
                "id,shop_name,bio,specialization,latitude,longitude,photo_path,verification_status,profiles(full_name,role)"
            )
        ) {
            filter { eq("verification_status", "active") }
        }.decodeList<MapTechnicianRow>()

        return rows.mapNotNull { row ->
            val latitude = row.latitude ?: return@mapNotNull null
            val longitude = row.longitude ?: return@mapNotNull null
            if (!latitude.isFinite() || latitude !in -90.0..90.0 ||
                !longitude.isFinite() || longitude !in -180.0..180.0
            ) return@mapNotNull null

            val shopName = row.shopName.orEmpty().trim()
            val profileName = row.profiles?.fullName.orEmpty().trim()
            val specialization = row.specialization.orEmpty().trim()
            MapTechnician(
                id = row.id,
                name = profileName.ifBlank { shopName.ifBlank { "Teknisi iFixPedia" } },
                shopName = shopName.ifBlank { "Bengkel teknisi" },
                specialization = specialization.ifBlank { "Layanan servis" },
                bio = row.bio.orEmpty().trim(),
                latitude = latitude,
                longitude = longitude,
                categories = MapTechnician.categoriesFor(specialization),
                photoPath = row.photoPath?.takeIf(String::isNotBlank)
            )
        }
    }

    suspend fun updateShopLocation(
        technicianId: String,
        latitude: Double,
        longitude: Double,
        adminMode: Boolean
    ) {
        require(latitude.isFinite() && latitude in -90.0..90.0) { "Latitude tidak valid." }
        require(longitude.isFinite() && longitude in -180.0..180.0) { "Longitude tidak valid." }

        val user = supabase.auth.currentUserOrNull()
            ?: error("Masuk ke akun teknisi atau admin untuk mengubah lokasi.")
        val role = supabase.from("profiles").select(columns = Columns.list("role")) {
            filter { eq("id", user.id) }
        }.decodeSingleOrNull<MapProfileRole>()?.role

        val allowed = if (adminMode) {
            role.equals(Role.ADMIN, ignoreCase = true)
        } else {
            role.equals(Role.TEKNISI, ignoreCase = true) && user.id == technicianId
        }
        check(allowed) {
            if (adminMode) "Akun ini tidak memiliki peran admin."
            else "Teknisi hanya dapat mengubah lokasi bengkelnya sendiri."
        }

        val updatedRows = supabase.from("technicians").update(
            {
                set("latitude", latitude)
                set("longitude", longitude)
            }
        ) {
            select(columns = Columns.list("id"))
            filter { eq("id", technicianId) }
        }.decodeList<UpdatedTechnicianId>()

        check(updatedRows.isNotEmpty()) {
            "Lokasi tidak tersimpan. Periksa izin database untuk tabel technicians."
        }
    }
}
