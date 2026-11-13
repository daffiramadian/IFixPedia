
package com.ifixpedia.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.ifixpedia.app.feature.chat.presentation.screens.RoomChatRoute
import com.ifixpedia.app.feature.storagetest.StorageTestScreen
import com.ifixpedia.app.navigation.AppNavGraph
import com.ifixpedia.app.ui.theme.IFixPediaTheme
import dagger.hilt.android.AndroidEntryPoint
import io.github.jan.supabase.SupabaseClient
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var supabase: SupabaseClient

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            IFixPediaTheme {
//                val navController = rememberNavController()
//                AppNavGraph(navController = navController)

                RoomChatRoute(
                    onBackClick = { finish() }
                )
            }
        }
    }
}
