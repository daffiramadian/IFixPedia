package com.ifixpedia.app.feature.admin

import com.ifixpedia.app.domain.model.DeviceCategory
import com.ifixpedia.app.domain.model.ServiceStatus
import com.ifixpedia.app.domain.model.VerificationStatus
import com.ifixpedia.app.feature.service_order.domain.model.AdminTechnicianApplication
import com.ifixpedia.app.feature.service_order.domain.model.ServiceOrder
import com.ifixpedia.app.feature.service_order.domain.model.filterAdminOrders
import com.ifixpedia.app.feature.service_order.domain.model.filterAdminTechnicians
import com.ifixpedia.app.feature.service_order.domain.model.validateAdminVerificationDecision
import com.ifixpedia.app.feature.service_order.domain.model.validateAdminVerificationTransition
import com.ifixpedia.app.feature.service_order.domain.model.verificationStatusLabel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AdminVerificationAndMonitoringTest {

    @Test
    fun `validateAdminVerificationDecision enforces reason only on revision and reject`() {
        assertNull(validateAdminVerificationDecision(VerificationStatus.ACTIVE, null))
        assertNull(validateAdminVerificationDecision(VerificationStatus.ACTIVE, ""))

        assertNotNull(validateAdminVerificationDecision(VerificationStatus.NEEDS_REVISION, ""))
        assertNotNull(validateAdminVerificationDecision(VerificationStatus.NEEDS_REVISION, "abc"))
        assertNull(
            validateAdminVerificationDecision(
                VerificationStatus.NEEDS_REVISION,
                "Foto KTP terpotong di sudut kanan."
            )
        )

        assertNotNull(validateAdminVerificationDecision(VerificationStatus.REJECTED, "  "))
        assertNull(
            validateAdminVerificationDecision(
                VerificationStatus.REJECTED,
                "Identitas dokumen tidak sesuai dengan data pemohon."
            )
        )
        assertNotNull(validateAdminVerificationDecision(VerificationStatus.SUSPENDED, "   "))
        assertNull(
            validateAdminVerificationDecision(
                VerificationStatus.SUSPENDED,
                "Banyak keluhan pelanggan terkait pengerjaan servis."
            )
        )
        assertNotNull(validateAdminVerificationDecision("unknown", "Valid reason"))
    }

    @Test
    fun `validateAdminVerificationTransition enforces valid state transitions only`() {
        assertNull(validateAdminVerificationTransition(VerificationStatus.PENDING, VerificationStatus.ACTIVE, null))
        assertNull(
            validateAdminVerificationTransition(
                VerificationStatus.PENDING,
                VerificationStatus.NEEDS_REVISION,
                "Foto KTP buram."
            )
        )
        assertNull(
            validateAdminVerificationTransition(
                VerificationStatus.PENDING,
                VerificationStatus.REJECTED,
                "Data tidak valid."
            )
        )
        assertNotNull(
            validateAdminVerificationTransition(
                VerificationStatus.PENDING,
                VerificationStatus.SUSPENDED,
                "Belum disetujui."
            )
        )

        assertNull(
            validateAdminVerificationTransition(
                VerificationStatus.ACTIVE,
                VerificationStatus.SUSPENDED,
                "Pelanggaran standar layanan."
            )
        )
        assertNotNull(validateAdminVerificationTransition(VerificationStatus.ACTIVE, VerificationStatus.ACTIVE, null))
        assertNotNull(
            validateAdminVerificationTransition(
                VerificationStatus.ACTIVE,
                VerificationStatus.REJECTED,
                "Sudah disetujui."
            )
        )
        assertNotNull(
            validateAdminVerificationTransition(
                VerificationStatus.ACTIVE,
                VerificationStatus.NEEDS_REVISION,
                "Minta revisi ulang."
            )
        )

        assertNull(validateAdminVerificationTransition(VerificationStatus.SUSPENDED, VerificationStatus.ACTIVE, null))
        assertNotNull(
            validateAdminVerificationTransition(
                VerificationStatus.SUSPENDED,
                VerificationStatus.REJECTED,
                "Tolak akun."
            )
        )

        assertNotNull(validateAdminVerificationTransition(VerificationStatus.REJECTED, VerificationStatus.ACTIVE, null))
        assertNotNull(
            validateAdminVerificationTransition(
                VerificationStatus.NEEDS_REVISION,
                VerificationStatus.ACTIVE,
                null
            )
        )
    }

    @Test
    fun `verificationStatusLabel maps all 5 statuses to distinct Indonesian labels`() {
        val statuses = listOf(
            VerificationStatus.PENDING,
            VerificationStatus.NEEDS_REVISION,
            VerificationStatus.ACTIVE,
            VerificationStatus.REJECTED,
            VerificationStatus.SUSPENDED
        )
        val labels = statuses.map { verificationStatusLabel(it) }
        assertTrue(labels.all { it.isNotBlank() })
        assertEquals(statuses.size, labels.distinct().size)
        assertEquals("Menunggu", verificationStatusLabel(VerificationStatus.PENDING))
        assertEquals("Perlu Perbaikan", verificationStatusLabel(VerificationStatus.NEEDS_REVISION))
        assertEquals("Disetujui", verificationStatusLabel(VerificationStatus.ACTIVE))
        assertEquals("Ditolak", verificationStatusLabel(VerificationStatus.REJECTED))
        assertEquals("Dinonaktifkan", verificationStatusLabel(VerificationStatus.SUSPENDED))
    }

    @Test
    fun `filterAdminTechnicians filters by status and searches name shop specialization or reference`() {
        val items = listOf(
            AdminTechnicianApplication(
                id = "111111-aaaa",
                fullName = "Andi Pratama",
                shopName = "Andi Laptop Care",
                specialization = "Laptop",
                verificationStatus = VerificationStatus.PENDING
            ),
            AdminTechnicianApplication(
                id = "222222-bbbb",
                fullName = "Budi Santoso",
                shopName = "Budi Tech Repair",
                specialization = "Laptop & HP",
                verificationStatus = VerificationStatus.ACTIVE
            ),
            AdminTechnicianApplication(
                id = "333333-cccc",
                fullName = "Rizky Maulana",
                shopName = "Rizky Ponsel",
                specialization = "HP",
                verificationStatus = VerificationStatus.NEEDS_REVISION
            )
        )

        assertEquals(3, filterAdminTechnicians(items, "ALL", "").size)
        assertEquals(1, filterAdminTechnicians(items, VerificationStatus.PENDING, "").size)
        assertEquals("Rizky Maulana", filterAdminTechnicians(items, VerificationStatus.NEEDS_REVISION, "").single().fullName)
        assertEquals("Budi Santoso", filterAdminTechnicians(items, "ALL", "tech repair").single().fullName)
        assertEquals("Andi Pratama", filterAdminTechnicians(items, "ALL", "REG-111111").single().fullName)
    }

    @Test
    fun `filterAdminOrders filters lifecycle groups and matches orderCode client or shop`() {
        val orders = listOf(
            ServiceOrder(
                id = "aaa111-order",
                orderCode = "IFX-AAA111",
                clientId = "c1",
                technicianId = "t1",
                clientName = "Nadia Putri",
                shopName = "Budi Tech Repair",
                category = DeviceCategory.LAPTOP,
                description = "Mati total",
                status = ServiceStatus.PENDING
            ),
            ServiceOrder(
                id = "bbb222-order",
                orderCode = "IFX-BBB222",
                clientId = "c2",
                technicianId = "t1",
                clientName = "Raka Wijaya",
                shopName = "Budi Tech Repair",
                category = DeviceCategory.HP,
                description = "Layar retak",
                status = ServiceStatus.IN_PROGRESS
            ),
            ServiceOrder(
                id = "ccc333-order",
                orderCode = "IFX-CCC333",
                clientId = "c3",
                technicianId = "t2",
                clientName = "Dina Sari",
                shopName = "Rizky Ponsel",
                category = DeviceCategory.HP,
                description = "Baterai drop",
                status = ServiceStatus.COMPLETED
            ),
            ServiceOrder(
                id = "ddd444-order",
                orderCode = "IFX-DDD444",
                clientId = "c4",
                technicianId = "t2",
                clientName = "Yoga Pratama",
                shopName = "Rizky Ponsel",
                category = DeviceCategory.LAPTOP,
                description = "Engsel patah",
                status = ServiceStatus.CANCELLED
            )
        )

        assertEquals(4, filterAdminOrders(orders, "ALL", "").size)
        assertEquals(listOf("IFX-AAA111"), filterAdminOrders(orders, "WAITING", "").map { it.orderCode })
        assertEquals(listOf("IFX-BBB222"), filterAdminOrders(orders, "ACTIVE", "").map { it.orderCode })
        assertEquals(listOf("IFX-CCC333"), filterAdminOrders(orders, "COMPLETED", "").map { it.orderCode })
        assertEquals(listOf("IFX-DDD444"), filterAdminOrders(orders, "CANCELLED", "").map { it.orderCode })
        assertEquals(listOf("IFX-BBB222"), filterAdminOrders(orders, "ALL", "raka").map { it.orderCode })
        assertEquals(2, filterAdminOrders(orders, "ALL", "Rizky Ponsel").size)
    }
}
