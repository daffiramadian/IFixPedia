package com.ifixpedia.app

import android.app.Application
import com.ifixpedia.app.core.notification.NotificationRealtimeManager
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class iFixpediaApp : Application() {

    @Inject
    lateinit var notificationRealtimeManager: NotificationRealtimeManager

    override fun onCreate() {
        super.onCreate()
        notificationRealtimeManager.start()
    }
}