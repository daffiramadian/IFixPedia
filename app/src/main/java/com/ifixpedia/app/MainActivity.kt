package com.ifixpedia.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.ifixpedia.app.data.local.AppLocalDao
import com.ifixpedia.app.navigation.AppNavGraph
import com.ifixpedia.app.ui.theme.AppThemeState
import com.ifixpedia.app.ui.theme.IFixPediaTheme
import dagger.hilt.android.AndroidEntryPoint
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.handleDeeplinks
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var supabase: SupabaseClient

    @Inject
    lateinit var appLocalDao: AppLocalDao

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supabase.handleDeeplinks(intent)

        enableEdgeToEdge()

        setContent {
            val prefs by appLocalDao.observePreferences().collectAsState(initial = null)
            LaunchedEffect(prefs?.isDarkMode) {
                if (prefs != null) {
                    AppThemeState.isDarkMode = prefs?.isDarkMode ?: false
                }
            }

            IFixPediaTheme(darkTheme = AppThemeState.isDarkMode) {
                AppNavGraph()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        supabase.handleDeeplinks(intent)
    }
}
