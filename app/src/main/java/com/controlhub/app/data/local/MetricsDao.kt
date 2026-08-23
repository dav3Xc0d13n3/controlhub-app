package com.controlhub.app.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MetricsDao {

    @Query("SELECT * FROM cached_metrics WHERE connectionId = :connectionId ORDER BY timestamp DESC LIMIT :limit")
    fun observeRecent(connectionId: String, limit: Int = 100): Flow<List<CachedMetricEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(metric: CachedMetricEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(metrics: List<CachedMetricEntity>)

    @Query("DELETE FROM cached_metrics WHERE timestamp < :before")
    suspend fun deleteOlderThan(before: Long)

    @Query("DELETE FROM cached_metrics WHERE connectionId = :connectionId")
    suspend fun deleteForConnection(connectionId: String)
}

@Dao
interface ConnectionLogDao {

    @Query("SELECT * FROM connection_logs WHERE connectionId = :connectionId ORDER BY timestamp DESC LIMIT :limit")
    fun observeLogs(connectionId: String, limit: Int = 200): Flow<List<ConnectionLogEntity>>

    @Insert
    suspend fun insert(log: ConnectionLogEntity)

    @Query("DELETE FROM connection_logs WHERE connectionId = :connectionId")
    suspend fun clearForConnection(connectionId: String)
}
