package com.ifixpedia.app.feature.service_order

import com.ifixpedia.app.domain.model.VerificationStatus
import com.ifixpedia.app.feature.service_order.domain.model.TechnicianOwnProfile
import com.ifixpedia.app.feature.service_order.domain.model.buildProfileChangeDiff
import com.ifixpedia.app.feature.service_order.domain.model.meetingOfferStatusLabel
import com.ifixpedia.app.feature.service_order.domain.model.reportStatusLabel
import com.ifixpedia.app.feature.service_order.domain.model.validateAdminReportModeration
import com.ifixpedia.app.feature.service_order.domain.model.validateMeetingOfferInput
import com.ifixpedia.app.feature.service_order.domain.model.validateProfileChangeDiff
import com.ifixpedia.app.feature.service_order.domain.model.validateProfileChangeReview
import com.ifixpedia.app.feature.service_order.domain.model.validateReportSubmission
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PlatformModerationAndMeetingTest {

    private fun sampleTechProfile() = TechnicianOwnProfile(
        id = "tech-1",
        fullName = "Budi Santoso",
        email = "budi@ifixpedia.id",
        phone = "081234567890",
        shopName = "Budi Tech Repair",
        bio = "Spesialis servis motherboard laptop dan smartphone.",
        specialization = "Laptop & HP",
        address = "Jl. Melati No. 18, Malang",
        experienceLabel = "6 tahun",
        serviceHours = "Senin–Sabtu · 09.00–18.00 WIB",
        photoPath = "tech-1/profile.jpg",
        verificationStatus = VerificationStatus.ACTIVE,
        rejectionReason = null,
        avgRating = 4.9,
        reviewCount = 24
    )

    @Test
    fun `meeting offer validation and labels work for valid and invalid inputs`() {
        assertNull(validateMeetingOfferInput("23 Nov 2026", "10.00 WIB", "Jl. Melati No. 18, Malang"))
        assertNotNull(validateMeetingOfferInput("23", "10.00 WIB", "Jl. Melati No. 18, Malang"))
        assertNotNull(validateMeetingOfferInput("23 Nov 2026", "10", "Jl. Melati No. 18, Malang"))
        assertNotNull(validateMeetingOfferInput("23 Nov 2026", "10.00 WIB", "abc"))

        assertEquals("Menunggu Konfirmasi Klien", meetingOfferStatusLabel("pending"))
        assertEquals("Jadwal Disepakati", meetingOfferStatusLabel("accepted"))
        assertEquals("Perlu Diskusi Ulang", meetingOfferStatusLabel("rejected"))
    }

    @Test
    fun `profile change diff tracks only modified fields and validates moderation review`() {
        val current = sampleTechProfile()

        val emptyDiff = buildProfileChangeDiff(
            current = current,
            shopName = current.shopName,
            bio = current.bio,
            specialization = current.specialization,
            address = current.address.orEmpty(),
            experienceLabel = current.experienceLabel.orEmpty(),
            serviceHours = current.serviceHours.orEmpty()
        )
        assertTrue(emptyDiff.newValues.isEmpty())
        assertNotNull(
            validateProfileChangeDiff(
                diff = emptyDiff,
                shopName = current.shopName,
                bio = current.bio,
                specialization = current.specialization,
                address = current.address.orEmpty(),
                experienceLabel = current.experienceLabel.orEmpty(),
                serviceHours = current.serviceHours.orEmpty()
            )
        )

        val hoursDiff = buildProfileChangeDiff(
            current = current,
            shopName = current.shopName,
            bio = current.bio,
            specialization = current.specialization,
            address = current.address.orEmpty(),
            experienceLabel = current.experienceLabel.orEmpty(),
            serviceHours = "Senin–Minggu · 08.00–20.00 WIB"
        )
        assertEquals(mapOf("service_hours" to "Senin–Sabtu · 09.00–18.00 WIB"), hoursDiff.oldValues)
        assertEquals(mapOf("service_hours" to "Senin–Minggu · 08.00–20.00 WIB"), hoursDiff.newValues)
        assertNull(
            validateProfileChangeDiff(
                diff = hoursDiff,
                shopName = current.shopName,
                bio = current.bio,
                specialization = current.specialization,
                address = current.address.orEmpty(),
                experienceLabel = current.experienceLabel.orEmpty(),
                serviceHours = "Senin–Minggu · 08.00–20.00 WIB"
            )
        )

        assertNull(validateProfileChangeReview("approved", null))
        assertNotNull(validateProfileChangeReview("rejected", ""))
        assertNull(validateProfileChangeReview("rejected", "Jam malam perlu konfirmasi kesiapan bengkel."))
    }

    @Test
    fun `service report submission and admin moderation rules enforce required notes`() {
        assertNull(validateReportSubmission("Klarifikasi waktu selesai", "Perangkat sudah diterima kemarin namun belum ada perkiraan selesai."))
        assertNotNull(validateReportSubmission("Ok", "Deskripsi cukup panjang untuk laporan."))
        assertNotNull(validateReportSubmission("Judul Valid", "Pendek"))

        assertNull(validateAdminReportModeration("in_review", null))
        assertNotNull(validateAdminReportModeration("resolved", ""))
        assertNull(validateAdminReportModeration("resolved", "Klarifikasi sudah disampaikan ke pelapor dan teknisi."))
        assertNotNull(validateAdminReportModeration("rejected", "abc"))
        assertNull(validateAdminReportModeration("rejected", "Bukti laporan belum cukup untuk ditinjau."))

        assertEquals("Baru", reportStatusLabel("new"))
        assertEquals("Dalam Peninjauan", reportStatusLabel("in_review"))
        assertEquals("Selesai", reportStatusLabel("resolved"))
        assertEquals("Ditolak", reportStatusLabel("rejected"))
    }
}
