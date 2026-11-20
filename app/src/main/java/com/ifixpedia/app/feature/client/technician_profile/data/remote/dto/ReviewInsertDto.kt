package com.ifixpedia.app.feature.client.technician_profile.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ReviewInsertDto(
    @SerialName("service_request_id") val serviceRequestId: String,
    @SerialName("client_id") val clientId: String,
    @SerialName("technician_id") val technicianId: String,
    @SerialName("rating") val rating: Int,
    @SerialName("comment") val comment: String
)
