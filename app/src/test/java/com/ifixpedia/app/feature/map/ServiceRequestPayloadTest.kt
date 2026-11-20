package com.ifixpedia.app.feature.map

import com.ifixpedia.app.domain.model.CostEstimationDto
import com.ifixpedia.app.domain.model.DeviceCategory
import com.ifixpedia.app.domain.model.Estimation
import com.ifixpedia.app.domain.model.ServiceStatus
import com.ifixpedia.app.feature.map.data.buildServiceRequestInsertDto
import com.ifixpedia.app.feature.map.data.isEstimationForeignKeyError
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ServiceRequestPayloadTest {

    @Test
    fun `valid remote estimation populates required fields and estimate linkage`() {
        val estimation = Estimation(
            id = "est-123",
            clientId = "client-1",
            category = DeviceCategory.LAPTOP,
            description = "Layar berkedip",
            estimatedMin = 300_000L,
            estimatedMax = 600_000L
        )
        val remote = CostEstimationDto(
            id = "est-123",
            clientId = "client-1",
            category = DeviceCategory.HP,
            description = "[Samsung A54 | Urgensi: Mendesak] Layar retak",
            estimatedMin = 450_000L,
            estimatedMax = 900_000L
        )

        val dto = buildServiceRequestInsertDto(
            clientId = "client-1",
            technicianId = "tech-1",
            category = DeviceCategory.LAPTOP,
            description = "Fallback",
            estimation = estimation,
            remoteEstimation = remote
        )

        assertEquals("client-1", dto.clientId)
        assertEquals("tech-1", dto.technicianId)
        assertEquals("est-123", dto.estimationId)
        assertEquals(DeviceCategory.HP, dto.category)
        assertEquals("[Samsung A54 | Urgensi: Mendesak] Layar retak", dto.description)
        assertEquals(450_000L, dto.estimatedMin)
        assertEquals(900_000L, dto.estimatedMax)
        assertEquals(ServiceStatus.NEGOTIATING, dto.status)
    }

    @Test
    fun `missing remote estimation drops estimationId while keeping required category and description`() {
        val localOnlyEstimation = Estimation(
            id = "local-uuid",
            category = DeviceCategory.LAPTOP,
            description = "Keyboard mati sebagian",
            estimatedMin = 200_000L,
            estimatedMax = 400_000L
        )

        val dto = buildServiceRequestInsertDto(
            clientId = "client-1",
            technicianId = "tech-1",
            category = DeviceCategory.LAPTOP,
            description = null,
            estimation = localOnlyEstimation,
            remoteEstimation = null
        )

        assertNull(dto.estimationId)
        assertEquals(DeviceCategory.LAPTOP, dto.category)
        assertEquals("Keyboard mati sebagian", dto.description)
        assertEquals(200_000L, dto.estimatedMin)
        assertEquals(400_000L, dto.estimatedMax)
        assertEquals(ServiceStatus.NEGOTIATING, dto.status)
    }

    @Test
    fun `blank descriptions fall back to non-blank category request summary`() {
        val dto = buildServiceRequestInsertDto(
            clientId = "client-1",
            technicianId = "tech-1",
            category = "HP",
            description = "   ",
            estimation = null,
            remoteEstimation = null
        )

        assertNull(dto.estimationId)
        assertEquals(DeviceCategory.HP, dto.category)
        assertEquals("Permintaan servis HP", dto.description)
        assertNull(dto.estimatedMin)
        assertNull(dto.estimatedMax)
        assertEquals(ServiceStatus.NEGOTIATING, dto.status)
    }

    @Test
    fun `foreign key detection matches estimation_id errors only`() {
        assertTrue(isEstimationForeignKeyError(IllegalStateException("SQLSTATE 23503 foreign key violation")))
        assertTrue(isEstimationForeignKeyError(IllegalStateException("insert violates constraint estimation_id_fkey")))
        assertFalse(isEstimationForeignKeyError(IllegalStateException("new row violates row-level security policy")))
    }
}
