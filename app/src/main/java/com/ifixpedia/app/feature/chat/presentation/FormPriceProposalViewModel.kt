package com.ifixpedia.app.feature.chat.presentation

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.ifixpedia.app.feature.chat.domain.repository.ChatRepository
import com.ifixpedia.app.feature.chat.navigation.FormPriceProposalDestination
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject

@HiltViewModel
class FormPriceProposalViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val chatRepository: ChatRepository,
    private val supabase: SupabaseClient
): ViewModel(){
    private val route = savedStateHandle.toRoute< FormPriceProposalDestination>()
    private val roomId: String = route.roomId

    private val _uiState = MutableStateFlow(FormPriceProposalViewState())
    val uiState: StateFlow<FormPriceProposalViewState> = _uiState.asStateFlow()
    private val submitLock = AtomicBoolean(false)

    init {
        loadRoomInfo()
    }

    private fun loadRoomInfo() {
        val currentUserId = supabase.auth.currentUserOrNull()?.id?.takeIf { it.isNotBlank() }
        if (currentUserId == null) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    errorMessage = "Sesi pengguna tidak ditemukan. Silakan masuk terlebih dahulu."
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val info = chatRepository.getChatRoomInfo(roomId, currentUserId)
                _uiState.update { it.copy(roomInfo = info, isLoading = false) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "Gagal memuat detail pesanan"
                    )
                }
            }
        }
    }

    fun onPriceChange(price: String) {
        val sanitizedPrice = price.filter { it.isDigit() }
        _uiState.update { it.copy(priceInput = sanitizedPrice, errorMessage = null) }
    }

    fun onDescriptionChange(description: String) {
        _uiState.update { it.copy(descriptionInput = description, errorMessage = null) }
    }

    fun submitProposal() {
        val currentState = _uiState.value
        if (currentState.isSubmitting || currentState.isSuccess) return

        val currentUserId = supabase.auth.currentUserOrNull()?.id?.takeIf { it.isNotBlank() }
        if (currentUserId == null) {
            _uiState.update {
                it.copy(errorMessage = "Sesi pengguna tidak ditemukan. Silakan masuk terlebih dahulu.")
            }
            return
        }

        val numericPrice = currentState.priceInput.toLongOrNull()

        if (numericPrice == null || numericPrice <= 0L) {
            _uiState.update { it.copy(errorMessage = "Masukkan nominal harga yang valid") }
            return
        }

        if (currentState.descriptionInput.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Penjelasan biaya wajib diisi") }
            return
        }
        if (!submitLock.compareAndSet(false, true)) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            try {
                chatRepository.sendPriceProposal(
                    roomId = roomId,
                    offeredPrice = numericPrice,
                    description = currentState.descriptionInput.trim()
                )
                _uiState.update { it.copy(isSubmitting = false, isSuccess = true) }
            } catch (e: Exception) {
                Log.e("ProposalDebug", "Gagal kirim proposal: ${e.message}", e)
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = e.message ?: "Gagal mengirim pengajuan harga"
                    )
                }
            } finally {
                if (!_uiState.value.isSuccess) {
                    submitLock.set(false)
                }
            }
        }
    }
}