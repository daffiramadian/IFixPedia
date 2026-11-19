package com.ifixpedia.app.feature.client.technician_profile.data.remote.dto

import com.ifixpedia.app.feature.client.technician_profile.domain.model.ReviewItem
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ReviewItemDto(
    @SerialName("service_request_id") val serviceRequestId: String,
    @SerialName("technician_id") val technicianId: String,
    @SerialName("client_name") val clientName: String,
    @SerialName("rating") val rating: Int,
    @SerialName("comment") val comment: String,
    @SerialName("created_at") val createdAt: String
)

fun ReviewItemDto.toDomain(): ReviewItem = ReviewItem(
    serviceRequestId = serviceRequestId,
    clientName = clientName,
    rating = rating,
    comment = comment,
    createdAt = parseReviewTimestamp(createdAt)
)
