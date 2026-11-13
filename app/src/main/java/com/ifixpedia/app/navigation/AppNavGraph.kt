package com.ifixpedia.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.ifixpedia.app.feature.chat.presentation.screens.RoomChatRoute

object Screen {
    const val ROOM_CHAT = "room_chat"
    const val STORAGE_TEST = "storage_test"
}

@Composable
fun AppNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.ROOM_CHAT,
        modifier = modifier
    ) {
        composable(Screen.ROOM_CHAT) {
            RoomChatRoute(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        // Jika StorageTestScreen masih ingin disimpan untuk uji coba lain
        /*
        composable(Screen.STORAGE_TEST) {
            StorageTestScreen()
        }
        */
    }
}