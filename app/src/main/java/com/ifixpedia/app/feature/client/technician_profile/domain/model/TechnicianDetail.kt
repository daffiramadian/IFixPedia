package com.ifixpedia.app.feature.client.technician_profile.domain.model

data class TechnicianDetail(
    val profile: TechnicianProfile,
    val distribution: RatingDistribution,
    val reviews: List<ReviewItem>
)
