package com.ifixpedia.app.feature.service_order.data

import com.ifixpedia.app.domain.model.ProfileDto
import com.ifixpedia.app.domain.model.Role
import com.ifixpedia.app.domain.model.ServiceStatus
import com.ifixpedia.app.domain.model.VerificationStatus
import com.ifixpedia.app.feature.chat.data.remote.dto.ChatRoomInfoDto
import com.ifixpedia.app.feature.service_order.domain.model.AdminTechnicianApplication
import com.ifixpedia.app.feature.service_order.domain.model.OrderReviewSummary
import com.ifixpedia.app.feature.service_order.domain.model.ServiceOrder
import com.ifixpedia.app.feature.service_order.domain.model.TechnicianOwnProfile
import com.ifixpedia.app.feature.service_order.domain.model.TechnicianRegistrationDraft
import com.ifixpedia.app.feature.service_order.domain.model.validateAdminVerificationDecision
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
private data class ServiceRequestRowDto(
    val id: String,
    @SerialName("client_id") val clientId: String,
    @SerialName("technician_id") val technicianId: String,
    @SerialName("estimation_id") val estimationId: String? = null,
    val category: String,
    val description: String,
    @SerialName("estimated_min") val estimatedMin: Long? = null,
    @SerialName("estimated_max") val estimatedMax: Long? = null,
    val status: String,
    @SerialName("final_price") val finalPrice: Long? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("rejection_reason") val rejectionReason: String? = null,
    @SerialName("completion_note") val completionNote: String? = null,
    @SerialName("accepted_at") val acceptedAt: String? = null,
    @SerialName("price_agreed_at") val priceAgreedAt: String? = null,
    @SerialName("device_received_at") val deviceReceivedAt: String? = null,
    @SerialName("in_progress_at") val inProgressAt: String? = null,
    @SerialName("awaiting_return_at") val awaitingReturnAt: String? = null,
    @SerialName("completed_at") val completedAt: String? = null,
    @SerialName("cancelled_at") val cancelledAt: String? = null,
    @SerialName("rejected_at") val rejectedAt: String? = null
)

@Serializable
private data class TechnicianVerificationDto(
    @SerialName("verification_status") val verificationStatus: String? = null,
    @SerialName("rejection_reason") val rejectionReason: String? = null
)

@Serializable
private data class TechnicianShopSummaryDto(
    val id: String,
    @SerialName("shop_name") val shopName: String = "",
    val address: String? = null
)

@Serializable
private data class TechnicianOwnRowDto(
    val id: String,
    @SerialName("shop_name") val shopName: String = "",
    val bio: String = "",
    val specialization: String = "",
    val address: String? = null,
    @SerialName("experience_label") val experienceLabel: String? = null,
    @SerialName("service_hours") val serviceHours: String? = null,
    @SerialName("photo_path") val photoPath: String? = null,
    @SerialName("verification_status") val verificationStatus: String = "",
    @SerialName("rejection_reason") val rejectionReason: String? = null
)

@Serializable
private data class TechnicianRatingSummaryDto(
    @SerialName("avg_rating") val avgRating: Double = 0.0,
    @SerialName("review_count") val reviewCount: Long = 0L
)

@Serializable
private data class OrderReviewRowDto(
    @SerialName("service_request_id") val serviceRequestId: String,
    val rating: Int,
    val comment: String = "",
    @SerialName("created_at") val createdAt: String? = null
)

@Serializable
private data class UpdatedOrderIdDto(val id: String)

@Serializable
private data class TechnicianRegistrationRowDto(
    val id: String,
    @SerialName("shop_name") val shopName: String = "",
    val bio: String = "",
    val specialization: String = "",
    val address: String? = null,
    @SerialName("experience_label") val experienceLabel: String? = null,
    @SerialName("service_hours") val serviceHours: String? = null,
    val latitude: Double = -7.9525,
    val longitude: Double = 112.6138,
    @SerialName("photo_path") val photoPath: String? = null,
    @SerialName("verification_status") val verificationStatus: String? = null,
    @SerialName("rejection_reason") val rejectionReason: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("reviewed_at") val reviewedAt: String? = null
)

