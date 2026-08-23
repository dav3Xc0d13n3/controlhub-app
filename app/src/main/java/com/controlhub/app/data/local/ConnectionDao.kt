package com.controlhub.app.data.local

import androidx.room.*
import com.controlhub.app.data.model.ConnectionConfig
import com.controlhub.app.data.model.ConnectionType
import kotlinx.coroutines.flow.Flow

@Dao
interface ConnectionDao {

    @Query("SELECT * FROM connections ORDER BY sortOrder ASC, name ASC")
    fun observeAll(): Flow<List<ConnectionConfig>>

    @Query("SELECT * FROM connections WHERE type = :type ORDER BY name ASC")
    fun observeByType(type: ConnectionType): Flow<List<ConnectionConfig>>

    @Query("SELECT * FROM connections WHERE isFavorite = 1 ORDER BY name ASC")
    fun observeFavorites(): Flow<List<ConnectionConfig>>

    @Query("SELECT * FROM connections WHERE id = :id")
    suspend fun getById(id: String): ConnectionConfig?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(connection: ConnectionConfig)

    @Update
    suspend fun update(connection: ConnectionConfig)

    @Delete
    suspend fun delete(connection: ConnectionConfig)

    @Query("DELETE FROM connections WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT COUNT(*) FROM connections")
    suspend fun count(): Int
}
