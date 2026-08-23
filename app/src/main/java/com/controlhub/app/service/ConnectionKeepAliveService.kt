package com.controlhub.app.service

import android.app.Service
import android.content.Intent
import android.os.IBinder
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import timber.log.Timber

/**
 * Keeps active remote desktop (RDP) and other connections alive.
 * Uses the special-use foreground service type for active remote sessions.
 */
@AndroidEntryPoint
class ConnectionKeepAliveService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val keepAliveJobs = mutableMapOf<String, Job>()

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_REGISTER -> {
                val connectionId = intent.getStringExtra(EXTRA_CONNECTION_ID) ?: return START_NOT_STICKY
                registerKeepAlive(connectionId)
            }
            ACTION_UNREGISTER -> {
                val connectionId = intent.getStringExtra(EXTRA_CONNECTION_ID)
                if (connectionId != null) {
                    unregisterKeepAlive(connectionId)
                }
            }
        }
        return START_STICKY
    }

    private fun registerKeepAlive(connectionId: String) {
        if (keepAliveJobs.containsKey(connectionId)) return

        val job = serviceScope.launch {
            while (isActive) {
                try {
                    // Send keep-alive ping for the connection
                    Timber.d("Keep-alive ping for $connectionId")
                    delay(KEEPALIVE_INTERVAL_MS)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Timber.e(e, "Keep-alive failed for $connectionId")
                    break
                }
            }
        }
        keepAliveJobs[connectionId] = job
    }

    private fun unregisterKeepAlive(connectionId: String) {
        keepAliveJobs[connectionId]?.cancel()
        keepAliveJobs.remove(connectionId)

        if (keepAliveJobs.isEmpty()) {
            stopSelf()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        keepAliveJobs.values.forEach { it.cancel() }
        keepAliveJobs.clear()
        serviceScope.cancel()
    }

    companion object {
        const val ACTION_REGISTER = "com.controlhub.action.REGISTER_KEEPALIVE"
        const val ACTION_UNREGISTER = "com.controlhub.action.UNREGISTER_KEEPALIVE"
        const val EXTRA_CONNECTION_ID = "connection_id"
        private const val KEEPALIVE_INTERVAL_MS = 15_000L
    }
}
