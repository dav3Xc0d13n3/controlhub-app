package com.controlhub.app.data.model

import java.util.Date

/**
 * Real-time server metrics collected via SSH or monitoring agent.
 */
data class ServerMetrics(
    val connectionId: String,
    val timestamp: Date = Date(),
    val cpuUsagePercent: Float,
    val memoryUsedMb: Long,
    val memoryTotalMb: Long,
    val diskUsedGb: Float,
    val diskTotalGb: Float,
    val networkRxKbps: Long,
    val networkTxKbps: Long,
    val uptimeSeconds: Long,
    val loadAverage: List<Float>,       // 1min, 5min, 15min
    val processCount: Int,
    val temperature: Float? = null,     // Celsius, if available
    val osInfo: String? = null,
    val kernelVersion: String? = null
) {
    val memoryUsagePercent: Float
        get() = if (memoryTotalMb > 0) (memoryUsedMb.toFloat() / memoryTotalMb) * 100f else 0f

    val diskUsagePercent: Float
        get() = if (diskTotalGb > 0) (diskUsedGb / diskTotalGb) * 100f else 0f

    val isHealthy: Boolean
        get() = cpuUsagePercent < 90f && memoryUsagePercent < 90f && diskUsagePercent < 90f
}

/**
 * Historical metrics data point for charting.
 */
data class MetricsHistoryPoint(
    val timestamp: Long,
    val cpuPercent: Float,
    val memoryPercent: Float,
    val diskPercent: Float,
    val networkKbps: Long
)

/**
 * Alert threshold configuration.
 */
data class AlertThresholds(
    val cpuWarningPercent: Float = 80f,
    val cpuCriticalPercent: Float = 95f,
    val memoryWarningPercent: Float = 80f,
    val memoryCriticalPercent: Float = 95f,
    val diskWarningPercent: Float = 80f,
    val diskCriticalPercent: Float = 95f,
    val pollIntervalSeconds: Int = 30
)
