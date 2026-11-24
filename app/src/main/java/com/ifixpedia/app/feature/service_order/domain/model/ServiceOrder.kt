package com.ifixpedia.app.feature.service_order.domain.model

import com.ifixpedia.app.domain.model.DeviceCategory
import com.ifixpedia.app.domain.model.ServiceStatus
import com.ifixpedia.app.domain.model.VerificationStatus
import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class OrderFilterGroup {
    WAITING,
    ACTIVE,
    FINISHED
}

data class ServiceOrder(
    val id: String,
    val orderCode: String = "IFX-${id.take(6).uppercase(Locale.US)}",
    val clientId: String,
    val technicianId: String,
    val clientName: String = "",
    val technicianName: String = "",
    val shopName: String = "",
    val shopAddress: String? = null,
    val category: String,
    val description: String,
    val estimatedMin: Long? = null,
    val estimatedMax: Long? = null,
    val status: String,
    val finalPrice: Long? = null,
    val rejectionReason: String? = null,
    val completionNote: String? = null,
    val createdAt: String? = null,
    val acceptedAt: String? = null,
    val priceAgreedAt: String? = null,
    val deviceReceivedAt: String? = null,
    val inProgressAt: String? = null,
    val awaitingReturnAt: String? = null,
    val completedAt: String? = null,
    val cancelledAt: String? = null,
    val rejectedAt: String? = null
) {
    val isChatActive: Boolean
        get() = status !in setOf(
            ServiceStatus.PENDING,
            ServiceStatus.CANCELLED,
            ServiceStatus.REJECTED
        )

    val filterGroup: OrderFilterGroup
        get() = when (status) {
            ServiceStatus.PENDING -> OrderFilterGroup.WAITING
            ServiceStatus.NEGOTIATING,
            ServiceStatus.PRICE_AGREED,
            ServiceStatus.DEVICE_RECEIVED,
            ServiceStatus.IN_PROGRESS,
            ServiceStatus.AWAITING_RETURN -> OrderFilterGroup.ACTIVE
            ServiceStatus.COMPLETED,
            ServiceStatus.REJECTED,
            ServiceStatus.CANCELLED -> OrderFilterGroup.FINISHED
            else -> OrderFilterGroup.WAITING
        }

    val categoryLabel: String
        get() = if (category.equals(DeviceCategory.HP, ignoreCase = true)) "HP" else "Laptop"
}

data class OrderReviewSummary(
    val serviceRequestId: String,
    val rating: Int,
    val comment: String,
    val createdAt: String? = null
)

data class TechnicianOwnProfile(
    val id: String,
    val fullName: String,
    val email: String,
    val phone: String,
    val shopName: String,
    val bio: String,
    val specialization: String,
    val address: String?,
    val experienceLabel: String?,
    val serviceHours: String?,
    val photoPath: String?,
    val latitude: Double = -7.9525,
    val longitude: Double = 112.6138,
    val verificationStatus: String,
    val rejectionReason: String?,
    val avgRating: Double,
    val reviewCount: Int
)

fun serviceStatusLabel(status: String): String = when (status) {
    ServiceStatus.PENDING -> "Menunggu Konfirmasi"
    ServiceStatus.CANCELLED -> "Dibatalkan"
    ServiceStatus.REJECTED -> "Ditolak"
    ServiceStatus.NEGOTIATING -> "Negosiasi Harga"
    ServiceStatus.PRICE_AGREED -> "Harga Disepakati"
    ServiceStatus.DEVICE_RECEIVED -> "Perangkat Diterima"
    ServiceStatus.IN_PROGRESS -> "Sedang Dikerjakan"
    ServiceStatus.AWAITING_RETURN -> "Menunggu Pengembalian"
    ServiceStatus.COMPLETED -> "Selesai"
    else -> status
}

fun formatOrderTimestamp(iso: String?): String {
    if (iso.isNullOrBlank()) return ""
    return runCatching {
        val odt = OffsetDateTime.parse(iso.trim())
        val local = odt.atZoneSameInstant(ZoneId.systemDefault())
        local.format(DateTimeFormatter.ofPattern("d MMM yyyy · HH.mm", Locale.forLanguageTag("id-ID")))
    }.getOrDefault("")
}

