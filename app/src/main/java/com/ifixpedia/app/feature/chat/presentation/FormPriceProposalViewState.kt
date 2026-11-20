package com.ifixpedia.app.feature.chat.presentation

import com.ifixpedia.app.feature.chat.domain.models.ChatRoomInfo


data class FormPriceProposalViewState (
    val roomInfo: ChatRoomInfo? = null,
    val priceInput: String = "",
    val descriptionInput: String = "",
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null
) {
    val isSubmitEnabled: Boolean
        get() = priceInput.isNotBlank() &&
                descriptionInput.isNotBlank() &&
                !isSubmitting
}