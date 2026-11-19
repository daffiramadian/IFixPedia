package com.ifixpedia.app.feature.chat.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ifixpedia.app.feature.chat.domain.models.Message
import com.ifixpedia.app.feature.chat.domain.repository.ChatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Date
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val chatRepository: ChatRepository,
    savedStateHandle: SavedStateHandle
): ViewModel() {
    // Get chatId from nav arg
    private val chatId: String = savedStateHandle["chatId"] ?: "6bd77c74-756a-43f9-a74e-6e19eaaf3d5d" // TODO: USE ID CHAT FORM SERVICE_REQ
//    private val currentUserId: String = "d0f05796-3aa0-433c-97c6-6f1d88fa6dd4" // TODO: USE ID USER FORM AUTENTICATION
    private val currentUserId: String = "e89a98a4-498e-424d-9ca4-2e8b57b49a72" // TODO: USE ID USER FORM AUTENTICATION

    private val _uiState = MutableStateFlow(
        ChatViewState(
            chatId = chatId,
            currentUserId = currentUserId
        )
    )
    val uiState: StateFlow<ChatViewState> = _uiState.asStateFlow()

    init {
        loadRoomInfo()
        observeMessages()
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
        viewModelScope.launch {
            try {
                val info = chatRepository.getChatRoomInfo(chatId, currentUserId)
                _uiState.update { it.copy(roomInfo = info) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(errorMessage = "Gagal memuat info obrolan: ${e.message}")
                }
            }
        }
    }

    fun sendMessage() {
        val input = _uiState.value.messageInput.trim()
        if (input.isBlank()) return

        val messageObj = Message (
            senderId = currentUserId,
            body = input,
            createdAt = Date()
        )

        _uiState.update { it.copy(messageInput = "") }

        viewModelScope.launch {
            try {
                chatRepository.sendMessage(
                    chatId = chatId,
                    senderId = currentUserId,
                    message = messageObj,
                )
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(errorMessage = "Gagal mengirim pesan ${e.message}")
                }
            }
        }
    }

    fun onApproveProposal(messageId: String) {
        if (messageId.isBlank()) return

        val approvedPrice = _uiState.value.messages
            .find { it.id == messageId }
            ?.offerPrice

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
            }
        }
    }

    fun onNegotiateProposal(messageId: String) {
        if (messageId.isBlank()) return
        viewModelScope.launch {
            try {
                chatRepository.updateProposalStatus(
                    chatId = chatId,
                    messageId = messageId,
                    isAccepted = false
                )
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message ?: "Gagal menolak pengajuan harga") }
            }
        }
    }
}
