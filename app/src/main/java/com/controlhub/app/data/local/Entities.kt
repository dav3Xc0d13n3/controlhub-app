package com.controlhub.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date
import java.util.UUID

@Entity(tableName = "cached_metrics")
data class CachedMetricEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val connectionId: String,
    val timestamp: Long,
    val cpuPercent: Float,
    val memoryPercent: Float,
    val diskPercent: Float,
    val networkKbps: Long
)

@Entity(tableName = "connection_logs")
data class ConnectionLogEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val connectionId: String,
    val timestamp: Long = Date().time,
    val event: String,
    val details: String? = null,
    val isError: Boolean = false
)
