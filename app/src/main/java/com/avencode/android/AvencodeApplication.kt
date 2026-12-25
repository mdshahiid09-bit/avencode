package com.avencode.android

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.avencode.android.cloud.CloudServerConfig
import com.avencode.android.taskagent.liveactivity.AgyLiveActivityRuntime
import com.avencode.android.taskagent.liveactivity.AgyTaskForegroundService
import com.avencode.android.terminal.VenomLinuxEnvManager

class AvencodeApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
        runCatching { CloudServerConfig.init(this) }
        runCatching { AgyLiveActivityRuntime.init(this, CloudServerConfig.getBaseUrl()) }
        runCatching { VenomLinuxEnvManager.refreshState(this) }
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = getSystemService(NotificationManager::class.java) ?: return
        if (nm.getNotificationChannel(CHANNEL_UNIFIED_STATUS) == null) {
            nm.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_UNIFIED_STATUS,
                    "AVENCODE Cloud Tasks",
                    NotificationManager.IMPORTANCE_MIN
                ).apply {
                    description = "Shows background task state for AVENCODE Cloud"
                    setShowBadge(false)
                }
            )
        }
        if (nm.getNotificationChannel(CHANNEL_APP_UPDATES) == null) {
            nm.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_APP_UPDATES,
                    "Task Notifications",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Notifies when background Antigravity cloud tasks complete"
                }
            )
        }
        runCatching { AgyTaskForegroundService.ensureChannels(this) }
    }

    companion object {
        const val CHANNEL_UNIFIED_STATUS = "avencode_unified_status"
        const val CHANNEL_APP_UPDATES = "avencode_task_updates"
        const val UNIFIED_FOREGROUND_NOTIFICATION_ID = 7701
    }
}
