package com.ifixpedia.app.feature.chat.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.ifixpedia.app.core.notification.NotificationRealtimeManager
import com.ifixpedia.app.domain.model.ServiceStatus
import com.ifixpedia.app.feature.chat.domain.models.Message
import com.ifixpedia.app.feature.chat.domain.repository.ChatRepository
import com.ifixpedia.app.feature.chat.navigation.RoomChatDestination
import com.ifixpedia.app.feature.service_order.data.ServiceOrderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Date
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val chatRepository: ChatRepository,
    private val serviceOrderRepository: ServiceOrderRepository,
    private val supabase: SupabaseClient,
    private val notificationRealtimeManager: NotificationRealtimeManager,
    savedStateHandle: SavedStateHandle
): ViewModel() {
    private val chatId: String = runCatching {
        savedStateHandle.toRoute<RoomChatDestination>().chatId
    }.getOrNull()?.takeIf { it.isNotBlank() }
        ?: savedStateHandle.get<String>("chatId")?.takeIf { it.isNotBlank() }
        .orEmpty()

    private val currentUserId: String
        get() = supabase.auth.currentUserOrNull()?.id.orEmpty()

    private val isSendingMessage = AtomicBoolean(false)
    private val isUpdatingProposal = AtomicBoolean(false)
    private val isUpdatingMeeting = AtomicBoolean(false)

    private val _uiState = MutableStateFlow(
        ChatViewState(
            chatId = chatId,
            currentUserId = currentUserId
        )
    )
    val uiState: StateFlow<ChatViewState> = _uiState.asStateFlow()

    init {
        if (chatId.isBlank()) {
            _uiState.update { it.copy(errorMessage = "ID ruang chat tidak valid.") }
        } else {
            notificationRealtimeManager.setActiveChatId(chatId)
            loadRoomInfo()
            observeMessages()
            startMeetingSyncLoop()
        }
    }

    override fun onCleared() {
        if (chatId.isNotBlank()) {
            notificationRealtimeManager.clearActiveChatId(chatId)
        }
        super.onCleared()
    }

    fun onMessageInputChange(value: String) {
        _uiState.update { it.copy(messageInput = value) }
    }

    private fun  observeMessages() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            chatRepository.observeMessages(chatId)
                .catch { exception ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = exception.message ?: "Gagal memuat pesan"
                        )
                    }
                }
                .collect { messageList ->
                    _uiState.update {
                        it.copy(
                            messages = messageList,
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                    refreshMeetingContext()
                }
        }
    }

    private fun startMeetingSyncLoop() {
        viewModelScope.launch {
            while (isActive) {
                delay(5_000L)
                val status = _uiState.value.serviceStatus
                if (status == null ||
                    status.equals(ServiceStatus.NEGOTIATING, ignoreCase = true) ||
                    status.equals(ServiceStatus.PRICE_AGREED, ignoreCase = true)
                ) {
                    refreshMeetingContext()
                }
            }
        }
    }

    private fun refreshMeetingContext() {
        val uid = currentUserId
        if (chatId.isBlank() || uid.isBlank()) return
        viewModelScope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    val order = runCatching { serviceOrderRepository.getOrderById(chatId) }.getOrNull()
                    val offers = runCatching { serviceOrderRepository.getMeetingOffersForOrder(chatId) }.getOrNull()
                    val roomInfo = runCatching { chatRepository.getChatRoomInfo(chatId, uid) }.getOrNull()
                    Triple(order, offers, roomInfo)
                }
            }.onSuccess { (order, offers, refreshedInfo) ->
                _uiState.update { state ->
                    state.copy(
                        roomInfo = refreshedInfo ?: state.roomInfo,
                        serviceStatus = order?.status ?: state.serviceStatus,
                        defaultMeetingLocation = order?.shopAddress?.takeIf { it.isNotBlank() }
                            ?: order?.shopName?.takeIf { it.isNotBlank() }
                            ?: state.defaultMeetingLocation,
                        meetingOffers = offers ?: state.meetingOffers
                    )
                }
            }
        }
    }

    private fun loadRoomInfo() {
        val uid = currentUserId
        if (uid.isBlank()) {
            _uiState.update {
                it.copy(errorMessage = "Sesi pengguna tidak ditemukan. Silakan masuk terlebih dahulu.")
            }
            return
        }
        viewModelScope.launch {
            try {
                val (info, order, offers) = withContext(Dispatchers.IO) {
                    val room = chatRepository.getChatRoomInfo(chatId, uid)
                    val loadedOrder = runCatching { serviceOrderRepository.getOrderById(chatId) }.getOrNull()
                    val loadedOffers = runCatching { serviceOrderRepository.getMeetingOffersForOrder(chatId) }.getOrDefault(emptyList())
                    Triple(room, loadedOrder, loadedOffers)
                }
                _uiState.update {
                    it.copy(
                        roomInfo = info,
                        currentUserId = uid,
                        serviceStatus = order?.status,
                        defaultMeetingLocation = order?.shopAddress?.takeIf { a -> a.isNotBlank() }
                            ?: order?.shopName.orEmpty(),
                        meetingOffers = offers
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(errorMessage = "Gagal memuat info obrolan: ${e.message}")
                }
            }
        }
    }

    fun sendMessage() {
        if (chatId.isBlank()) return
        val uid = currentUserId
        if (uid.isBlank()) {
            _uiState.update {
                it.copy(errorMessage = "Sesi pengguna tidak ditemukan. Silakan masuk terlebih dahulu.")
            }
            return
        }
        val input = _uiState.value.messageInput.trim()
        if (input.isBlank()) return
        if (!isSendingMessage.compareAndSet(false, true)) return

        val messageObj = Message(
            senderId = uid,
            body = input,
            createdAt = Date()
        )

        _uiState.update { it.copy(messageInput = "", currentUserId = uid) }

        viewModelScope.launch {
            try {
                chatRepository.sendMessage(
                    chatId = chatId,
                    senderId = uid,
                    message = messageObj,
                )
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        messageInput = it.messageInput.ifBlank { input },
                        errorMessage = "Gagal mengirim pesan: ${e.message}"
                    )
                }
            } finally {
                isSendingMessage.set(false)
            }
        }
    }

    fun onApproveProposal(messageId: String) {
        if (chatId.isBlank() || messageId.isBlank()) return
        val uid = currentUserId
        if (uid.isBlank()) {
            _uiState.update {
                it.copy(errorMessage = "Sesi pengguna tidak ditemukan. Silakan masuk terlebih dahulu.")
            }
            return
        }

        val approvedPrice = _uiState.value.messages
            .find { it.id == messageId }
            ?.offerPrice
        if (approvedPrice == null || approvedPrice <= 0L) {
            _uiState.update { it.copy(errorMessage = "Nominal pengajuan harga tidak valid") }
            return
        }
        if (!isUpdatingProposal.compareAndSet(false, true)) return

        viewModelScope.launch {
            try {
                chatRepository.updateProposalStatus(
                    chatId = chatId,
                    messageId = messageId,
                    isAccepted = true,
                    approvedPrice = approvedPrice
                )
                refreshMeetingContext()
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message ?: "Gagal menyetujui harga") }
            } finally {
                isUpdatingProposal.set(false)
            }
        }
    }

    fun onNegotiateProposal(messageId: String) {
        if (chatId.isBlank() || messageId.isBlank()) return
        val uid = currentUserId
        if (uid.isBlank()) {
            _uiState.update {
                it.copy(errorMessage = "Sesi pengguna tidak ditemukan. Silakan masuk terlebih dahulu.")
            }
            return
        }
        if (!isUpdatingProposal.compareAndSet(false, true)) return

        viewModelScope.launch {
            try {
                chatRepository.updateProposalStatus(
                    chatId = chatId,
                    messageId = messageId,
                    isAccepted = false
                )
                refreshMeetingContext()
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message ?: "Gagal menolak pengajuan harga") }
            } finally {
                isUpdatingProposal.set(false)
            }
        }
    }

    fun proposeMeetingOffer(
        meetingDate: String,
        meetingTime: String,
        locationText: String,
        note: String?
    ) {
        if (chatId.isBlank() || !isUpdatingMeeting.compareAndSet(false, true)) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingMeeting = true, errorMessage = null) }
            try {
                withContext(Dispatchers.IO) {
                    serviceOrderRepository.createMeetingOffer(
                        serviceRequestId = chatId,
                        meetingDate = meetingDate,
                        meetingTime = meetingTime,
                        locationText = locationText,
                        note = note
                    )
                }
                val offers = withContext(Dispatchers.IO) {
                    serviceOrderRepository.getMeetingOffersForOrder(chatId)
                }
                _uiState.update {
                    it.copy(
                        meetingOffers = offers,
                        isSubmittingMeeting = false,
                        errorMessage = null
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSubmittingMeeting = false,
                        errorMessage = e.message ?: "Gagal mengirim usulan jadwal pertemuan."
                    )
                }
            } finally {
                isUpdatingMeeting.set(false)
            }
        }
    }

    fun respondMeetingOffer(offerId: String, decision: String) {
        if (chatId.isBlank() || offerId.isBlank() || !isUpdatingMeeting.compareAndSet(false, true)) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingMeeting = true, errorMessage = null) }
            try {
                withContext(Dispatchers.IO) {
                    serviceOrderRepository.respondToMeetingOffer(offerId, decision)
                }
                val offers = withContext(Dispatchers.IO) {
                    serviceOrderRepository.getMeetingOffersForOrder(chatId)
                }
                _uiState.update {
                    it.copy(
                        meetingOffers = offers,
                        isSubmittingMeeting = false,
                        errorMessage = null
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSubmittingMeeting = false,
                        errorMessage = e.message ?: "Gagal memperbarui status jadwal pertemuan."
                    )
                }
            } finally {
                isUpdatingMeeting.set(false)
            }
        }
    }
}
