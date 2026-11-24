package com.ifixpedia.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import com.ifixpedia.app.core.notification.NotificationRealtimeManager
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

    @Inject
    lateinit var notificationRealtimeManager: NotificationRealtimeManager

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ -> }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supabase.handleDeeplinks(intent)
        requestNotificationPermissionIfNeeded()
        handleNotificationIntent(intent)

        enableEdgeToEdge()

        setContent {
            val prefs by appLocalDao.observePreferences().collectAsState(initial = null)
            val pendingOpenChatId by notificationRealtimeManager.pendingOpenChatId.collectAsState()
            LaunchedEffect(prefs?.isDarkMode) {
                if (prefs != null) {
                    AppThemeState.isDarkMode = prefs?.isDarkMode ?: false
                }
            }

            IFixPediaTheme(darkTheme = AppThemeState.isDarkMode) {
                AppNavGraph(
                    pendingOpenChatId = pendingOpenChatId,
                    activeChatIdProvider = notificationRealtimeManager::getActiveChatId,
                    onConsumePendingOpenChat = notificationRealtimeManager::consumePendingOpenChat
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        notificationRealtimeManager.setAppForeground(true)
    }

    override fun onStop() {
        notificationRealtimeManager.setAppForeground(false)
        super.onStop()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        supabase.handleDeeplinks(intent)
        handleNotificationIntent(intent)
    }

    private fun handleNotificationIntent(intent: Intent?) {
        val chatId = intent?.getStringExtra(NotificationRealtimeManager.EXTRA_OPEN_CHAT_ID)
        if (!chatId.isNullOrBlank()) {
            notificationRealtimeManager.requestOpenChat(chatId)
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}
