package com.controlhub.app.service

import android.app.Notification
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
 * Background service for periodic server health monitoring.
 * Collects metrics via SSH and triggers alerts when thresholds are exceeded.
 */
@AndroidEntryPoint
class MonitoringService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var monitoringJob: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                val intervalSeconds = intent.getIntExtra(EXTRA_INTERVAL_SECONDS, 30)
                startForeground(NOTIFICATION_ID, createNotification("Monitoring servers..."))
                startMonitoring(intervalSeconds)
            }
            ACTION_STOP -> {
                stopMonitoring()
                stopSelf()
            }
        }
        return START_STICKY
    }

    private fun startMonitoring(intervalSeconds: Int) {
        monitoringJob?.cancel()
        monitoringJob = serviceScope.launch {
            Timber.i("Starting monitoring with ${intervalSeconds}s interval")

            while (isActive) {
                try {
                    collectMetrics()
                    checkAlerts()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Timber.e(e, "Monitoring cycle error")
                }

                delay(intervalSeconds * 1000L)
            }
        }
    }

    private suspend fun collectMetrics() {
        // Collect metrics from all monitored connections
        // Store in Room database for charting
        Timber.d("Collecting server metrics")
    }

    private suspend fun checkAlerts() {
        // Compare metrics against configured thresholds
        // Send notifications if thresholds are exceeded
        Timber.d("Checking alert thresholds")
    }

    private fun stopMonitoring() {
        monitoringJob?.cancel()
        monitoringJob = null
    }

    private fun createNotification(text: String): Notification {
        return NotificationCompat.Builder(this, ControlHubApplication.CHANNEL_MONITORING)
            .setContentTitle("ControlHub Monitor")
            .setContentText(text)
            .setSmallIcon(R.drawable.ic_notification)
            .setOngoing(true)
            .build()
    }

    override fun onDestroy() {
        super.onDestroy()
        stopMonitoring()
        serviceScope.cancel()
    }

    companion object {
        const val ACTION_START = "com.controlhub.action.START_MONITORING"
        const val ACTION_STOP = "com.controlhub.action.STOP_MONITORING"
        const val EXTRA_INTERVAL_SECONDS = "interval_seconds"
        private const val NOTIFICATION_ID = 1002
    }
}
