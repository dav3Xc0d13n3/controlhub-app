package com.controlhub.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber

/**
 * ControlHub Application entry point.
 *
 * Initializes Hilt dependency injection, sets up logging,
 * and creates notification channels for foreground services.
 */
@HiltAndroidApp
class ControlHubApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        instance = this

        initLogging()
        createNotificationChannels()
    }

    private fun initLogging() {
        if (BuildConfig.ENABLE_LOGGING) {
            Timber.plant(Timber.DebugTree())
            Timber.d("ControlHub %s (%d) starting", BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE)
        }
    }

    private fun createNotificationChannels() {
        val manager = getSystemService(NotificationManager::class.java)

        // SSH session channel
        val sshChannel = NotificationChannel(
            CHANNEL_SSH_SESSIONS,
            getString(R.string.notification_channel_ssh),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Active SSH terminal sessions"
            setShowBadge(false)
        }

        // Server monitoring channel
        val monitoringChannel = NotificationChannel(
            CHANNEL_MONITORING,
            getString(R.string.notification_channel_monitoring),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Server health alerts and monitoring updates"
        }

        // Connection alerts channel
        val connectionChannel = NotificationChannel(
            CHANNEL_CONNECTIONS,
            getString(R.string.notification_channel_connections),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Connection status changes and alerts"
            enableVibration(true)
        }

        manager.createNotificationChannels(
            listOf(sshChannel, monitoringChannel, connectionChannel)
        )
    }

    companion object {
        lateinit var instance: ControlHubApplication
            private set

        const val CHANNEL_SSH_SESSIONS = "ssh_sessions"
        const val CHANNEL_MONITORING = "monitoring"
        const val CHANNEL_CONNECTIONS = "connections"
    }
}