fun formatOrderRupiah(amount: Long): String {
    val formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID")).apply {
        maximumFractionDigits = 0
    }
    return "Rp${formatter.format(amount)}"
}

fun formatCompactRupiah(amount: Long): String {
    if (amount >= 1_000_000L && amount % 10_000L == 0L) {
        val hundredsOfThousands = amount / 10_000L
        val wholeMillions = hundredsOfThousands / 100L
        val remainder = (hundredsOfThousands % 100L).toInt()
        val formatted = when {
            remainder == 0 -> wholeMillions.toString()
            remainder % 10 == 0 -> "$wholeMillions,${remainder / 10}"
            else -> "$wholeMillions,${remainder.toString().padStart(2, '0')}"
        }
        return "Rp$formatted jt"
    }
    if (amount >= 100_000L && amount % 1_000L == 0L) {
        return "Rp${amount / 1_000L} rb"
    }
    return formatOrderRupiah(amount)
}

/** Draft data pendaftaran mitra teknisi dari gabungan profiles, technicians, dan technician_private. */
data class TechnicianRegistrationDraft(
    val userId: String,
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val shopName: String = "",
    val bio: String = "",
    val specialization: String = "",
    val address: String = "",
    val experienceLabel: String = "",
    val serviceHours: String = "",
    val latitude: Double = -7.9525,
    val longitude: Double = 112.6138,
    val photoPath: String = "",
    val ktpNumber: String = "",
    val ktpPhotoPath: String = "",
    val selfiePath: String = "",
    val verificationStatus: String? = null,
    val rejectionReason: String? = null,
    val createdAt: String? = null
)

fun formatSpecializationSelection(laptopSelected: Boolean, hpSelected: Boolean): String = when {
    laptopSelected && hpSelected -> "Laptop & HP"
    laptopSelected -> "Laptop"
    hpSelected -> "HP"
    else -> ""
}

fun parseSpecializationSelection(raw: String): Pair<Boolean, Boolean> {
    val hasLaptop = raw.contains("laptop", ignoreCase = true)
    val hasHp = raw.contains("hp", ignoreCase = true) ||
        raw.contains("handphone", ignoreCase = true) ||
        raw.contains("smartphone", ignoreCase = true)
    return hasLaptop to hasHp
}

/** Validasi langkah 1 sampai 5 pendaftaran mitra teknisi; mengembalikan pesan error atau null jika valid. */
fun validateTechnicianOnboardingStep(
    step: Int,
    fullName: String,
    phone: String,
    hasProfilePhoto: Boolean,
    hasSelfiePhoto: Boolean,
    ktpNumber: String,
    hasKtpPhoto: Boolean,
    shopName: String,
    bio: String,
    experienceLabel: String,
    laptopSelected: Boolean,
    hpSelected: Boolean,
    serviceHours: String,
    address: String,
    latitude: Double,
    longitude: Double,
    agreedDeclaration: Boolean
): String? {
    fun validateStep1(): String? {
        if (fullName.trim().length < 3) return "Nama lengkap sesuai KTP wajib diisi (minimal 3 karakter)."
        val phoneDigits = phone.filter { it.isDigit() }
        if (phoneDigits.length !in 10..13) return "Nomor telepon wajib 10–13 digit angka."
        if (!hasProfilePhoto) return "Foto profil wajib dipilih."
        if (!hasSelfiePhoto) return "Foto selfie verifikasi wajib dipilih."
        return null
    }

    fun validateStep2(): String? {
        val nikDigits = ktpNumber.filter { it.isDigit() }
        if (nikDigits.length != 16) return "Nomor NIK / KTP wajib tepat 16 digit angka."
        if (!hasKtpPhoto) return "Foto KTP wajib dipilih."
        return null
    }

    fun validateStep3(): String? {
        if (shopName.trim().length < 3) return "Nama bengkel wajib diisi (minimal 3 karakter)."
        if (bio.trim().length < 10) return "Deskripsi profesional wajib diisi (minimal 10 karakter)."
        if (experienceLabel.trim().isBlank()) return "Pengalaman perbaikan wajib diisi."
        if (!laptopSelected && !hpSelected) return "Pilih minimal satu spesialisasi servis."
        if (serviceHours.trim().isBlank()) return "Jam layanan wajib diisi."
        return null
    }

    fun validateStep4(): String? {
        if (address.trim().length < 8) return "Alamat lengkap bengkel wajib diisi (minimal 8 karakter)."
        val validCoords = latitude.isFinite() &&
            longitude.isFinite() &&
            latitude in -90.0..90.0 &&
            longitude in -180.0..180.0 &&
            !(latitude == 0.0 && longitude == 0.0)
        if (!validCoords) return "Titik koordinat lokasi bengkel belum valid."
        return null
    }

    return when (step) {
        1 -> validateStep1()
        2 -> validateStep2()
        3 -> validateStep3()
        4 -> validateStep4()
        5 -> validateStep1()
            ?: validateStep2()
            ?: validateStep3()
            ?: validateStep4()
            ?: if (!agreedDeclaration) "Centang pernyataan kebenaran informasi sebelum mengirim pendaftaran." else null
        else -> "Langkah pendaftaran tidak dikenal."
    }
}

