package com.ifixpedia.app.feature.service_order.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ifixpedia.app.core.notification.NotificationRealtimeManager
import com.ifixpedia.app.feature.service_order.data.ServiceOrderRepository
import com.ifixpedia.app.feature.service_order.domain.model.AppNotificationItem
import com.ifixpedia.app.feature.service_order.domain.model.ServiceOrder
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

data class ClientOrdersUiState(
    val orders: List<ServiceOrder> = emptyList(),
    val notifications: List<AppNotificationItem> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ClientOrdersViewModel @Inject constructor(
    private val repository: ServiceOrderRepository,
    private val notificationRealtimeManager: NotificationRealtimeManager
) : ViewModel() {

    private val _state = MutableStateFlow(ClientOrdersUiState())
    val state: StateFlow<ClientOrdersUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            notificationRealtimeManager.liveNotifications
                .filterNotNull()
                .collect { liveList ->
                    _state.update { it.copy(notifications = liveList) }
                }
        }
    }

    fun loadClientOrders() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            runCatching {
                withContext(Dispatchers.IO) {
                    val orders = repository.getClientOrders()
                    val notifications = runCatching { repository.getMyNotifications() }.getOrDefault(emptyList())
                    orders to notifications
                }
            }.onSuccess { (orders, notifications) ->
                _state.update { it.copy(orders = orders, notifications = notifications, isLoading = false, error = null) }
            }.onFailure { throwable ->
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = throwable.message ?: "Gagal memuat riwayat servis."
                    )
                }
            }
        }
    }

    fun markNotificationRead(notificationId: String) {
        viewModelScope.launch {
            runCatching {
                withContext(Dispatchers.IO) { repository.markNotificationRead(notificationId) }
            }
            _state.update { current ->
                current.copy(
                    notifications = current.notifications.map { item ->
                        if (item.id == notificationId) item.copy(isRead = true) else item
                    }
                )
            }
        }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch {
            runCatching {
                withContext(Dispatchers.IO) { repository.markAllNotificationsRead() }
            }
            _state.update { current ->
                current.copy(notifications = current.notifications.map { it.copy(isRead = true) })
            }
        }
    }
}
