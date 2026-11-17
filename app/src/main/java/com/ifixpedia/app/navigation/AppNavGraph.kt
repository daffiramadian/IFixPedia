package com.ifixpedia.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import com.ifixpedia.app.feature.chat.navigation.RoomChatDestination
import com.ifixpedia.app.feature.chat.navigation.chatGraph



@Composable
fun AppNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost (
        navController = navController,
        startDestination = RoomChatDestination(chatId = "6bd77c74-756a-43f9-a74e-6e19eaaf3d5d"),
        modifier = modifier
    ) {
        chatGraph(navController = navController)
    }
}