package com.ifixpedia.app.feature.client.technician_profile

import com.ifixpedia.app.feature.client.technician_profile.data.remote.dto.ReviewInsertDto
import com.ifixpedia.app.feature.client.technician_profile.data.remote.dto.ReviewItemDto
import com.ifixpedia.app.feature.client.technician_profile.data.remote.dto.TechnicianPublicDto
import com.ifixpedia.app.feature.client.technician_profile.data.remote.dto.toDomain
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Instant

class TechnicianDtoMapperTest {
    @Test
    fun publicProfileMapsSnakeCaseFieldsAndNullPhoto() {
        val dto = Json.decodeFromString<TechnicianPublicDto>(
            """
            {
                "id": "technician",
                "shop_name": "Bengkel",
                "bio": "",
                "specialization": "Laptop",
                "latitude": -6.2,
                "longitude": 106.8,
                "photo_path": null,
                "avg_rating": 4.25,
                "review_count": 2000000000
            }
            """.trimIndent()
        )
        val profile = dto.toDomain()

        assertEquals("technician", profile.id)
        assertEquals("Bengkel", profile.shopName)
        assertEquals("", profile.bio)
        assertEquals("Laptop", profile.specialization)
        assertEquals(-6.2, profile.latitude, 0.0)
        assertEquals(106.8, profile.longitude, 0.0)
        assertNull(profile.photoPath)
        assertEquals(4.25, profile.avgRating, 0.0)
        assertEquals(2_000_000_000L, dto.reviewCount)
        assertEquals(2_000_000_000, profile.reviewCount)
    }

    @Test
    fun publicProfileDefaultsToNoReviewsAndPreservesPhotoPath() {
        val dto = Json.decodeFromString<TechnicianPublicDto>(
            """
            {
                "id": "technician",
                "shop_name": "Bengkel",
                "bio": "",
                "specialization": "",
                "latitude": 0.0,
                "longitude": 0.0,
                "photo_path": "technician/profile.jpg"
            }
            """.trimIndent()
        )

        assertEquals(0.0, dto.toDomain().avgRating, 0.0)
        assertEquals(0, dto.toDomain().reviewCount)
        assertEquals("technician/profile.jpg", dto.toDomain().photoPath)
    }

    @Test
    fun timestampWithoutFractionIsParsed() {
        assertEquals(
            Instant.parse("2026-11-17T07:44:12Z"),
            review("2026-11-17T07:44:12+00:00").toDomain().createdAt
        )
    }

    @Test
    fun timestampWithOneFractionDigitIsParsed() {
        assertEquals(
            Instant.parse("2026-11-17T07:44:12.500Z"),
            review("2026-11-17T07:44:12.5+00:00").toDomain().createdAt
        )
    }

    @Test
    fun timestampWithSixFractionDigitsIsParsed() {
        assertEquals(
            Instant.parse("2026-11-17T07:44:12.123456Z"),
            review("2026-11-17T07:44:12.123456+00:00").toDomain().createdAt
        )
    }

    @Test
    fun invalidTimestampBecomesNull() {
        assertNull(review("rusak").toDomain().createdAt)
    }

    @Test
    fun reviewMapsSnakeCaseFieldsAndTimezoneOffset() {
        val dto = Json.decodeFromString<ReviewItemDto>(
            """
            {
                "service_request_id": "request",
                "technician_id": "technician",
                "client_name": "Klien",
                "rating": 5,
                "comment": "",
                "created_at": "2026-11-17T14:44:12+07:00"
            }
            """.trimIndent()
        )
        val item = dto.toDomain()

        assertEquals("request", item.serviceRequestId)
        assertEquals("Klien", item.clientName)
        assertEquals(5, item.rating)
        assertEquals("", item.comment)
        assertEquals(Instant.parse("2026-11-17T07:44:12Z"), item.createdAt)
    }

    @Test
    fun insertContainsOnlyRequiredColumnsWithoutCreatedAt() {
        val dto = ReviewInsertDto("request", "client", "technician", 5, "Baik")
        val json = Json.parseToJsonElement(Json.encodeToString(dto)).jsonObject

        assertEquals(
            setOf("service_request_id", "client_id", "technician_id", "rating", "comment"),
            json.keys
        )
    }

    private fun review(timestamp: String) = ReviewItemDto(
        serviceRequestId = "request",
        technicianId = "technician",
        clientName = "Klien",
        rating = 5,
        comment = "",
        createdAt = timestamp
    )
}