/** Data pengajuan mitra teknisi untuk layar verifikasi admin. */
data class AdminTechnicianApplication(
    val id: String,
    val referenceCode: String = "REG-${id.take(6).uppercase(Locale.US)}",
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val shopName: String = "",
    val bio: String = "",
    val specialization: String = "",
    val address: String = "",
    val experienceLabel: String = "",
    val serviceHours: String = "",
    val latitude: Double = -7.9525,
    val longitude: Double = 112.6138,
    val photoPath: String = "",
    val ktpNumber: String = "",
    val ktpPhotoPath: String = "",
    val selfiePath: String = "",
    val verificationStatus: String = VerificationStatus.PENDING,
    val rejectionReason: String? = null,
    val createdAt: String? = null,
    val reviewedAt: String? = null
)

data class AdminDashboardCounts(
    val pendingTechniciansCount: Int = 0,
    val pendingProfileChangesCount: Int = 0,
    val activeServicesCount: Int = 0,
    val newReportsCount: Int = 0
)

fun verificationStatusLabel(status: String): String = when (status.lowercase(Locale.US)) {
    VerificationStatus.PENDING -> "Menunggu"
    VerificationStatus.NEEDS_REVISION -> "Perlu Perbaikan"
    VerificationStatus.ACTIVE -> "Disetujui"
    VerificationStatus.REJECTED -> "Ditolak"
    VerificationStatus.SUSPENDED -> "Dinonaktifkan"
    else -> status
}

/** Validasi keputusan verifikasi mitra oleh admin; alasan wajib saat minta perbaikan, tolak, atau nonaktifkan. */
fun validateAdminVerificationDecision(newStatus: String, reason: String?): String? {
    val normalized = newStatus.trim().lowercase(Locale.US)
    if (normalized !in setOf(
            VerificationStatus.ACTIVE,
            VerificationStatus.NEEDS_REVISION,
            VerificationStatus.REJECTED,
            VerificationStatus.SUSPENDED
        )
    ) {
        return "Status keputusan verifikasi tidak valid."
    }
    val cleanReason = reason?.trim().orEmpty()
    if (normalized == VerificationStatus.NEEDS_REVISION && cleanReason.length < 5) {
        return "Alasan permintaan perbaikan wajib diisi (minimal 5 karakter)."
    }
    if (normalized == VerificationStatus.REJECTED && cleanReason.length < 5) {
        return "Alasan penolakan pendaftaran wajib diisi (minimal 5 karakter)."
    }
    if (normalized == VerificationStatus.SUSPENDED && cleanReason.length < 5) {
        return "Alasan penonaktifan mitra wajib diisi (minimal 5 karakter)."
    }
    return null
}

