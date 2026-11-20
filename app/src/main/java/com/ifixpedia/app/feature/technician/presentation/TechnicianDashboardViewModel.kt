package com.ifixpedia.app.feature.technician.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ifixpedia.app.data.local.AppLocalDao
import com.ifixpedia.app.domain.model.ServiceStatus
import com.ifixpedia.app.feature.auth.domain.repository.AuthRepository
import com.ifixpedia.app.feature.service_order.data.ServiceOrderRepository
import com.ifixpedia.app.feature.service_order.domain.model.ServiceOrder
import com.ifixpedia.app.feature.service_order.domain.model.TechnicianOwnProfile
import com.ifixpedia.app.ui.theme.AppThemeState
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

data class TechnicianDashboardUiState(
    val profile: TechnicianOwnProfile? = null,
    val orders: List<ServiceOrder> = emptyList(),
    val isLoading: Boolean = true,
    val isActionBusy: Boolean = false,
    val error: String? = null,
    val infoMessage: String? = null,
    val isDarkMode: Boolean = AppThemeState.isDarkMode
) {
    val pendingOrders: List<ServiceOrder>
        get() = orders.filter { it.status == ServiceStatus.PENDING }

    val activeOrders: List<ServiceOrder>
        get() = orders.filter {
            it.status in setOf(
                ServiceStatus.NEGOTIATING,
                ServiceStatus.PRICE_AGREED,
                ServiceStatus.DEVICE_RECEIVED,
                ServiceStatus.IN_PROGRESS,
                ServiceStatus.AWAITING_RETURN
            )
        }

    val completedOrders: List<ServiceOrder>
        get() = orders.filter { it.status == ServiceStatus.COMPLETED }

    val allServiceOrders: List<ServiceOrder>
        get() = orders.filter {
            it.status !in setOf(
                ServiceStatus.PENDING,
                ServiceStatus.CANCELLED,
                ServiceStatus.REJECTED
            )
        }
}

@HiltViewModel
class TechnicianDashboardViewModel @Inject constructor(
    private val serviceOrderRepository: ServiceOrderRepository,
    private val authRepository: AuthRepository,
    private val appLocalDao: AppLocalDao
) : ViewModel() {

    private val _state = MutableStateFlow(TechnicianDashboardUiState())
    val state: StateFlow<TechnicianDashboardUiState> = _state.asStateFlow()
    private val actionLock = AtomicBoolean(false)

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            runCatching {
                withContext(Dispatchers.IO) {
                    val prefsDark = appLocalDao.getPreferences()?.isDarkMode ?: AppThemeState.isDarkMode
                    val profile = serviceOrderRepository.getTechnicianOwnProfile()
                    val orders = serviceOrderRepository.getTechnicianOrders()
                    Triple(prefsDark, profile, orders)
                }
            }.onSuccess { (dark, profile, orders) ->
                AppThemeState.isDarkMode = dark
                _state.update {
                    it.copy(
                        profile = profile,
                        orders = orders,
                        isDarkMode = dark,
                        isLoading = false,
                        error = null
                    )
                }
            }.onFailure { throwable ->
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = throwable.message ?: "Gagal memuat dashboard teknisi."
                    )
                }
            }
        }
    }

    fun clearMessages() {
        _state.update { it.copy(error = null, infoMessage = null) }
    }

    fun acceptOrder(orderId: String, onAccepted: (String) -> Unit = {}) {
        if (orderId.isBlank() || !actionLock.compareAndSet(false, true)) return
        viewModelScope.launch {
            _state.update { it.copy(isActionBusy = true, error = null, infoMessage = null) }
            try {
                withContext(Dispatchers.IO) {
                    serviceOrderRepository.acceptOrder(orderId)
                }
                val orders = withContext(Dispatchers.IO) { serviceOrderRepository.getTechnicianOrders() }
                _state.update {
                    it.copy(
                        orders = orders,
                        isActionBusy = false,
                        infoMessage = "Pesanan diterima. Ruang chat dengan klien kini aktif."
                    )
                }
                onAccepted(orderId)
            } catch (throwable: Throwable) {
                _state.update {
                    it.copy(
                        isActionBusy = false,
                        error = throwable.message ?: "Gagal menerima pesanan."
                    )
                }
            } finally {
                actionLock.set(false)
            }
        }
    }

    fun rejectOrder(orderId: String, reason: String?) {
        if (orderId.isBlank() || !actionLock.compareAndSet(false, true)) return
        viewModelScope.launch {
            _state.update { it.copy(isActionBusy = true, error = null, infoMessage = null) }
            try {
                withContext(Dispatchers.IO) {
                    serviceOrderRepository.rejectOrder(orderId, reason)
                }
                val orders = withContext(Dispatchers.IO) { serviceOrderRepository.getTechnicianOrders() }
                _state.update {
                    it.copy(
                        orders = orders,
                        isActionBusy = false,
                        infoMessage = "Pesanan ditolak."
                    )
                }
            } catch (throwable: Throwable) {
                _state.update {
                    it.copy(
                        isActionBusy = false,
                        error = throwable.message ?: "Gagal menolak pesanan."
                    )
                }
            } finally {
                actionLock.set(false)
            }
        }
    }

    fun toggleDarkMode(enabled: Boolean) {
        AppThemeState.isDarkMode = enabled
        _state.update { it.copy(isDarkMode = enabled) }
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                appLocalDao.updateDarkMode(enabled)
            }
        }
    }

    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            authRepository.signOut()
            val keepDark = _state.value.isDarkMode
            _state.update { TechnicianDashboardUiState(isLoading = false, isDarkMode = keepDark) }
            onLoggedOut()
        }
    }
}
