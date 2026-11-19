package com.ifixpedia.app.feature.client.technician_profile.domain.repository

import com.ifixpedia.app.feature.client.technician_profile.domain.model.ReviewItem
import com.ifixpedia.app.feature.client.technician_profile.domain.model.TechnicianDetail
import com.ifixpedia.app.feature.client.technician_profile.domain.model.TechnicianProfile

interface TechnicianRepository {
    suspend fun getTechnicianProfile(technicianId: String): Result<TechnicianProfile>
    suspend fun getReviews(technicianId: String): Result<List<ReviewItem>>
    suspend fun getTechnicianDetail(technicianId: String): Result<TechnicianDetail>
    suspend fun submitReview(serviceRequestId: String, rating: Int, comment: String): Result<Unit>
}