/** Validasi transisi status verifikasi agar keputusan admin konsisten dengan state saat ini. */
fun validateAdminVerificationTransition(
    currentStatus: String,
    newStatus: String,
    reason: String?
): String? {
    val current = currentStatus.trim().lowercase(Locale.US)
    val target = newStatus.trim().lowercase(Locale.US)
    val allowedTargets = when (current) {
        VerificationStatus.PENDING -> setOf(
            VerificationStatus.ACTIVE,
            VerificationStatus.NEEDS_REVISION,
            VerificationStatus.REJECTED
        )
        VerificationStatus.ACTIVE -> setOf(VerificationStatus.SUSPENDED)
        VerificationStatus.SUSPENDED -> setOf(VerificationStatus.ACTIVE)
        else -> emptySet()
    }
    if (target !in allowedTargets) {
        return "Status mitra saat ini (${verificationStatusLabel(current)}) tidak dapat diubah ke ${verificationStatusLabel(target)}."
    }
    return validateAdminVerificationDecision(target, reason)
}

fun filterAdminTechnicians(
    items: List<AdminTechnicianApplication>,
    statusFilter: String?,
    query: String
): List<AdminTechnicianApplication> {
    val cleanStatus = statusFilter?.trim().orEmpty()
    val cleanQuery = query.trim()
    return items.filter { item ->
        val matchesStatus = cleanStatus.isBlank() ||
            cleanStatus.equals("ALL", ignoreCase = true) ||
            item.verificationStatus.equals(cleanStatus, ignoreCase = true)
        if (!matchesStatus) return@filter false
        if (cleanQuery.isBlank()) return@filter true
        listOf(
            item.fullName,
            item.shopName,
            item.specialization,
            item.address,
            item.referenceCode,
            item.email
        ).any { field -> field.contains(cleanQuery, ignoreCase = true) }
    }
}

fun filterAdminOrders(
    orders: List<ServiceOrder>,
    filterKey: String,
    query: String
): List<ServiceOrder> {
    val key = filterKey.trim().uppercase(Locale.US)
    val cleanQuery = query.trim()
    return orders.filter { order ->
        val matchesFilter = when (key) {
            "WAITING" -> order.status == ServiceStatus.PENDING
            "ACTIVE" -> order.filterGroup == OrderFilterGroup.ACTIVE
            "COMPLETED" -> order.status == ServiceStatus.COMPLETED
            "CANCELLED" -> order.status == ServiceStatus.CANCELLED || order.status == ServiceStatus.REJECTED
            else -> true
        }
        if (!matchesFilter) return@filter false
        if (cleanQuery.isBlank()) return@filter true
        listOf(
            order.orderCode,
            order.clientName,
            order.technicianName,
            order.shopName,
            order.description,
            order.categoryLabel
        ).any { field -> field.contains(cleanQuery, ignoreCase = true) }
    }
}

/** Usulan jadwal pertemuan berbasis teks antara teknisi dan klien pada status price_agreed. */
data class MeetingOffer(
    val id: String,
    val serviceRequestId: String,
    val proposedBy: String,
    val meetingDate: String,
    val meetingTime: String,
    val locationText: String,
    val note: String? = null,
    val status: String = "pending",
    val respondedAt: String? = null,
    val createdAt: String? = null
)

fun meetingOfferStatusLabel(status: String): String = when (status.lowercase(Locale.US)) {
    "pending" -> "Menunggu Konfirmasi Klien"
    "accepted" -> "Jadwal Disepakati"
    "rejected" -> "Perlu Diskusi Ulang"
    else -> status
}

fun meetingOfferBadgeLabel(status: String): String = when (status.lowercase(Locale.US)) {
    "pending" -> "Menunggu"
    "accepted" -> "Disepakati"
    "rejected" -> "Diskusi Ulang"
    else -> status
}

fun canTechnicianMarkDeviceReceived(
    orderStatus: String,
    latestMeetingOfferStatus: String?
): Boolean = orderStatus == ServiceStatus.PRICE_AGREED &&
    latestMeetingOfferStatus.equals("accepted", ignoreCase = true)

fun todayStartUtcMillis(today: LocalDate = LocalDate.now(ZoneId.systemDefault())): Long =
    today.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

