package com.ifixpedia.app.feature.technician.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ifixpedia.app.feature.service_order.data.ServiceOrderRepository
import com.ifixpedia.app.feature.service_order.domain.model.MeetingOffer
import com.ifixpedia.app.feature.service_order.domain.model.ServiceOrder
import com.ifixpedia.app.feature.service_order.domain.model.canTechnicianMarkDeviceReceived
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

data class TechnicianServiceDetailUiState(
    val order: ServiceOrder? = null,
    val meetingOffer: MeetingOffer? = null,
    val isLoading: Boolean = true,
    val isSubmittingAction: Boolean = false,
    val error: String? = null,
    val actionSuccessMessage: String? = null
)

@HiltViewModel
class TechnicianServiceDetailViewModel @Inject constructor(
    private val repository: ServiceOrderRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val orderId: String = savedStateHandle.get<String>("orderId").orEmpty()
    private val actionLock = AtomicBoolean(false)

    private val _state = MutableStateFlow(TechnicianServiceDetailUiState())
    val state: StateFlow<TechnicianServiceDetailUiState> = _state.asStateFlow()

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
                    val order = repository.getOrderById(orderId)
                    val offer = if (order != null && order.isChatActive) {
                        runCatching { repository.getLatestMeetingOffer(orderId) }.getOrNull()
                    } else {
                        null
                    }
                    order to offer
                }
            }.onSuccess { (order, offer) ->
                _state.update {
                    it.copy(
                        order = order,
                        meetingOffer = offer,
                        isLoading = false,
                        error = if (order == null) "Pesanan servis tidak ditemukan." else null
                    )
                }
            }.onFailure { throwable ->
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = throwable.message ?: "Gagal memuat detail pesanan."
                    )
                }
            }
        }
    }

    fun acceptOrder(onAccepted: (String) -> Unit = {}) {
        runAction(
            successMessage = "Pesanan diterima. Chat dengan klien kini tersedia.",
            onSuccess = { onAccepted(orderId) }
        ) {
            repository.acceptOrder(orderId)
        }
    }

    fun rejectOrder(reason: String?) {
        runAction("Pesanan telah ditolak.") {
            repository.rejectOrder(orderId, reason)
        }
    }

    fun markDeviceReceived() {
        val current = _state.value
        val order = current.order ?: return
        if (!canTechnicianMarkDeviceReceived(order.status, current.meetingOffer?.status)) {
            _state.update {
                it.copy(error = "Jadwal pertemuan harus disepakati klien terlebih dahulu sebelum menandai perangkat diterima.")
            }
            return
        }
        runAction("Penerimaan perangkat tercatat.") {
            repository.markDeviceReceived(orderId)
        }
    }

    fun startWork() {
        runAction("Status diubah menjadi Sedang Dikerjakan.") {
            repository.startWork(orderId)
        }
    }

    fun markAwaitingReturn(completionNote: String?) {
        runAction("Servis ditandai selesai, menunggu pengembalian perangkat.") {
            repository.markAwaitingReturn(orderId, completionNote)
        }
    }

    fun markCompleted(completionNote: String?) {
        runAction("Perangkat telah ditandai dikembalikan kepada klien.") {
            repository.markCompleted(orderId, completionNote)
        }
    }

    fun proposeMeetingOffer(
        meetingDate: String,
        meetingTime: String,
        locationText: String,
        note: String?
    ) {
        runAction("Usulan jadwal pertemuan dikirim ke klien.") {
            repository.createMeetingOffer(orderId, meetingDate, meetingTime, locationText, note)
        }
    }

    fun submitReport(title: String, description: String, excerpt: String?) {
        runAction("Laporan kendala terkirim dan akan ditinjau admin.") {
            repository.createServiceReport(orderId, title, description, excerpt)
        }
    }

    private fun runAction(
        successMessage: String,
        onSuccess: () -> Unit = {},
        block: suspend () -> Unit
    ) {
        if (orderId.isBlank() || !actionLock.compareAndSet(false, true)) return
        viewModelScope.launch {
            _state.update { it.copy(isSubmittingAction = true, error = null, actionSuccessMessage = null) }
            try {
                withContext(Dispatchers.IO) { block() }
                val refreshed = withContext(Dispatchers.IO) { repository.getOrderById(orderId) }
                val offer = if (refreshed != null && refreshed.isChatActive) {
                    withContext(Dispatchers.IO) {
                        runCatching { repository.getLatestMeetingOffer(orderId) }.getOrNull()
                    }
                } else {
                    _state.value.meetingOffer
                }
                _state.update {
                    it.copy(
                        order = refreshed ?: it.order,
                        meetingOffer = offer,
                        isSubmittingAction = false,
                        actionSuccessMessage = successMessage
                    )
                }
                onSuccess()
            } catch (throwable: Throwable) {
                _state.update {
                    it.copy(
                        isSubmittingAction = false,
                        error = throwable.message ?: "Gagal memperbarui status pesanan."
                    )
                }
            } finally {
                actionLock.set(false)
            }
        }
    }
}
