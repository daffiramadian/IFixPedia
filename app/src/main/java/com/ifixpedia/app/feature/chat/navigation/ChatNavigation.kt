package com.ifixpedia.app.feature.chat.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.ifixpedia.app.feature.chat.presentation.screens.FormPriceProposalRoute
import com.ifixpedia.app.feature.chat.presentation.screens.RoomChatRoute
import kotlinx.serialization.Serializable

@Serializable
data class RoomChatDestination(val chatId: String)

@Serializable
data class FormPriceProposalDestination(val roomId: String)

fun NavController.navigateToRoomChat(chatId: String) {
    navigate(RoomChatDestination(chatId = chatId))
}

fun NavController.navigateToFormPriceProposal(roomId: String) {
    navigate(FormPriceProposalDestination(roomId = roomId))
}

fun NavGraphBuilder.chatGraph(
    navController: NavController
) {
    composable<RoomChatDestination> {
        RoomChatRoute(
            onBackClick = { navController.popBackStack() },
            onNavigateToPriceProposal = { roomId ->
                navController.navigateToFormPriceProposal(roomId)
            }
        )
    }

    composable<FormPriceProposalDestination> {
        FormPriceProposalRoute(
            onBackClick = { navController.popBackStack() }
        )
    }
}