fun isSelectableMeetingDateUtcMillis(
    utcTimeMillis: Long,
    minUtcStartMillis: Long = todayStartUtcMillis()
): Boolean = utcTimeMillis >= minUtcStartMillis

fun formatMeetingDateUtcMillis(utcTimeMillis: Long): String {
    val date = Instant.ofEpochMilli(utcTimeMillis).atZone(ZoneOffset.UTC).toLocalDate()
    return date.format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.forLanguageTag("id-ID")))
}

fun formatMeetingTime24h(hour: Int, minute: Int): String =
    String.format(Locale.US, "%02d.%02d WIB", hour.coerceIn(0, 23), minute.coerceIn(0, 59))

fun parseIsoTimestampMillis(iso: String?): Long {
    if (iso.isNullOrBlank()) return 0L
    return runCatching { OffsetDateTime.parse(iso.trim()).toInstant().toEpochMilli() }.getOrDefault(0L)
}

fun validateMeetingOfferInput(
    meetingDate: String,
    meetingTime: String,
    locationText: String
): String? {
    if (meetingDate.trim().length < 4) return "Tanggal pertemuan wajib diisi (contoh: 22 Nov 2026)."
    if (meetingTime.trim().length < 4) return "Waktu pertemuan wajib diisi (contoh: 10.00 WIB)."
    if (locationText.trim().length < 5) return "Lokasi atau alamat pertemuan wajib diisi (minimal 5 karakter)."
    return null
}

/** Pengajuan perubahan profil mitra aktif yang memerlukan moderasi admin. */
data class ProfileChangeRequestItem(
    val id: String,
    val referenceCode: String = "UPD-${id.take(6).uppercase(Locale.US)}",
    val technicianId: String,
    val technicianName: String = "",
    val shopName: String = "",
    val changeSummary: String,
    val oldValues: Map<String, String> = emptyMap(),
    val newValues: Map<String, String> = emptyMap(),
    val status: String = "pending",
    val rejectionReason: String? = null,
    val createdAt: String? = null,
    val reviewedAt: String? = null
)

fun profileChangeStatusLabel(status: String): String = when (status.lowercase(Locale.US)) {
    "pending" -> "Menunggu Persetujuan"
    "approved" -> "Disetujui"
    "rejected" -> "Ditolak"
    else -> status
}

fun profileFieldDisplayName(key: String): String = when (key) {
    "shop_name" -> "Nama bengkel"
    "bio" -> "Deskripsi profesional"
    "specialization" -> "Spesialisasi"
    "address" -> "Alamat bengkel"
    "latitude" -> "Latitude bengkel"
    "longitude" -> "Longitude bengkel"
    "experience_label" -> "Pengalaman"
    "service_hours" -> "Jam layanan"
    else -> key
}

data class ProfileChangeDiff(
    val changeSummary: String,
    val oldValues: Map<String, String>,
    val newValues: Map<String, String>
)

fun buildProfileChangeDiff(
    current: TechnicianOwnProfile,
    shopName: String,
    bio: String,
    specialization: String,
    address: String,
    experienceLabel: String,
    serviceHours: String,
    latitude: Double,
    longitude: Double
): ProfileChangeDiff {
    val candidates = listOf(
        Triple("shop_name", current.shopName.trim(), shopName.trim()),
        Triple("bio", current.bio.trim(), bio.trim()),
        Triple("specialization", current.specialization.trim(), specialization.trim()),
        Triple("address", current.address.orEmpty().trim(), address.trim()),
        Triple("experience_label", current.experienceLabel.orEmpty().trim(), experienceLabel.trim()),
        Triple("service_hours", current.serviceHours.orEmpty().trim(), serviceHours.trim()),
        Triple("latitude", current.latitude.toString(), latitude.toString()),
        Triple("longitude", current.longitude.toString(), longitude.toString())
    )
    val oldMap = linkedMapOf<String, String>()
    val newMap = linkedMapOf<String, String>()
    candidates.forEach { (key, oldVal, newVal) ->
        if (oldVal != newVal) {
            oldMap[key] = oldVal
            newMap[key] = newVal
        }
    }
    val summary = if (newMap.isEmpty()) {
        ""
    } else {
        "Perubahan " + newMap.keys.joinToString(", ") { profileFieldDisplayName(it).lowercase(Locale.US) }
    }
    return ProfileChangeDiff(changeSummary = summary, oldValues = oldMap, newValues = newMap)
}

