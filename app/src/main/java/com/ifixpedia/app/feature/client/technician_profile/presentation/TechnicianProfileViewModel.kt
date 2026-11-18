package com.ifixpedia.app.feature.client.technician_profile.presentation

import androidx.annotation.StringRes
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ifixpedia.app.R
import com.ifixpedia.app.feature.client.technician_profile.domain.TechnicianNotFoundException
import com.ifixpedia.app.feature.client.technician_profile.domain.model.TechnicianDetail
import com.ifixpedia.app.feature.client.technician_profile.domain.repository.TechnicianRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TechnicianProfileUiState(
    val detail: TechnicianDetail? = null,
    @param:StringRes val message: Int? = null,
    val isNotFound: Boolean = false
)

@HiltViewModel
class TechnicianProfileViewModel @Inject constructor(
    handle: SavedStateHandle,
    private val repository: TechnicianRepository
) : ViewModel() {
    private val technicianId = checkNotNull(handle.get<String>("technicianId"))
    private val mutableState = MutableStateFlow(TechnicianProfileUiState())
    val state = mutableState.asStateFlow()
    private var request: Job? = null

    init { load() }

    fun load() {
        if (request?.isActive == true) return
        mutableState.value = TechnicianProfileUiState()
        request = viewModelScope.launch {
            mutableState.value = repository.getTechnicianDetail(technicianId).fold(
                onSuccess = { TechnicianProfileUiState(detail = it) },
                onFailure = {
                    val missing = it is TechnicianNotFoundException
                    TechnicianProfileUiState(
                        message = if (missing) R.string.tech_missing else R.string.tech_failure,
                        isNotFound = missing
                    )
                }
            )
        }
    }
}
