package com.ifixpedia.app.feature.service_order

import com.ifixpedia.app.domain.model.ServiceStatus
import com.ifixpedia.app.domain.model.VerificationStatus
import com.ifixpedia.app.feature.chat.domain.models.Message
import com.ifixpedia.app.feature.chat.presentation.ChatTimelineItem
import com.ifixpedia.app.feature.chat.presentation.ChatViewState
import com.ifixpedia.app.feature.chat.presentation.buildChatTimeline
import com.ifixpedia.app.feature.service_order.domain.model.MeetingOffer
import com.ifixpedia.app.feature.service_order.domain.model.TechnicianOwnProfile
import com.ifixpedia.app.feature.service_order.domain.model.buildProfileChangeDiff
import com.ifixpedia.app.feature.service_order.domain.model.canTechnicianMarkDeviceReceived
import com.ifixpedia.app.feature.service_order.domain.model.formatMeetingDateUtcMillis
import com.ifixpedia.app.feature.service_order.domain.model.formatMeetingTime24h
import com.ifixpedia.app.feature.service_order.domain.model.isSelectableMeetingDateUtcMillis
import com.ifixpedia.app.feature.service_order.domain.model.meetingOfferBadgeLabel
import com.ifixpedia.app.feature.service_order.domain.model.meetingOfferStatusLabel
import com.ifixpedia.app.feature.service_order.domain.model.reportStatusLabel
import com.ifixpedia.app.feature.service_order.domain.model.todayStartUtcMillis
import com.ifixpedia.app.feature.service_order.domain.model.validateAdminReportModeration
import com.ifixpedia.app.feature.service_order.domain.model.validateMeetingOfferInput
import com.ifixpedia.app.feature.service_order.domain.model.validateProfileChangeDiff
import com.ifixpedia.app.feature.service_order.domain.model.validateProfileChangeReview
import com.ifixpedia.app.feature.service_order.domain.model.validateReportSubmission
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.OffsetDateTime
import java.util.Date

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
            serviceHours = current.serviceHours.orEmpty(),
            latitude = current.latitude,
            longitude = current.longitude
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
                serviceHours = current.serviceHours.orEmpty(),
                latitude = current.latitude,
                longitude = current.longitude
            )
        )

        val hoursDiff = buildProfileChangeDiff(
            current = current,
            shopName = current.shopName,
            bio = current.bio,
            specialization = current.specialization,
            address = current.address.orEmpty(),
            experienceLabel = current.experienceLabel.orEmpty(),
            serviceHours = "Senin–Minggu · 08.00–20.00 WIB",
            latitude = current.latitude,
            longitude = current.longitude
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
                serviceHours = "Senin–Minggu · 08.00–20.00 WIB",
                latitude = current.latitude,
                longitude = current.longitude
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

    @Test
    fun `calendar date restriction blocks past dates and 24h time formatter covers 00_00 to 23_59`() {
        val today = LocalDate.of(2026, 11, 20)
        val todayUtc = todayStartUtcMillis(today)
        val yesterdayUtc = todayStartUtcMillis(LocalDate.of(2026, 11, 19))
        val old1999Utc = todayStartUtcMillis(LocalDate.of(1999, 11, 20))
        val tomorrowUtc = todayStartUtcMillis(LocalDate.of(2026, 11, 21))

        assertFalse(isSelectableMeetingDateUtcMillis(yesterdayUtc, todayUtc))
        assertFalse(isSelectableMeetingDateUtcMillis(old1999Utc, todayUtc))
        assertTrue(isSelectableMeetingDateUtcMillis(todayUtc, todayUtc))
        assertTrue(isSelectableMeetingDateUtcMillis(tomorrowUtc, todayUtc))
        assertTrue(formatMeetingDateUtcMillis(todayUtc).contains("2026"))

        assertEquals("00.00 WIB", formatMeetingTime24h(0, 0))
        assertEquals("14.05 WIB", formatMeetingTime24h(14, 5))
        assertEquals("23.59 WIB", formatMeetingTime24h(23, 59))
        assertEquals("23.59 WIB", formatMeetingTime24h(99, 99))
        assertEquals("Menunggu", meetingOfferBadgeLabel("pending"))
    }

    @Test
    fun `chat timeline merges messages and meeting offers chronologically and gates action icons`() {
        val t1 = OffsetDateTime.parse("2026-11-20T10:00:00Z")
        val t2 = OffsetDateTime.parse("2026-11-20T10:05:00Z")
        val t3 = OffsetDateTime.parse("2026-11-20T10:10:00Z")

        val msg1 = Message(id = "m1", body = "COD dimana?", createdAt = Date.from(t1.toInstant()))
        val msg3 = Message(id = "m3", body = "Siap pak", createdAt = Date.from(t3.toInstant()))
        val offer2 = MeetingOffer(
            id = "o2",
            serviceRequestId = "req-1",
            proposedBy = "tech-1",
            meetingDate = "20 Nov 2026",
            meetingTime = "14.00 WIB",
            locationText = "Budi Tech Repair",
            status = "pending",
            createdAt = t2.toString()
        )

        val timeline = buildChatTimeline(listOf(msg1, msg3), listOf(offer2))
        assertEquals(3, timeline.size)
        assertTrue(timeline[0] is ChatTimelineItem.MessageItem)
        assertTrue(timeline[1] is ChatTimelineItem.MeetingOfferItem)
        assertTrue(timeline[2] is ChatTimelineItem.MessageItem)

        val negotiatingState = ChatViewState(serviceStatus = ServiceStatus.NEGOTIATING)
        assertTrue(negotiatingState.canCreatePriceProposal)
        assertFalse(negotiatingState.canCreateMeetingOffer)

        val priceAgreedEmpty = ChatViewState(serviceStatus = ServiceStatus.PRICE_AGREED)
        assertFalse(priceAgreedEmpty.canCreatePriceProposal)
        assertTrue(priceAgreedEmpty.canCreateMeetingOffer)

        val priceAgreedWithPending = ChatViewState(
            serviceStatus = ServiceStatus.PRICE_AGREED,
            meetingOffers = listOf(offer2)
        )
        assertFalse(priceAgreedWithPending.canCreateMeetingOffer)

        val priceAgreedWithRejected = ChatViewState(
            serviceStatus = ServiceStatus.PRICE_AGREED,
            meetingOffers = listOf(offer2.copy(status = "rejected"))
        )
        assertTrue(priceAgreedWithRejected.canCreateMeetingOffer)
    }

    @Test
    fun `mark device received requires price_agreed order and accepted meeting offer`() {
        assertFalse(canTechnicianMarkDeviceReceived(ServiceStatus.PRICE_AGREED, null))
        assertFalse(canTechnicianMarkDeviceReceived(ServiceStatus.PRICE_AGREED, "pending"))
        assertFalse(canTechnicianMarkDeviceReceived(ServiceStatus.PRICE_AGREED, "rejected"))
        assertTrue(canTechnicianMarkDeviceReceived(ServiceStatus.PRICE_AGREED, "accepted"))
        assertTrue(canTechnicianMarkDeviceReceived(ServiceStatus.PRICE_AGREED, "ACCEPTED"))
        assertFalse(canTechnicianMarkDeviceReceived(ServiceStatus.NEGOTIATING, "accepted"))
        assertFalse(canTechnicianMarkDeviceReceived(ServiceStatus.DEVICE_RECEIVED, "accepted"))
    }
}
