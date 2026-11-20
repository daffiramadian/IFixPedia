package com.ifixpedia.app.feature.service_order.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ifixpedia.app.domain.model.ServiceStatus
import com.ifixpedia.app.feature.client.technician_profile.domain.repository.TechnicianRepository
import com.ifixpedia.app.feature.service_order.data.ServiceOrderRepository
import com.ifixpedia.app.feature.service_order.domain.model.MeetingOffer
import com.ifixpedia.app.feature.service_order.domain.model.OrderReviewSummary
import com.ifixpedia.app.feature.service_order.domain.model.ServiceOrder
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject

data class ClientServiceDetailUiState(
    val order: ServiceOrder? = null,
    val meetingOffer: MeetingOffer? = null,
    val existingReview: OrderReviewSummary? = null,
    val isLoading: Boolean = true,
    val isSubmittingAction: Boolean = false,
    val error: String? = null,
    val actionSuccessMessage: String? = null,
    val ratingInput: Int = 5,
    val commentInput: String = ""
)

@HiltViewModel
class ClientServiceDetailViewModel @Inject constructor(
    private val serviceOrderRepository: ServiceOrderRepository,
    private val technicianRepository: TechnicianRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val orderId: String = savedStateHandle.get<String>("orderId").orEmpty()
    private val actionLock = AtomicBoolean(false)

    private val _state = MutableStateFlow(ClientServiceDetailUiState())
    val state: StateFlow<ClientServiceDetailUiState> = _state.asStateFlow()

    init {
        loadOrder()
    }

    fun loadOrder() {
        if (orderId.isBlank()) {
            _state.update { it.copy(isLoading = false, error = "ID pesanan tidak valid.") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            runCatching {
                withContext(Dispatchers.IO) {
                    val order = serviceOrderRepository.getOrderById(orderId)
                    val offer = if (order != null && order.isChatActive) {
                        runCatching { serviceOrderRepository.getLatestMeetingOffer(orderId) }.getOrNull()
                    } else {
                        null
                    }
                    val review = if (order?.status == ServiceStatus.COMPLETED) {
                        runCatching { serviceOrderRepository.getReviewForOrder(orderId) }.getOrNull()
                    } else {
                        null
                    }
                    Triple(order, offer, review)
                }
            }.onSuccess { (order, offer, review) ->
                _state.update {
                    it.copy(
                        order = order,
                        meetingOffer = offer,
                        existingReview = review,
                        isLoading = false,
                        error = if (order == null) "Pesanan servis tidak ditemukan." else null
                    )
                }
            }.onFailure { throwable ->
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = throwable.message ?: "Gagal memuat detail servis."
                    )
                }
            }
        }
    }

    fun onRatingChange(rating: Int) {
        _state.update { it.copy(ratingInput = rating.coerceIn(1, 5), error = null) }
    }

    fun onCommentChange(comment: String) {
        _state.update { it.copy(commentInput = comment, error = null) }
    }

    fun clearFeedback() {
        _state.update { it.copy(error = null, actionSuccessMessage = null) }
    }

    fun cancelOrder(reason: String? = null) {
        if (orderId.isBlank() || !actionLock.compareAndSet(false, true)) return
        viewModelScope.launch {
            _state.update { it.copy(isSubmittingAction = true, error = null, actionSuccessMessage = null) }
            try {
                withContext(Dispatchers.IO) {
                    serviceOrderRepository.cancelOrder(orderId, reason)
                }
                val refreshed = withContext(Dispatchers.IO) { serviceOrderRepository.getOrderById(orderId) }
                _state.update {
                    it.copy(
                        order = refreshed ?: it.order,
                        isSubmittingAction = false,
                        actionSuccessMessage = "Permintaan servis dibatalkan."
                    )
                }
            } catch (throwable: Throwable) {
                _state.update {
                    it.copy(
                        isSubmittingAction = false,
                        error = throwable.message ?: "Gagal membatalkan permintaan."
                    )
                }
            } finally {
                actionLock.set(false)
            }
        }
    }

    fun submitReview() {
        val current = _state.value
        val currentOrder = current.order ?: return
        if (currentOrder.status != ServiceStatus.COMPLETED) return
        if (current.commentInput.trim().isBlank()) {
            _state.update { it.copy(error = "Tuliskan ulasan singkat sebelum mengirim.") }
            return
        }
        if (!actionLock.compareAndSet(false, true)) return

        viewModelScope.launch {
            _state.update { it.copy(isSubmittingAction = true, error = null, actionSuccessMessage = null) }
            try {
                val result = technicianRepository.submitReview(
                    serviceRequestId = currentOrder.id,
                    rating = current.ratingInput,
                    comment = current.commentInput.trim()
                )
                result.getOrThrow()
                val review = withContext(Dispatchers.IO) {
                    serviceOrderRepository.getReviewForOrder(currentOrder.id)
                } ?: OrderReviewSummary(
                    serviceRequestId = currentOrder.id,
                    rating = current.ratingInput,
                    comment = current.commentInput.trim()
                )
                _state.update {
                    it.copy(
                        existingReview = review,
                        isSubmittingAction = false,
                        actionSuccessMessage = "Terima kasih, ulasan berhasil dikirim."
                    )
                }
            } catch (throwable: Throwable) {
                _state.update {
                    it.copy(
                        isSubmittingAction = false,
                        error = throwable.message ?: "Gagal mengirim ulasan."
                    )
                }
            } finally {
                actionLock.set(false)
            }
        }
    }

    fun respondMeetingOffer(decision: String) {
        val offerId = _state.value.meetingOffer?.id ?: return
        if (!actionLock.compareAndSet(false, true)) return
        viewModelScope.launch {
            _state.update { it.copy(isSubmittingAction = true, error = null, actionSuccessMessage = null) }
            try {
                withContext(Dispatchers.IO) {
                    serviceOrderRepository.respondToMeetingOffer(offerId, decision)
                }
                val refreshedOffer = withContext(Dispatchers.IO) {
                    serviceOrderRepository.getLatestMeetingOffer(orderId)
                }
                val msg = if (decision == "accepted") {
                    "Jadwal pertemuan dikonfirmasi."
                } else {
                    "Permintaan diskusi ulang jadwal terkirim."
                }
                _state.update {
                    it.copy(
                        meetingOffer = refreshedOffer,
                        isSubmittingAction = false,
                        actionSuccessMessage = msg
                    )
                }
            } catch (throwable: Throwable) {
                _state.update {
                    it.copy(
                        isSubmittingAction = false,
                        error = throwable.message ?: "Gagal menanggapi usulan pertemuan."
                    )
                }
            } finally {
                actionLock.set(false)
            }
        }
    }

    fun submitReport(title: String, description: String, excerpt: String?) {
        if (orderId.isBlank() || !actionLock.compareAndSet(false, true)) return
        viewModelScope.launch {
            _state.update { it.copy(isSubmittingAction = true, error = null, actionSuccessMessage = null) }
            try {
                withContext(Dispatchers.IO) {
                    serviceOrderRepository.createServiceReport(orderId, title, description, excerpt)
                }
                _state.update {
                    it.copy(
                        isSubmittingAction = false,
                        actionSuccessMessage = "Laporan kendala terkirim dan akan ditinjau admin."
                    )
                }
            } catch (throwable: Throwable) {
                _state.update {
                    it.copy(
                        isSubmittingAction = false,
                        error = throwable.message ?: "Gagal mengirim laporan kendala."
                    )
                }
            } finally {
                actionLock.set(false)
            }
        }
    }
}
