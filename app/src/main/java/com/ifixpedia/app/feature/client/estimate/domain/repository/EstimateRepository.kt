package com.ifixpedia.app.feature.client.estimate.domain.repository

import com.ifixpedia.app.domain.model.Estimation

interface EstimateRepository {
    suspend fun generateAndSaveEstimate(
        category: String,
        brand: String,
        model: String,
        description: String,
        urgency: String,
        contactName: String,
        contactPhone: String,
        photoBytesList: List<ByteArray>
    ): Result<Estimation>

    suspend fun getMyEstimations(): Result<List<Estimation>>

    suspend fun deleteEstimation(estimationId: String): Result<Unit>
}
