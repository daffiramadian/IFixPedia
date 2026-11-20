package com.ifixpedia.app.feature.service_order.domain.model

import com.ifixpedia.app.domain.model.DeviceCategory
import com.ifixpedia.app.domain.model.ServiceStatus
import com.ifixpedia.app.domain.model.VerificationStatus
import java.text.NumberFormat
import java.time.OffsetDateTime
import java.time.ZoneId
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
    else -> status
}

/** Validasi keputusan verifikasi mitra oleh admin; alasan wajib saat minta perbaikan atau tolak. */
fun validateAdminVerificationDecision(newStatus: String, reason: String?): String? {
    val normalized = newStatus.trim().lowercase(Locale.US)
    if (normalized !in setOf(VerificationStatus.ACTIVE, VerificationStatus.NEEDS_REVISION, VerificationStatus.REJECTED)) {
        return "Status keputusan verifikasi tidak valid."
    }
    val cleanReason = reason?.trim().orEmpty()
    if (normalized == VerificationStatus.NEEDS_REVISION && cleanReason.length < 5) {
        return "Alasan permintaan perbaikan wajib diisi (minimal 5 karakter)."
    }
    if (normalized == VerificationStatus.REJECTED && cleanReason.length < 5) {
        return "Alasan penolakan pendaftaran wajib diisi (minimal 5 karakter)."
    }
    return null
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
