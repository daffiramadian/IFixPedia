package com.ifixpedia.app.feature.chat.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.ifixpedia.app.feature.chat.domain.models.Message
import com.ifixpedia.app.feature.chat.domain.repository.ChatRepository
import com.ifixpedia.app.feature.chat.navigation.RoomChatDestination
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Date
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val chatRepository: ChatRepository,
    private val supabase: SupabaseClient,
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
            loadRoomInfo()
            observeMessages()
        }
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
                .collect { messageList->
                    _uiState.update {
                        it.copy(
                            messages = messageList,
                            isLoading = false,
                            errorMessage = null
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
                val info = chatRepository.getChatRoomInfo(chatId, uid)
                _uiState.update { it.copy(roomInfo = info, currentUserId = uid) }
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
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message ?: "Gagal menolak pengajuan harga") }
            } finally {
                isUpdatingProposal.set(false)
            }
        }
    }
}
