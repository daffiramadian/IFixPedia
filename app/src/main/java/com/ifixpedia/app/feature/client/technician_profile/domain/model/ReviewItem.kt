package com.ifixpedia.app.feature.client.technician_profile.domain.model

import java.time.Instant

data class ReviewItem(
    val serviceRequestId: String,
    val clientName: String,
    val rating: Int,
    val comment: String,
    val createdAt: Instant?
)
