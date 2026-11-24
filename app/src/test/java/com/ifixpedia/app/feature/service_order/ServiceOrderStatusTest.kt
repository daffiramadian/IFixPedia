package com.ifixpedia.app.feature.service_order

import com.ifixpedia.app.domain.model.DeviceCategory
import com.ifixpedia.app.domain.model.Role
import com.ifixpedia.app.domain.model.ServiceStatus
import com.ifixpedia.app.domain.model.VerificationStatus
import com.ifixpedia.app.feature.auth.presentation.computePostAuthRoute
import com.ifixpedia.app.feature.chat.data.remote.dto.ChatRoomInfoDto
import com.ifixpedia.app.feature.chat.data.remote.dto.toDomain
import com.ifixpedia.app.feature.chat.domain.models.UserRole
import com.ifixpedia.app.feature.service_order.domain.model.OrderFilterGroup
import com.ifixpedia.app.feature.service_order.domain.model.ServiceOrder
import com.ifixpedia.app.feature.service_order.domain.model.formatCompactRupiah
import com.ifixpedia.app.feature.service_order.domain.model.serviceStatusLabel
import com.ifixpedia.app.feature.service_order.presentation.formatEstimatedRange
import com.ifixpedia.app.navigation.AppRoutes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ServiceOrderStatusTest {

    private fun sampleOrder(status: String) = ServiceOrder(
        id = "order-123456",
        clientId = "client-1",
        technicianId = "tech-1",
        category = DeviceCategory.LAPTOP,
        description = "Tidak menyala",
        status = status
    )

    @Test
    fun `chat is active only after technician accepts and before cancel or reject`() {
        val blockedStatuses = listOf(
            ServiceStatus.PENDING,
            ServiceStatus.CANCELLED,
            ServiceStatus.REJECTED
        )
        val activeStatuses = listOf(
            ServiceStatus.NEGOTIATING,
            ServiceStatus.PRICE_AGREED,
            ServiceStatus.DEVICE_RECEIVED,
            ServiceStatus.IN_PROGRESS,
            ServiceStatus.AWAITING_RETURN,
            ServiceStatus.COMPLETED
        )

        blockedStatuses.forEach { status ->
            assertFalse("Expected chat blocked for $status", sampleOrder(status).isChatActive)
        }
        activeStatuses.forEach { status ->
            assertTrue("Expected chat active for $status", sampleOrder(status).isChatActive)
        }
    }

    @Test
    fun `filter groups map all 9 service statuses accurately`() {
        assertEquals(OrderFilterGroup.WAITING, sampleOrder(ServiceStatus.PENDING).filterGroup)

        listOf(
            ServiceStatus.NEGOTIATING,
            ServiceStatus.PRICE_AGREED,
            ServiceStatus.DEVICE_RECEIVED,
            ServiceStatus.IN_PROGRESS,
            ServiceStatus.AWAITING_RETURN
        ).forEach { status ->
            assertEquals(OrderFilterGroup.ACTIVE, sampleOrder(status).filterGroup)
        }

        listOf(
            ServiceStatus.COMPLETED,
            ServiceStatus.REJECTED,
            ServiceStatus.CANCELLED
        ).forEach { status ->
            assertEquals(OrderFilterGroup.FINISHED, sampleOrder(status).filterGroup)
        }
    }

    @Test
    fun `all 9 service statuses have distinct Indonesian display labels`() {
        val allStatuses = listOf(
            ServiceStatus.PENDING,
            ServiceStatus.CANCELLED,
            ServiceStatus.REJECTED,
            ServiceStatus.NEGOTIATING,
            ServiceStatus.PRICE_AGREED,
            ServiceStatus.DEVICE_RECEIVED,
            ServiceStatus.IN_PROGRESS,
            ServiceStatus.AWAITING_RETURN,
            ServiceStatus.COMPLETED
        )

        val labels = allStatuses.map { serviceStatusLabel(it) }
        assertTrue(labels.all { it.isNotBlank() })
        assertEquals(allStatuses.size, labels.distinct().size)
    }

    @Test
    fun `chat room dto maps client technician and third-party admin roles explicitly`() {
        val dto = ChatRoomInfoDto(
            id = "req-1",
            clientId = "client-uuid",
            technicianId = "tech-uuid",
            clientName = "Nadia Putri",
            technicianName = "Budi Santoso"
        )

        val clientRoom = dto.toDomain("client-uuid")
        assertEquals(UserRole.CLIENT, clientRoom.currentUserRole)
        assertEquals("Budi Santoso", clientRoom.partnerName)

        val techRoom = dto.toDomain("tech-uuid")
        assertEquals(UserRole.TECHNICIAN, techRoom.currentUserRole)
        assertEquals("Nadia Putri", techRoom.partnerName)

        val otherRoom = dto.toDomain("admin-or-other-uuid")
        assertEquals(UserRole.ADMIN, otherRoom.currentUserRole)
    }

    @Test
    fun `post auth routing separates client technician verification states and admin`() {
        assertEquals(AppRoutes.CLIENT_GRAPH, computePostAuthRoute(Role.CLIENT, null))
        assertEquals(AppRoutes.ADMIN_GRAPH, computePostAuthRoute(Role.ADMIN, null))
        assertEquals(
            AppRoutes.TECHNICIAN_GRAPH,
            computePostAuthRoute(Role.TEKNISI, VerificationStatus.ACTIVE)
        )
        assertEquals(
            AppRoutes.technicianGate(VerificationStatus.PENDING),
            computePostAuthRoute(Role.TEKNISI, VerificationStatus.PENDING)
        )
        assertEquals(
            AppRoutes.technicianGate(VerificationStatus.NEEDS_REVISION),
            computePostAuthRoute(Role.TEKNISI, VerificationStatus.NEEDS_REVISION)
        )
        assertEquals(
            AppRoutes.technicianGate(VerificationStatus.SUSPENDED),
            computePostAuthRoute(Role.TEKNISI, VerificationStatus.SUSPENDED)
        )
        assertEquals(
            AppRoutes.technicianGate("unregistered"),
            computePostAuthRoute(Role.TEKNISI, null)
        )
    }

    @Test
    fun `compact rupiah formats clean millions and thousands and preserves irregular amounts`() {
        assertEquals("Rp1,2 jt", formatCompactRupiah(1_200_000L))
        assertEquals("Rp2 jt", formatCompactRupiah(2_000_000L))
        assertEquals("Rp1,25 jt", formatCompactRupiah(1_250_000L))
        assertEquals("Rp500 rb", formatCompactRupiah(500_000L))
        assertEquals("Rp75.000", formatCompactRupiah(75_000L))
        assertEquals("Rp1.234.500", formatCompactRupiah(1_234_500L))
    }

    @Test
    fun `estimated range uses compact rupiah for clean display`() {
        val order = sampleOrder(ServiceStatus.PENDING).copy(
            estimatedMin = 1_200_000L,
            estimatedMax = 2_000_000L
        )
        assertEquals("Rp1,2 jt–Rp2 jt", formatEstimatedRange(order))
    }
}
