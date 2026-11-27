package com.ifixpedia.app.feature.map.data

import com.ifixpedia.app.domain.model.CostEstimationDto
import com.ifixpedia.app.domain.model.DeviceCategory
import com.ifixpedia.app.domain.model.Estimation
import com.ifixpedia.app.domain.model.Role
import com.ifixpedia.app.domain.model.ServiceStatus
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
internal data class MapTechnicianRow(
    val id: String,
    @SerialName("shop_name") val shopName: String? = null,
    val bio: String? = null,
    val specialization: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    @SerialName("photo_path") val photoPath: String? = null,
    @SerialName("verification_status") val verificationStatus: String? = null
)

@Serializable
private data class MapProfileLookupRow(
    val id: String,
    @SerialName("full_name") val fullName: String? = null
)

@Serializable
internal data class MapTechnicianRatingRow(
    val id: String,
    @SerialName("avg_rating") val avgRating: Double = 0.0,
    @SerialName("review_count") val reviewCount: Long = 0L
)

internal data class MapTechnicianRatingSummary(
    val avgRating: Double,
    val reviewCount: Int
)

@Serializable
private data class MapProfileRole(val role: String? = null)

@Serializable
private data class UpdatedTechnicianId(val id: String)

@Serializable
internal data class ServiceRequestInsertDto(
    @SerialName("client_id") val clientId: String,
    @SerialName("technician_id") val technicianId: String,
    @SerialName("estimation_id") val estimationId: String? = null,
    @SerialName("category") val category: String,
    @SerialName("description") val description: String,
    @SerialName("estimated_min") val estimatedMin: Long? = null,
    @SerialName("estimated_max") val estimatedMax: Long? = null,
    @SerialName("status") val status: String = ServiceStatus.PENDING
)

@Serializable
private data class CreatedServiceRequestId(val id: String)

internal fun buildServiceRequestInsertDto(
    clientId: String,
    technicianId: String,
    category: String,
    description: String?,
    estimation: Estimation?,
    remoteEstimation: CostEstimationDto?
): ServiceRequestInsertDto {
    val rawCategory = remoteEstimation?.category ?: estimation?.category ?: category
    val resolvedCategory = if (rawCategory.equals(DeviceCategory.HP, ignoreCase = true)) {
        DeviceCategory.HP
    } else {
        DeviceCategory.LAPTOP
    }
    val resolvedDescription = remoteEstimation?.description?.takeIf { it.isNotBlank() }
        ?: estimation?.description?.trim()?.takeIf { it.isNotBlank() }
        ?: estimation?.problemHeadline?.trim()?.takeIf { it.isNotBlank() }
        ?: description?.trim()?.takeIf { it.isNotBlank() }
        ?: "Permintaan servis ${if (resolvedCategory == DeviceCategory.HP) "HP" else "Laptop"}"
    val resolvedEstimationId = remoteEstimation?.id?.takeIf { it.isNotBlank() }
    val resolvedMin = (remoteEstimation?.estimatedMin ?: estimation?.estimatedMin)?.takeIf { it > 0L }
    val resolvedMax = (remoteEstimation?.estimatedMax ?: estimation?.estimatedMax)?.takeIf { it > 0L }

    return ServiceRequestInsertDto(
        clientId = clientId,
        technicianId = technicianId,
        estimationId = resolvedEstimationId,
        category = resolvedCategory,
        description = resolvedDescription,
        estimatedMin = resolvedMin,
        estimatedMax = resolvedMax,
        status = ServiceStatus.PENDING
    )
}

internal fun isEstimationForeignKeyError(error: Throwable): Boolean {
    val message = error.message.orEmpty()
    return message.contains("23503") ||
        message.contains("estimation_id", ignoreCase = true) ||
        message.contains("foreign key", ignoreCase = true)
}

internal suspend fun <T> loadByIdsBestEffort(
    ids: List<String>,
    loader: suspend (List<String>) -> Map<String, T>
): Map<String, T> {
    val distinctIds = ids.distinct().filter(String::isNotBlank)
    if (distinctIds.isEmpty()) return emptyMap()
    return runCatching { loader(distinctIds) }
        .onFailure { if (it is kotlin.coroutines.cancellation.CancellationException) throw it }
        .getOrDefault(emptyMap())
}

internal suspend fun loadProfileNamesBestEffort(
    ids: List<String>,
    loader: suspend (List<String>) -> Map<String, String>
): Map<String, String> = loadByIdsBestEffort(ids, loader)

