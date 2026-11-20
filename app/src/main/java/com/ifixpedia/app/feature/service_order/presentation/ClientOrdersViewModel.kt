package com.ifixpedia.app.feature.service_order.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ifixpedia.app.feature.service_order.data.ServiceOrderRepository
import com.ifixpedia.app.feature.service_order.domain.model.ServiceOrder
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

data class ClientOrdersUiState(
    val orders: List<ServiceOrder> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ClientOrdersViewModel @Inject constructor(
    private val repository: ServiceOrderRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ClientOrdersUiState())
    val state: StateFlow<ClientOrdersUiState> = _state.asStateFlow()

    fun loadClientOrders() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            runCatching {
                withContext(Dispatchers.IO) { repository.getClientOrders() }
            }.onSuccess { orders ->
                _state.update { it.copy(orders = orders, isLoading = false, error = null) }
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
}
