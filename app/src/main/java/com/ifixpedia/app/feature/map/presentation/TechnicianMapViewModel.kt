package com.ifixpedia.app.feature.map.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ifixpedia.app.domain.model.Estimation
import com.ifixpedia.app.feature.map.data.MapTechnicianRepository
import com.ifixpedia.app.feature.map.domain.MapTechnician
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

data class TechnicianMapUiState(
    val technicians: List<MapTechnician> = emptyList(),
    val currentUserId: String? = null,
    val currentUserRole: String? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSavingLocation: Boolean = false,
    val isCreatingServiceRequest: Boolean = false
)

@HiltViewModel
class TechnicianMapViewModel @Inject constructor(
    private val repository: MapTechnicianRepository
) : ViewModel() {
    private val _state = MutableStateFlow(TechnicianMapUiState(isLoading = true))
    val state: StateFlow<TechnicianMapUiState> = _state.asStateFlow()
    private val creatingRequestLock = AtomicBoolean(false)

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            val result = runCatching {
                withContext(Dispatchers.IO) {
                    val technicians = repository.getActiveTechnicians()
                    technicians to runCatching { repository.getCurrentUserIdentity() }.getOrNull()
                }
            }
            result.onSuccess { (technicians, identity) ->
                _state.update {
                    it.copy(
                        technicians = technicians,
                        currentUserId = identity?.id,
                        currentUserRole = identity?.role,
                        isLoading = false,
                        error = null
                    )
                }
            }.onFailure { throwable ->
                val raw = throwable.message.orEmpty()
                val safeMessage = raw.lineSequence().firstOrNull()?.trim()
                    ?.takeIf {
                        it.isNotBlank() &&
                            !raw.contains("Headers:", ignoreCase = true) &&
                            !raw.contains("Authorization", ignoreCase = true) &&
                            !it.equals("Unknown error", ignoreCase = true)
                    }
                    ?: "Teknisi belum dapat dimuat. Coba lagi."
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = safeMessage
                    )
                }
            }
        }
    }

    suspend fun saveShopLocation(
        technicianId: String,
        latitude: Double,
        longitude: Double,
        adminMode: Boolean
    ): Result<Unit> {
        _state.update { it.copy(isSavingLocation = true) }
        val result = runCatching {
            withContext(Dispatchers.IO) {
                repository.updateShopLocation(technicianId, latitude, longitude, adminMode)
            }
        }
        result.onSuccess {
            _state.update { current ->
                current.copy(
                    technicians = current.technicians.map { technician ->
                        if (technician.id == technicianId) technician.copy(
                            latitude = latitude,
                            longitude = longitude
                        ) else technician
                    },
                    isSavingLocation = false,
                    error = null
                )
            }
        }.onFailure { throwable ->
            _state.update { it.copy(isSavingLocation = false) }
        }
        return result
    }

    suspend fun createServiceRequest(
        technicianId: String,
        category: String,
        description: String? = null,
        estimation: Estimation? = null
    ): Result<String> {
        if (!creatingRequestLock.compareAndSet(false, true)) {
            return Result.failure(IllegalStateException("Permintaan servis sedang diproses."))
        }
        _state.update { it.copy(isCreatingServiceRequest = true) }
        val result = try {
            runCatching {
                withContext(Dispatchers.IO) {
                    repository.createServiceRequest(
                        technicianId = technicianId,
                        category = category,
                        description = description,
                        estimation = estimation
                    )
                }
            }
        } finally {
            _state.update { it.copy(isCreatingServiceRequest = false) }
            creatingRequestLock.set(false)
        }
        return result
    }
}
