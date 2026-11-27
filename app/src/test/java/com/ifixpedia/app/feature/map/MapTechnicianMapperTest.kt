package com.ifixpedia.app.feature.map

import com.ifixpedia.app.domain.model.DeviceCategory
import com.ifixpedia.app.feature.map.data.MapTechnicianRatingSummary
import com.ifixpedia.app.feature.map.data.MapTechnicianRow
import com.ifixpedia.app.feature.map.data.loadProfileNamesBestEffort
import com.ifixpedia.app.feature.map.data.loadRatingsBestEffort
import com.ifixpedia.app.feature.map.data.mapActiveTechnicianRows
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MapTechnicianMapperTest {

    private fun sampleRow(
        id: String = "tech-1",
        shopName: String? = "Budi Repair",
        specialization: String? = "Laptop & HP",
        status: String? = "active",
        lat: Double? = -7.9553,
        lng: Double? = 112.6145
    ) = MapTechnicianRow(
        id = id,
        shopName = shopName,
        bio = "Spesialis servis",
        specialization = specialization,
        latitude = lat,
        longitude = lng,
        verificationStatus = status
    )

    @Test
    fun `active technicians map cleanly even when profile lookup returns empty`() {
        val result = mapActiveTechnicianRows(
            rows = listOf(sampleRow(id = "tech-1"), sampleRow(id = "tech-2", shopName = "Sinar Tek")),
            profileNamesById = emptyMap()
        )

        assertEquals(2, result.size)
        assertEquals(setOf("tech-1", "tech-2"), result.map { it.id }.toSet())
    }

    @Test
    fun `technician with shop_name Budi Repair appears using shop_name fallback when profile name is absent`() {
        val result = mapActiveTechnicianRows(
            rows = listOf(sampleRow(shopName = "Budi Repair")),
            profileNamesById = emptyMap()
        )

        assertEquals(1, result.size)
        assertEquals("Budi Repair", result[0].name)
        assertEquals("Budi Repair", result[0].shopName)
        assertTrue(DeviceCategory.LAPTOP in result[0].categories)
        assertTrue(DeviceCategory.HP in result[0].categories)
    }

    @Test
    fun `profile lookup exception does not drop technicians from map list`() = runTest {
        val rows = listOf(
            sampleRow(id = "tech-1", shopName = "Budi Repair"),
            sampleRow(id = "tech-2", shopName = "Teknisi Dua")
        )

        val profileNames = loadProfileNamesBestEffort(rows.map { it.id }) {
            throw IllegalStateException("RLS denied on profiles")
        }
        val result = mapActiveTechnicianRows(rows, profileNames)

        assertTrue(profileNames.isEmpty())
        assertEquals(2, result.size)
        assertEquals("Budi Repair", result[0].name)
        assertEquals("Teknisi Dua", result[1].name)
    }

    @Test
    fun `inactive pending rejected and needs_revision technicians are excluded`() {
        val rows = listOf(
            sampleRow(id = "t-active", shopName = "Budi Repair", status = "active"),
            sampleRow(id = "t-pending", shopName = "Pending Shop", status = "pending"),
            sampleRow(id = "t-rejected", shopName = "Rejected Shop", status = "rejected"),
            sampleRow(id = "t-revision", shopName = "Revision Shop", status = "needs_revision")
        )

        val result = mapActiveTechnicianRows(rows, emptyMap())

        assertEquals(1, result.size)
        assertEquals("t-active", result[0].id)
        assertEquals("Budi Repair", result[0].name)
    }

    @Test
    fun `mapActiveTechnicianRows maps rating summary when reviews exist and omits avgRating when count is zero`() {
        val rows = listOf(
            sampleRow(id = "t-rated", shopName = "Hassan Repair"),
            sampleRow(id = "t-zero", shopName = "Zero Review"),
            sampleRow(id = "t-missing", shopName = "No Summary")
        )
        val ratings = mapOf(
            "t-rated" to MapTechnicianRatingSummary(avgRating = 5.0, reviewCount = 1),
            "t-zero" to MapTechnicianRatingSummary(avgRating = 4.0, reviewCount = 0)
        )

        val result = mapActiveTechnicianRows(rows, emptyMap(), ratings)

        assertEquals(3, result.size)
        assertEquals(5.0, result[0].avgRating ?: 0.0, 0.001)
        assertEquals(1, result[0].reviewCount)
        assertNull(result[1].avgRating)
        assertEquals(0, result[1].reviewCount)
        assertNull(result[2].avgRating)
        assertEquals(0, result[2].reviewCount)
    }

    @Test
    fun `rating lookup exception does not drop technicians from map list`() = runTest {
        val rows = listOf(sampleRow(id = "tech-1", shopName = "Hassan Repair"))
        val ratings = loadRatingsBestEffort(rows.map { it.id }) {
            throw IllegalStateException("View unavailable")
        }
        val result = mapActiveTechnicianRows(rows, emptyMap(), ratings)

        assertTrue(ratings.isEmpty())
        assertEquals(1, result.size)
        assertNull(result[0].avgRating)
        assertEquals(0, result[0].reviewCount)
    }
}
