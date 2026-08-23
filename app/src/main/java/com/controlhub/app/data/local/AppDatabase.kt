package com.controlhub.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.controlhub.app.data.model.ConnectionConfig
import com.controlhub.app.data.model.Converters

/**
 * Room database for ControlHub.
 * Stores connection configurations, cached metrics, and user preferences.
 */
@Database(
    entities = [
        ConnectionConfig::class,
        CachedMetricEntity::class,
        ConnectionLogEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun connectionDao(): ConnectionDao
    abstract fun metricsDao(): MetricsDao
    abstract fun connectionLogDao(): ConnectionLogDao
}