internal suspend fun loadRatingsBestEffort(
    ids: List<String>,
    loader: suspend (List<String>) -> Map<String, MapTechnicianRatingSummary>
): Map<String, MapTechnicianRatingSummary> = loadByIdsBestEffort(ids, loader)

internal fun mapActiveTechnicianRows(
    rows: List<MapTechnicianRow>,
    profileNamesById: Map<String, String>,
    ratingsById: Map<String, MapTechnicianRatingSummary> = emptyMap()
): List<MapTechnician> {
    return rows.mapNotNull { row ->
        if (!row.verificationStatus.equals("active", ignoreCase = true)) return@mapNotNull null
        val latitude = row.latitude ?: return@mapNotNull null
        val longitude = row.longitude ?: return@mapNotNull null
        if (!latitude.isFinite() || latitude !in -90.0..90.0 ||
            !longitude.isFinite() || longitude !in -180.0..180.0
        ) return@mapNotNull null

        val shopName = row.shopName.orEmpty().trim()
        val profileName = profileNamesById[row.id].orEmpty().trim()
        val specialization = row.specialization.orEmpty().trim()
        val rating = ratingsById[row.id]
        val reviewCount = rating?.reviewCount?.coerceAtLeast(0) ?: 0
        MapTechnician(
            id = row.id,
            name = profileName.ifBlank { shopName.ifBlank { "Teknisi iFixPedia" } },
            shopName = shopName.ifBlank { "Bengkel teknisi" },
            specialization = specialization.ifBlank { "Layanan servis" },
            bio = row.bio.orEmpty().trim(),
            latitude = latitude,
            longitude = longitude,
            categories = MapTechnician.categoriesFor(specialization),
            photoPath = row.photoPath?.takeIf(String::isNotBlank),
            avgRating = rating?.takeIf { reviewCount > 0 }?.avgRating,
            reviewCount = reviewCount
        )
    }
}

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
            columns = Columns.list(
                "id",
                "shop_name",
                "bio",
                "specialization",
                "latitude",
                "longitude",
                "photo_path",
                "verification_status"
            )
        ) {
            filter { eq("verification_status", "active") }
        }.decodeList<MapTechnicianRow>()

        val techIds = rows.map { it.id }
        val profileNames = loadProfileNamesBestEffort(techIds) { ids ->
            supabase.from("profiles").select(
                columns = Columns.list("id", "full_name")
            ) {
                filter { isIn("id", ids) }
            }.decodeList<MapProfileLookupRow>()
                .associate { it.id to it.fullName.orEmpty().trim() }
        }

        val ratings = loadRatingsBestEffort(techIds) { ids ->
            supabase.from("technician_public_view").select(
                columns = Columns.list("id", "avg_rating", "review_count")
            ) {
                filter { isIn("id", ids) }
            }.decodeList<MapTechnicianRatingRow>()
                .associate { row ->
                    row.id to MapTechnicianRatingSummary(
                        avgRating = row.avgRating,
                        reviewCount = row.reviewCount.toInt()
                    )
                }
        }

        return mapActiveTechnicianRows(rows, profileNames, ratings)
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

    suspend fun createServiceRequest(
        technicianId: String,
        category: String,
        description: String? = null,
        estimation: Estimation? = null
    ): String {
        require(technicianId.isNotBlank()) { "ID teknisi tidak valid." }
        val clientId = supabase.auth.currentUserOrNull()?.id?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Sesi pengguna tidak ditemukan. Silakan masuk terlebih dahulu.")

        val candidateEstimationId = estimation?.id?.takeIf { it.isNotBlank() }
        val remoteEstimation = candidateEstimationId?.let { estId ->
            runCatching {
                supabase.from("cost_estimations").select {
                    filter { eq("id", estId) }
                }.decodeSingleOrNull<CostEstimationDto>()
            }.getOrNull()
        }

        val dto = buildServiceRequestInsertDto(
            clientId = clientId,
            technicianId = technicianId,
            category = category,
            description = description,
            estimation = estimation,
            remoteEstimation = remoteEstimation
        )

        suspend fun insert(payload: ServiceRequestInsertDto): String {
            return supabase.from("service_requests").insert(payload) {
                select(columns = Columns.list("id"))
            }.decodeSingle<CreatedServiceRequestId>().id
        }

        return try {
            insert(dto)
        } catch (error: Throwable) {
            if (dto.estimationId != null && isEstimationForeignKeyError(error)) {
                insert(dto.copy(estimationId = null))
            } else {
                throw error
            }
        }
    }
}
