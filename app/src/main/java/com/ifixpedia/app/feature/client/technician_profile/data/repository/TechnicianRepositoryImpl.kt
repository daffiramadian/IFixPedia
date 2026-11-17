package com.ifixpedia.app.feature.client.technician_profile.data.repository

import com.ifixpedia.app.domain.model.ServiceStatus
import com.ifixpedia.app.feature.client.technician_profile.data.remote.TechnicianRemoteDataSource
import com.ifixpedia.app.feature.client.technician_profile.data.remote.dto.ReviewInsertDto
import com.ifixpedia.app.feature.client.technician_profile.data.remote.dto.toDomain
import com.ifixpedia.app.feature.client.technician_profile.domain.ReviewException
import com.ifixpedia.app.feature.client.technician_profile.domain.TechnicianNotFoundException
import com.ifixpedia.app.feature.client.technician_profile.domain.model.RatingDistribution
import com.ifixpedia.app.feature.client.technician_profile.domain.model.ReviewItem
import com.ifixpedia.app.feature.client.technician_profile.domain.model.TechnicianDetail
import com.ifixpedia.app.feature.client.technician_profile.domain.model.TechnicianProfile
import com.ifixpedia.app.feature.client.technician_profile.domain.repository.TechnicianRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import javax.inject.Inject

class TechnicianRepositoryImpl @Inject constructor(
    private val remote: TechnicianRemoteDataSource
) : TechnicianRepository {
    override suspend fun getTechnicianProfile(technicianId: String): Result<TechnicianProfile> =
        runCatching {
            remote.getTechnicianPublic(technicianId)?.toDomain()
                ?: throw TechnicianNotFoundException()
        }.onFailure { if (it is CancellationException) throw it }

    override suspend fun getReviews(technicianId: String): Result<List<ReviewItem>> =
        runCatching {
            remote.getReviews(technicianId).map { it.toDomain() }
        }.onFailure { if (it is CancellationException) throw it }

    override suspend fun getTechnicianDetail(technicianId: String): Result<TechnicianDetail> =
        runCatching {
            coroutineScope {
                val profile = async { getTechnicianProfile(technicianId).getOrThrow() }
                val reviews = async { getReviews(technicianId).getOrThrow() }
                val items = reviews.await()
                TechnicianDetail(
                    profile = profile.await(),
                    distribution = RatingDistribution.from(items),
                    reviews = items
                )
            }
        }.onFailure { if (it is CancellationException) throw it }

    // Pemeriksaan aplikasi hanya untuk pesan ramah; aturan ditegakkan RLS server.
    // PostgrestRestException (kode error) belum tersedia di Supabase 3.0.1.
    override suspend fun submitReview(
        serviceRequestId: String,
        rating: Int,
        comment: String
    ): Result<Unit> = runCatching {
        if (rating !in 1..5) throw ReviewException("Rating harus antara 1 sampai 5")
        val trimmedComment = comment.trim()
        val clientId = remote.currentUserId()
        val request = remote.getServiceRequestForReview(serviceRequestId)
            ?: throw ReviewException("Pesanan tidak ditemukan")
        if (request.status != ServiceStatus.COMPLETED) {
            throw ReviewException("Ulasan hanya bisa diberikan setelah servis selesai")
        }
        if (remote.hasReview(serviceRequestId)) {
            throw ReviewException("Kamu sudah memberi ulasan untuk pesanan ini")
        }
        try {
            remote.insertReview(
                ReviewInsertDto(
                    serviceRequestId = serviceRequestId,
                    clientId = clientId,
                    technicianId = request.technicianId,
                    rating = rating,
                    comment = trimmedComment
                )
            )
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            throw ReviewException(
                "Gagal mengirim ulasan. Periksa koneksi lalu coba lagi.",
                cause = exception
            )
        }
    }.onFailure { if (it is CancellationException) throw it }
}
