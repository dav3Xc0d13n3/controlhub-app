package com.controlhub.app.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.controlhub.app.service.MonitoringService
import timber.log.Timber

/**
 * Restarts monitoring service after device reboot if it was previously active.
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        Timber.i("Boot completed — checking if monitoring should restart")

        // Check SharedPreferences for monitoring state
        val prefs = context.getSharedPreferences("controlhub_prefs", Context.MODE_PRIVATE)
        val monitoringEnabled = prefs.getBoolean("monitoring_active", false)

        if (monitoringEnabled) {
            val serviceIntent = Intent(context, MonitoringService::class.java).apply {
                action = MonitoringService.ACTION_START
                putExtra(
                    MonitoringService.EXTRA_INTERVAL_SECONDS,
                    prefs.getInt("monitoring_interval", 30)
                )
            }
            context.startForegroundService(serviceIntent)
            Timber.i("Monitoring service restarted after boot")
        }
    }
}
