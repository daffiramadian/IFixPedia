package com.ifixpedia.app.feature.client.technician_profile.data.remote

import com.ifixpedia.app.feature.client.technician_profile.data.remote.dto.ReviewInsertDto
import com.ifixpedia.app.feature.client.technician_profile.data.remote.dto.ReviewItemDto
import com.ifixpedia.app.feature.client.technician_profile.data.remote.dto.TechnicianPublicDto
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import javax.inject.Inject

class TechnicianRemoteDataSource @Inject constructor(
    private val supabase: SupabaseClient
) {
    suspend fun getTechnicianPublic(technicianId: String): TechnicianPublicDto? =
        supabase.from("technician_public_view").select {
            filter { eq("id", technicianId) }
        }.decodeSingleOrNull<TechnicianPublicDto>()

    suspend fun getReviews(technicianId: String): List<ReviewItemDto> =
        supabase.from("technician_reviews_view").select {
            filter { eq("technician_id", technicianId) }
            order("created_at", Order.DESCENDING)
        }.decodeList<ReviewItemDto>()

    internal suspend fun getServiceRequestForReview(serviceRequestId: String): ServiceRequestForReviewDto? {
        val clientId = currentUserId()
        return supabase.from("service_requests")
            .select(columns = Columns.list("technician_id", "status")) {
                filter {
                    eq("id", serviceRequestId)
                    eq("client_id", clientId)
                }
            }.decodeSingleOrNull<ServiceRequestForReviewDto>()
    }

    suspend fun hasReview(serviceRequestId: String): Boolean =
        supabase.from("reviews")
            .select(columns = Columns.list("service_request_id")) {
                filter { eq("service_request_id", serviceRequestId) }
            }.decodeList<ReviewExistsDto>().isNotEmpty()

    suspend fun insertReview(dto: ReviewInsertDto) {
        supabase.from("reviews").insert(dto)
    }

    suspend fun currentUserId(): String =
        supabase.auth.currentUserOrNull()?.id ?: error("Belum login")
}

@Serializable
internal data class ServiceRequestForReviewDto(
    @SerialName("technician_id") val technicianId: String,
    @SerialName("status") val status: String
)

@Serializable
private data class ReviewExistsDto(
    @SerialName("service_request_id") val serviceRequestId: String
)
