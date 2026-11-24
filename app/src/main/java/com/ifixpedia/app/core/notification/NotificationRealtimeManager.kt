package com.ifixpedia.app.core.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.ifixpedia.app.BuildConfig
import com.ifixpedia.app.MainActivity
import com.ifixpedia.app.R
import com.ifixpedia.app.data.local.AppLocalDao
import com.ifixpedia.app.feature.service_order.domain.model.AppNotificationItem
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.annotations.SupabaseExperimental
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.filter.FilterOperation
import io.github.jan.supabase.postgrest.query.filter.FilterOperator
import io.github.jan.supabase.realtime.selectAsFlow
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.util.Collections
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton

fun isChatNotification(item: AppNotificationItem): Boolean =
    item.category.equals("chat", ignoreCase = true) ||
        item.relatedEntityType.equals("chat", ignoreCase = true)

fun extractChatIdToOpen(item: AppNotificationItem): String? =
    item.relatedEntityId
        ?.trim()
        ?.takeIf { it.isNotBlank() && isChatNotification(item) }

fun shouldShowSystemNotification(
    item: AppNotificationItem,
    seenIds: Set<String>,
    activeChatId: String?,
    isAppInForeground: Boolean,
    notificationsEnabled: Boolean
): Boolean {
    if (!notificationsEnabled || item.id.isBlank() || item.id in seenIds || item.isRead) {
        return false
    }
    if (isAppInForeground &&
        isChatNotification(item) &&
        !activeChatId.isNullOrBlank() &&
        item.relatedEntityId == activeChatId
    ) {
        return false
    }
    return true
}

@Serializable
private data class RealtimeNotificationDto(
    val id: String,
    @SerialName("user_id") val userId: String = "",
    val category: String = "servis",
    val title: String = "",
    val body: String = "",
    @SerialName("related_entity_type") val relatedEntityType: String? = null,
    @SerialName("related_entity_id") val relatedEntityId: String? = null,
    @SerialName("is_read") val isRead: Boolean = false,
    @SerialName("created_at") val createdAt: String? = null
) {
    fun toDomain(): AppNotificationItem = AppNotificationItem(
        id = id,
        category = category,
        title = title,
        body = body,
        relatedEntityType = relatedEntityType,
        relatedEntityId = relatedEntityId,
        isRead = isRead,
        createdAt = createdAt
    )
}

@Singleton
class NotificationRealtimeManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val supabase: SupabaseClient,
    private val appLocalDao: AppLocalDao
) {
    companion object {
        const val CHANNEL_ID_CHAT = "ifixpedia_chat_notifications"
        const val EXTRA_OPEN_CHAT_ID = "extra_open_chat_id"
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val started = AtomicBoolean(false)

    private val _liveNotifications = MutableStateFlow<List<AppNotificationItem>?>(null)
    val liveNotifications: StateFlow<List<AppNotificationItem>?> = _liveNotifications.asStateFlow()

    private val _pendingOpenChatId = MutableStateFlow<String?>(null)
    val pendingOpenChatId: StateFlow<String?> = _pendingOpenChatId.asStateFlow()

    @Volatile
    private var activeChatId: String? = null

    @Volatile
    private var isAppInForeground: Boolean = false

    private var observeJob: Job? = null
    private var observedUserId: String? = null
    private val seenIds = Collections.synchronizedSet(mutableSetOf<String>())

    fun ensureNotificationChannel() {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        val existing = manager.getNotificationChannel(CHANNEL_ID_CHAT)
        if (existing != null) return
        val channel = NotificationChannel(
            CHANNEL_ID_CHAT,
            "Pesan & Aktivitas Servis",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Notifikasi pesan chat masuk dan pembaruan status servis."
            enableVibration(true)
        }
        manager.createNotificationChannel(channel)
    }

    fun start() {
        if (!started.compareAndSet(false, true)) return
        ensureNotificationChannel()
        if (BuildConfig.SUPABASE_URL.isBlank() || BuildConfig.SUPABASE_ANON_KEY.isBlank()) return

        scope.launch {
            supabase.auth.sessionStatus.collect { status ->
                when (status) {
                    is SessionStatus.Authenticated -> {
                        val uid = supabase.auth.currentUserOrNull()?.id.orEmpty()
                        if (uid.isNotBlank() && uid != observedUserId) {
                            startObservingForUser(uid)
                        }
                    }
                    is SessionStatus.NotAuthenticated -> stopObserving()
                    else -> Unit
                }
            }
        }
    }

    @OptIn(SupabaseExperimental::class)
    private fun startObservingForUser(userId: String) {
        observeJob?.cancel()
        observedUserId = userId
        seenIds.clear()
        _liveNotifications.value = null

        observeJob = scope.launch {
            while (isActive) {
                var initialSnapshotCaptured = seenIds.isNotEmpty()
                try {
                    supabase.from("notifications")
                        .selectAsFlow(
                            primaryKey = RealtimeNotificationDto::id,
                            filter = FilterOperation("user_id", FilterOperator.EQ, userId)
                        )
                        .collect { rows ->
                            val sorted = rows
                                .map { it.toDomain() }
                                .sortedByDescending { it.createdAt.orEmpty() }
                            _liveNotifications.value = sorted

                            if (!initialSnapshotCaptured) {
                                sorted.forEach { seenIds.add(it.id) }
                                initialSnapshotCaptured = true
                            } else {
                                val notificationsEnabled = runCatching {
                                    appLocalDao.getPreferences()?.notifServiceUpdates ?: true
                                }.getOrDefault(true)

                                sorted.asReversed().forEach { item ->
                                    if (shouldShowSystemNotification(
                                            item = item,
                                            seenIds = seenIds,
                                            activeChatId = activeChatId,
                                            isAppInForeground = isAppInForeground,
                                            notificationsEnabled = notificationsEnabled
                                        )
                                    ) {
                                        showSystemNotification(item)
                                    }
                                    seenIds.add(item.id)
                                }
                            }
                        }
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Throwable) {
                    delay(10_000L)
                }
            }
        }
    }

    private fun stopObserving() {
        observeJob?.cancel()
        observeJob = null
        observedUserId = null
        seenIds.clear()
        _liveNotifications.value = null
    }

    fun setActiveChatId(chatId: String?) {
        activeChatId = chatId?.trim()?.takeIf { it.isNotBlank() }
    }

    fun clearActiveChatId(chatId: String) {
        if (activeChatId == chatId) {
            activeChatId = null
        }
    }

    fun getActiveChatId(): String? = activeChatId

    fun setAppForeground(inForeground: Boolean) {
        isAppInForeground = inForeground
    }

    fun requestOpenChat(chatId: String?) {
        val clean = chatId?.trim()?.takeIf { it.isNotBlank() } ?: return
        _pendingOpenChatId.value = clean
    }

    fun consumePendingOpenChat() {
        _pendingOpenChatId.value = null
    }

    private fun showSystemNotification(item: AppNotificationItem) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        ensureNotificationChannel()
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            extractChatIdToOpen(item)?.let { chatId ->
                putExtra(EXTRA_OPEN_CHAT_ID, chatId)
            }
        }
        val requestCode = item.id.hashCode()
        val pendingIntent = PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID_CHAT)
            .setSmallIcon(R.drawable.section00_bell)
            .setContentTitle(item.title.ifBlank { "iFixPedia" })
            .setContentText(item.body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(item.body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(requestCode, notification)
        }
    }
}