fun validateProfileChangeDiff(
    diff: ProfileChangeDiff,
    shopName: String,
    bio: String,
    specialization: String,
    address: String,
    experienceLabel: String,
    serviceHours: String,
    latitude: Double,
    longitude: Double
): String? {
    if (shopName.trim().length < 3) return "Nama bengkel minimal 3 karakter."
    if (bio.trim().length < 10) return "Deskripsi profesional minimal 10 karakter."
    if (specialization.trim().isBlank()) return "Spesialisasi wajib diisi."
    if (address.trim().length < 8) return "Alamat bengkel minimal 8 karakter."
    if (experienceLabel.trim().isBlank()) return "Pengalaman wajib diisi."
    if (serviceHours.trim().isBlank()) return "Jam layanan wajib diisi."
    if (!latitude.isFinite() || latitude !in -90.0..90.0) return "Latitude lokasi bengkel tidak valid."
    if (!longitude.isFinite() || longitude !in -180.0..180.0) return "Longitude lokasi bengkel tidak valid."
    if (diff.newValues.isEmpty()) return "Belum ada perubahan data dibanding profil saat ini."
    return null
}

fun validateProfileChangeReview(decision: String, reason: String?): String? {
    val norm = decision.trim().lowercase(Locale.US)
    if (norm !in setOf("approved", "rejected")) return "Keputusan harus approved atau rejected."
    if (norm == "rejected" && reason?.trim().orEmpty().length < 5) {
        return "Alasan penolakan perubahan profil wajib diisi (minimal 5 karakter)."
    }
    return null
}

/** Laporan kendala servis yang dikirim klien/teknisi dan ditinjau admin. */
data class ServiceReportItem(
    val id: String,
    val reportCode: String = "LAP-${id.take(6).uppercase(Locale.US)}",
    val serviceRequestId: String,
    val orderCode: String = "IFX-${serviceRequestId.take(6).uppercase(Locale.US)}",
    val reporterId: String,
    val reporterName: String = "Pengguna",
    val partnerSummary: String = "",
    val title: String,
    val description: String,
    val reportedMessageExcerpt: String? = null,
    val status: String = "new",
    val adminNote: String? = null,
    val createdAt: String? = null,
    val reviewedAt: String? = null
)

fun reportStatusLabel(status: String): String = when (status.lowercase(Locale.US)) {
    "new" -> "Baru"
    "in_review" -> "Dalam Peninjauan"
    "resolved" -> "Selesai"
    "rejected" -> "Ditolak"
    else -> status
}

fun validateReportSubmission(title: String, description: String): String? {
    if (title.trim().length < 4) return "Judul kendala wajib diisi (minimal 4 karakter)."
    if (description.trim().length < 10) return "Deskripsi kendala wajib diisi (minimal 10 karakter)."
    return null
}

fun validateAdminReportModeration(newStatus: String, adminNote: String?): String? {
    val norm = newStatus.trim().lowercase(Locale.US)
    if (norm !in setOf("in_review", "resolved", "rejected")) {
        return "Status tindak lanjut laporan tidak valid."
    }
    val cleanNote = adminNote?.trim().orEmpty()
    if (norm == "rejected" && cleanNote.length < 5) {
        return "Alasan penolakan laporan wajib diisi (minimal 5 karakter)."
    }
    if (norm == "resolved" && cleanNote.length < 5) {
        return "Catatan penyelesaian laporan wajib diisi (minimal 5 karakter)."
    }
    return null
}

/** Notifikasi in-app dari tabel public.notifications. */
data class AppNotificationItem(
    val id: String,
    val category: String,
    val title: String,
    val body: String,
    val relatedEntityType: String? = null,
    val relatedEntityId: String? = null,
    val isRead: Boolean = false,
    val createdAt: String? = null
)
