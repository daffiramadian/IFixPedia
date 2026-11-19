package com.ifixpedia.app.feature.chat.presentation.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ifixpedia.app.feature.chat.presentation.FormPriceProposalViewModel


@Composable
fun FormPriceProposalRoute(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FormPriceProposalViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            onBackClick()
        }
    }

    FormPriceProposalScreen(
        modifier = modifier,
        uiState = uiState,
        onPriceChange = viewModel::onPriceChange,
        onDescriptionChange = viewModel::onDescriptionChange,
        onBackClick = onBackClick,
        onSubmitClick = {
            viewModel.submitProposal()
        }
    )
}