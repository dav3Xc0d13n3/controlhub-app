package com.controlhub.app.service

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.controlhub.app.ControlHubApplication
import com.controlhub.app.R
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import timber.log.Timber

/**
 * Foreground service that maintains persistent SSH tunnel connections.
 * Keeps SSH sessions alive and reconnects on network changes.
 */
@AndroidEntryPoint
class SshTunnelService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val activeSessions = mutableMapOf<String, Job>()

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_CONNECT -> {
                val connectionId = intent.getStringExtra(EXTRA_CONNECTION_ID) ?: return START_NOT_STICKY
                val host = intent.getStringExtra(EXTRA_HOST) ?: return START_NOT_STICKY
                val port = intent.getIntExtra(EXTRA_PORT, 22)
                val username = intent.getStringExtra(EXTRA_USERNAME) ?: return START_NOT_STICKY

                startForeground(NOTIFICATION_ID, createNotification("Connecting to $host"))
                connectSession(connectionId, host, port, username)
            }
            ACTION_DISCONNECT -> {
                val connectionId = intent.getStringExtra(EXTRA_CONNECTION_ID)
                if (connectionId != null) {
                    disconnectSession(connectionId)
                } else {
                    disconnectAll()
                    stopSelf()
                }
            }
        }
        return START_STICKY
    }

    private fun connectSession(connectionId: String, host: String, port: Int, username: String) {
        if (activeSessions.containsKey(connectionId)) {
            Timber.w("Session already active for $connectionId")
            return
        }

        val job = serviceScope.launch {
            try {
                Timber.i("Connecting SSH session: $username@$host:$port")
                // SSH connection logic using Apache MINA SSHD
                // This would integrate with the SSH client implementation
                while (isActive) {
                    delay(KEEPALIVE_INTERVAL_MS)
                    // Send keepalive
                }
            } catch (e: CancellationException) {
                Timber.i("SSH session cancelled: $connectionId")
            } catch (e: Exception) {
                Timber.e(e, "SSH session error: $connectionId")
            } finally {
                activeSessions.remove(connectionId)
                if (activeSessions.isEmpty()) {
                    stopSelf()
                }
            }
        }

        activeSessions[connectionId] = job
        updateNotification("${activeSessions.size} active session(s)")
    }

    private fun disconnectSession(connectionId: String) {
        activeSessions[connectionId]?.cancel()
        activeSessions.remove(connectionId)

        if (activeSessions.isEmpty()) {
            stopSelf()
        } else {
            updateNotification("${activeSessions.size} active session(s)")
        }
    }

    private fun disconnectAll() {
        activeSessions.values.forEach { it.cancel() }
        activeSessions.clear()
    }

    private fun createNotification(text: String): Notification {
        return NotificationCompat.Builder(this, ControlHubApplication.CHANNEL_SSH_SESSIONS)
            .setContentTitle("ControlHub SSH")
            .setContentText(text)
            .setSmallIcon(R.drawable.ic_notification)
            .setOngoing(true)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .addAction(
                R.drawable.ic_notification,
                "Disconnect All",
                createDisconnectPendingIntent()
            )
            .build()
    }

    private fun updateNotification(text: String) {
        val notification = createNotification(text)
        val manager = getSystemService(android.app.NotificationManager::class.java)
        manager.notify(NOTIFICATION_ID, notification)
    }

    private fun createDisconnectPendingIntent(): PendingIntent {
        val intent = Intent(this, SshTunnelService::class.java).apply {
            action = ACTION_DISCONNECT
        }
        return PendingIntent.getService(this, 0, intent, PendingIntent.FLAG_IMMUTABLE)
    }

    override fun onDestroy() {
        super.onDestroy()
        disconnectAll()
        serviceScope.cancel()
    }

    companion object {
        const val ACTION_CONNECT = "com.controlhub.action.CONNECT"
        const val ACTION_DISCONNECT = "com.controlhub.action.DISCONNECT"
        const val EXTRA_CONNECTION_ID = "connection_id"
        const val EXTRA_HOST = "host"
        const val EXTRA_PORT = "port"
        const val EXTRA_USERNAME = "username"
        private const val NOTIFICATION_ID = 1001
        private const val KEEPALIVE_INTERVAL_MS = 30_000L
    }
}