@Serializable
private data class SimpleIdStatusDto(
    val id: String,
    val status: String = ""
)

@Serializable
private data class TechnicianInsertDto(
    val id: String,
    @SerialName("shop_name") val shopName: String,
    val bio: String,
    val specialization: String,
    val address: String,
    @SerialName("experience_label") val experienceLabel: String,
    @SerialName("service_hours") val serviceHours: String,
    val latitude: Double,
    val longitude: Double,
    @SerialName("photo_path") val photoPath: String,
    @SerialName("verification_status") val verificationStatus: String = VerificationStatus.PENDING
)

@Serializable
private data class TechnicianPrivateRowDto(
    val id: String,
    @SerialName("ktp_number") val ktpNumber: String = "",
    @SerialName("ktp_photo_path") val ktpPhotoPath: String = "",
    @SerialName("selfie_path") val selfiePath: String = ""
)

@Singleton
class ServiceOrderRepository @Inject constructor(
    private val supabase: SupabaseClient
) {
    private fun requireUserId(): String =
        supabase.auth.currentUserOrNull()?.id?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Sesi pengguna tidak ditemukan. Silakan masuk terlebih dahulu.")

    suspend fun resolveTechnicianVerificationStatus(userId: String): Pair<String?, String?> {
        if (userId.isBlank()) return null to null
        val row = supabase.from("technicians").select(
            columns = Columns.list("verification_status", "rejection_reason")
        ) {
            filter { eq("id", userId) }
        }.decodeSingleOrNull<TechnicianVerificationDto>()
        return row?.verificationStatus to row?.rejectionReason
    }

    suspend fun getClientOrders(): List<ServiceOrder> {
        val uid = requireUserId()
        val rows = supabase.from("service_requests").select {
            filter { eq("client_id", uid) }
            order("created_at", Order.DESCENDING)
        }.decodeList<ServiceRequestRowDto>()
        return enrichOrders(rows)
    }

    suspend fun getTechnicianOrders(): List<ServiceOrder> {
        val uid = requireUserId()
        val rows = supabase.from("service_requests").select {
            filter { eq("technician_id", uid) }
            order("created_at", Order.DESCENDING)
        }.decodeList<ServiceRequestRowDto>()
        return enrichOrders(rows)
    }

    suspend fun getOrderById(orderId: String): ServiceOrder? {
        require(orderId.isNotBlank()) { "ID pesanan tidak valid." }
        requireUserId()
        val row = supabase.from("service_requests").select {
            filter { eq("id", orderId) }
        }.decodeSingleOrNull<ServiceRequestRowDto>() ?: return null
        return enrichOrders(listOf(row)).firstOrNull()
    }

    suspend fun getReviewForOrder(orderId: String): OrderReviewSummary? {
        if (orderId.isBlank()) return null
        requireUserId()
        val row = supabase.from("reviews").select(
            columns = Columns.list("service_request_id", "rating", "comment", "created_at")
        ) {
            filter { eq("service_request_id", orderId) }
        }.decodeSingleOrNull<OrderReviewRowDto>() ?: return null
        return OrderReviewSummary(
            serviceRequestId = row.serviceRequestId,
            rating = row.rating,
            comment = row.comment,
            createdAt = row.createdAt
        )
    }

    suspend fun getTechnicianOwnProfile(): TechnicianOwnProfile? {
        val uid = requireUserId()
        val profile = supabase.from("profiles").select {
            filter { eq("id", uid) }
        }.decodeSingleOrNull<ProfileDto>()
        val tech = supabase.from("technicians").select(
            columns = Columns.list(
                "id",
                "shop_name",
                "bio",
                "specialization",
                "address",
                "experience_label",
                "service_hours",
                "photo_path",
                "verification_status",
                "rejection_reason"
            )
        ) {
            filter { eq("id", uid) }
        }.decodeSingleOrNull<TechnicianOwnRowDto>() ?: return null

        val rating = runCatching {
            supabase.from("technician_public_view").select(
                columns = Columns.list("avg_rating", "review_count")
            ) {
                filter { eq("id", uid) }
            }.decodeSingleOrNull<TechnicianRatingSummaryDto>()
        }.getOrNull()

        return TechnicianOwnProfile(
            id = uid,
            fullName = profile?.fullName?.ifBlank { tech.shopName } ?: tech.shopName,
            email = profile?.email ?: supabase.auth.currentUserOrNull()?.email.orEmpty(),
            phone = profile?.phone.orEmpty(),
            shopName = tech.shopName,
            bio = tech.bio,
            specialization = tech.specialization,
            address = tech.address,
            experienceLabel = tech.experienceLabel,
            serviceHours = tech.serviceHours,
            photoPath = tech.photoPath,
            verificationStatus = tech.verificationStatus,
            rejectionReason = tech.rejectionReason,
            avgRating = rating?.avgRating ?: 0.0,
            reviewCount = rating?.reviewCount?.toInt() ?: 0
        )
    }

    suspend fun getTechnicianRegistrationDraft(): TechnicianRegistrationDraft {
        val uid = requireUserId()
        val authEmail = supabase.auth.currentUserOrNull()?.email.orEmpty()
        val profile = runCatching {
            supabase.from("profiles").select {
                filter { eq("id", uid) }
            }.decodeSingleOrNull<ProfileDto>()
        }.getOrNull()

        val tech = supabase.from("technicians").select(
            columns = Columns.list(
                "id",
                "shop_name",
                "bio",
                "specialization",
                "address",
                "experience_label",
                "service_hours",
                "latitude",
                "longitude",
                "photo_path",
                "verification_status",
                "rejection_reason",
                "created_at"
            )
        ) {
            filter { eq("id", uid) }
        }.decodeSingleOrNull<TechnicianRegistrationRowDto>()

        val priv = runCatching {
            supabase.from("technician_private").select(
                columns = Columns.list("id", "ktp_number", "ktp_photo_path", "selfie_path")
            ) {
                filter { eq("id", uid) }
            }.decodeSingleOrNull<TechnicianPrivateRowDto>()
        }.getOrNull()

        return TechnicianRegistrationDraft(
            userId = uid,
            fullName = profile?.fullName.orEmpty(),
            email = profile?.email?.ifBlank { authEmail } ?: authEmail,
            phone = profile?.phone.orEmpty(),
            shopName = tech?.shopName.orEmpty(),
            bio = tech?.bio.orEmpty(),
            specialization = tech?.specialization.orEmpty(),
            address = tech?.address.orEmpty(),
            experienceLabel = tech?.experienceLabel.orEmpty(),
            serviceHours = tech?.serviceHours.orEmpty(),
            latitude = tech?.latitude ?: -7.9525,
            longitude = tech?.longitude ?: 112.6138,
            photoPath = tech?.photoPath.orEmpty(),
            ktpNumber = priv?.ktpNumber.orEmpty(),
            ktpPhotoPath = priv?.ktpPhotoPath.orEmpty(),
            selfiePath = priv?.selfiePath.orEmpty(),
            verificationStatus = tech?.verificationStatus,
            rejectionReason = tech?.rejectionReason,
            createdAt = tech?.createdAt
        )
    }

    suspend fun submitTechnicianRegistration(
        draft: TechnicianRegistrationDraft,
        existingVerificationStatus: String?
    ) {
        val uid = requireUserId()
        val cleanName = draft.fullName.trim()
        val cleanPhone = draft.phone.filter { it.isDigit() }
        val cleanNik = draft.ktpNumber.filter { it.isDigit() }
        val cleanShop = draft.shopName.trim()
        val cleanBio = draft.bio.trim()
        val cleanSpec = draft.specialization.trim()
        val cleanAddress = draft.address.trim()
        val cleanExp = draft.experienceLabel.trim()
        val cleanHours = draft.serviceHours.trim()

        val existingProfile = runCatching {
            supabase.from("profiles").select {
                filter { eq("id", uid) }
            }.decodeSingleOrNull<ProfileDto>()
        }.getOrNull()

        if (existingProfile != null) {
            supabase.from("profiles").update(
                {
                    set("full_name", cleanName)
                    set("phone", cleanPhone)
                }
            ) {
                filter { eq("id", uid) }
            }
        } else {
            val email = draft.email.ifBlank { supabase.auth.currentUserOrNull()?.email.orEmpty() }
            supabase.from("profiles").upsert(
                ProfileDto(
                    id = uid,
                    fullName = cleanName,
                    email = email,
                    phone = cleanPhone,
                    role = Role.TEKNISI
                )
            )
        }

        val currentStatus = existingVerificationStatus ?: resolveTechnicianVerificationStatus(uid).first
        check(!currentStatus.equals(VerificationStatus.ACTIVE, ignoreCase = true)) {
            "Akun mitra sudah aktif. Gunakan Pengajuan Perubahan Profil untuk memperbarui data."
        }

        if (currentStatus == null) {
            supabase.from("technicians").insert(
                TechnicianInsertDto(
                    id = uid,
                    shopName = cleanShop,
                    bio = cleanBio,
                    specialization = cleanSpec,
                    address = cleanAddress,
                    experienceLabel = cleanExp,
                    serviceHours = cleanHours,
                    latitude = draft.latitude,
                    longitude = draft.longitude,
                    photoPath = draft.photoPath,
                    verificationStatus = VerificationStatus.PENDING
                )
            )
        } else {
            supabase.from("technicians").update(
                {
                    set("shop_name", cleanShop)
                    set("bio", cleanBio)
                    set("specialization", cleanSpec)
                    set("address", cleanAddress)
                    set("experience_label", cleanExp)
                    set("service_hours", cleanHours)
                    set("latitude", draft.latitude)
                    set("longitude", draft.longitude)
                    set("photo_path", draft.photoPath)
                }
            ) {
                filter { eq("id", uid) }
            }
        }

        supabase.from("technician_private").upsert(
            TechnicianPrivateRowDto(
                id = uid,
                ktpNumber = cleanNik,
                ktpPhotoPath = draft.ktpPhotoPath,
                selfiePath = draft.selfiePath
            )
        )

        if (currentStatus.equals(VerificationStatus.NEEDS_REVISION, ignoreCase = true) ||
            currentStatus.equals(VerificationStatus.REJECTED, ignoreCase = true)
        ) {
            supabase.postgrest.rpc("resubmit_technician_application")
        }
    }

    suspend fun getAllOrdersForAdmin(): List<ServiceOrder> {
        requireUserId()
        val rows = supabase.from("service_requests").select {
            order("created_at", Order.DESCENDING)
        }.decodeList<ServiceRequestRowDto>()
        return enrichOrders(rows)
    }

    suspend fun getAdminTechnicianApplications(): List<AdminTechnicianApplication> {
        requireUserId()
        val rows = supabase.from("technicians").select(
            columns = Columns.list(
                "id",
                "shop_name",
                "bio",
                "specialization",
                "address",
                "experience_label",
                "service_hours",
                "latitude",
                "longitude",
                "photo_path",
                "verification_status",
                "rejection_reason",
                "created_at",
                "reviewed_at"
            )
        ) {
            order("created_at", Order.DESCENDING)
        }.decodeList<TechnicianRegistrationRowDto>()
        if (rows.isEmpty()) return emptyList()

        val techIds = rows.map { it.id }.distinct()
        val profileMap = runCatching {
            supabase.from("profiles").select {
                filter { isIn("id", techIds) }
            }.decodeList<ProfileDto>().associateBy { it.id }
        }.getOrDefault(emptyMap())

        val privateMap = runCatching {
            supabase.from("technician_private").select(
                columns = Columns.list("id", "ktp_number", "ktp_photo_path", "selfie_path")
            ) {
                filter { isIn("id", techIds) }
            }.decodeList<TechnicianPrivateRowDto>().associateBy { it.id }
        }.getOrDefault(emptyMap())

        return rows.map { row ->
            val profile = profileMap[row.id]
            val priv = privateMap[row.id]
            AdminTechnicianApplication(
                id = row.id,
                fullName = profile?.fullName?.ifBlank { row.shopName } ?: row.shopName,
                email = profile?.email.orEmpty(),
                phone = profile?.phone.orEmpty(),
                shopName = row.shopName,
                bio = row.bio,
                specialization = row.specialization,
                address = row.address.orEmpty(),
                experienceLabel = row.experienceLabel.orEmpty(),
                serviceHours = row.serviceHours.orEmpty(),
                latitude = row.latitude,
                longitude = row.longitude,
                photoPath = row.photoPath.orEmpty(),
                ktpNumber = priv?.ktpNumber.orEmpty(),
                ktpPhotoPath = priv?.ktpPhotoPath.orEmpty(),
                selfiePath = priv?.selfiePath.orEmpty(),
                verificationStatus = row.verificationStatus ?: VerificationStatus.PENDING,
                rejectionReason = row.rejectionReason,
                createdAt = row.createdAt,
                reviewedAt = row.reviewedAt
            )
        }
    }

    suspend fun getAdminExtraCounts(): Pair<Int, Int> {
        requireUserId()
        val pendingChanges = runCatching {
            supabase.from("profile_change_requests").select(
                columns = Columns.list("id", "status")
            ) {
                filter { eq("status", "pending") }
            }.decodeList<SimpleIdStatusDto>().size
        }.getOrDefault(0)

        val newReports = runCatching {
            supabase.from("reports").select(
                columns = Columns.list("id", "status")
            ) {
                filter { eq("status", "new") }
            }.decodeList<SimpleIdStatusDto>().size
        }.getOrDefault(0)

        return pendingChanges to newReports
    }

    suspend fun setTechnicianVerificationStatus(
        technicianId: String,
        newStatus: String,
        reason: String? = null
    ) {
        require(technicianId.isNotBlank()) { "ID mitra teknisi tidak valid." }
        val validationError = validateAdminVerificationDecision(newStatus, reason)
        require(validationError == null) { validationError!! }
        requireUserId()

        val cleanReason = reason?.trim()?.takeIf { it.isNotBlank() }
        supabase.postgrest.rpc(
            function = "set_technician_status",
            parameters = buildJsonObject {
                put("p_id", technicianId)
                put("p_status", newStatus.lowercase(Locale.US))
                if (cleanReason != null) put("p_reason", cleanReason)
            }
        )
    }

    suspend fun cancelOrder(orderId: String, reason: String? = null) {
        updateOrderStatus(
            orderId = orderId,
            newStatus = ServiceStatus.CANCELLED,
            rejectionReason = reason
        )
    }

    suspend fun acceptOrder(orderId: String) {
        updateOrderStatus(
            orderId = orderId,
            newStatus = ServiceStatus.NEGOTIATING
        )
    }

    suspend fun rejectOrder(orderId: String, reason: String? = null) {
        updateOrderStatus(
            orderId = orderId,
            newStatus = ServiceStatus.REJECTED,
            rejectionReason = reason
        )
    }

    suspend fun markDeviceReceived(orderId: String) {
        updateOrderStatus(
            orderId = orderId,
            newStatus = ServiceStatus.DEVICE_RECEIVED
        )
    }

    suspend fun startWork(orderId: String) {
        updateOrderStatus(
            orderId = orderId,
            newStatus = ServiceStatus.IN_PROGRESS
        )
    }

    suspend fun markAwaitingReturn(orderId: String, completionNote: String? = null) {
        updateOrderStatus(
            orderId = orderId,
            newStatus = ServiceStatus.AWAITING_RETURN,
            completionNote = completionNote
        )
    }

    suspend fun markCompleted(orderId: String, completionNote: String? = null) {
        updateOrderStatus(
            orderId = orderId,
            newStatus = ServiceStatus.COMPLETED,
            completionNote = completionNote
        )
    }

    private suspend fun updateOrderStatus(
        orderId: String,
        newStatus: String,
        rejectionReason: String? = null,
        completionNote: String? = null
    ) {
        require(orderId.isNotBlank()) { "ID pesanan tidak valid." }
        requireUserId()

        val cleanRejection = rejectionReason?.trim()?.takeIf { it.isNotBlank() }
        val cleanCompletion = completionNote?.trim()?.takeIf { it.isNotBlank() }

        val updated = supabase.from("service_requests").update(
            {
                set("status", newStatus)
                if (cleanRejection != null) {
                    set("rejection_reason", cleanRejection)
                }
                if (cleanCompletion != null) {
                    set("completion_note", cleanCompletion)
                }
            }
        ) {
            select(columns = Columns.list("id"))
            filter { eq("id", orderId) }
        }.decodeList<UpdatedOrderIdDto>()

        check(updated.isNotEmpty()) {
            "Status pesanan tidak dapat diperbarui. Periksa hak akses dan status terkini."
        }
    }

    private suspend fun enrichOrders(rows: List<ServiceRequestRowDto>): List<ServiceOrder> {
        if (rows.isEmpty()) return emptyList()

        val roomInfoMap = runCatching {
            supabase.from("chat_room_info_view").select {
                filter {
                    isIn("id", rows.map { it.id })
                }
            }.decodeList<ChatRoomInfoDto>().associateBy { it.id }
        }.getOrDefault(emptyMap())

        val techIds = rows.map { it.technicianId }.distinct()
        val missingIds = rows.filter { roomInfoMap[it.id] == null }
            .flatMap { listOf(it.clientId, it.technicianId) }
            .distinct()
        val profileMap = if (missingIds.isNotEmpty()) {
            runCatching {
                supabase.from("profiles").select {
                    filter { isIn("id", missingIds) }
                }.decodeList<ProfileDto>().associateBy { it.id }
            }.getOrDefault(emptyMap())
        } else {
            emptyMap()
        }
        val shopMap = runCatching {
            supabase.from("technicians").select(
                columns = Columns.list("id", "shop_name", "address")
            ) {
                filter {
                    isIn("id", techIds)
                }
            }.decodeList<TechnicianShopSummaryDto>().associateBy { it.id }
        }.getOrDefault(emptyMap())

        return rows.map { row ->
            val room = roomInfoMap[row.id]
            val shop = shopMap[row.technicianId]
            val fallbackShopName = room?.partnerStatus
                ?.substringBefore(" • ")
                ?.trim()
                ?.takeIf { it.isNotBlank() }
                .orEmpty()
            val resolvedClientName = room?.clientName?.takeIf { it.isNotBlank() }
                ?: profileMap[row.clientId]?.fullName?.takeIf { it.isNotBlank() }
                ?: "Klien"
            val resolvedTechnicianName = room?.technicianName?.takeIf { it.isNotBlank() }
                ?: profileMap[row.technicianId]?.fullName?.takeIf { it.isNotBlank() }
                ?: "Teknisi"

            ServiceOrder(
                id = row.id,
                orderCode = room?.orderCode?.takeIf { it.isNotBlank() }
                    ?: "IFX-${row.id.take(6).uppercase(Locale.US)}",
                clientId = row.clientId,
                technicianId = row.technicianId,
                clientName = resolvedClientName,
                technicianName = resolvedTechnicianName,
                shopName = shop?.shopName?.takeIf { it.isNotBlank() }
                    ?: fallbackShopName.ifBlank { "Bengkel Mitra" },
                shopAddress = shop?.address?.takeIf { it.isNotBlank() },
                category = row.category,
                description = row.description,
                estimatedMin = row.estimatedMin,
                estimatedMax = row.estimatedMax,
                status = row.status,
                finalPrice = row.finalPrice,
                rejectionReason = row.rejectionReason,
                completionNote = row.completionNote,
                createdAt = row.createdAt,
                acceptedAt = row.acceptedAt,
                priceAgreedAt = row.priceAgreedAt,
                deviceReceivedAt = row.deviceReceivedAt,
                inProgressAt = row.inProgressAt,
                awaitingReturnAt = row.awaitingReturnAt,
                completedAt = row.completedAt,
                cancelledAt = row.cancelledAt,
                rejectedAt = row.rejectedAt
            )
        }
    }
}
