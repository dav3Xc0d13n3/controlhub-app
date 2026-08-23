package com.controlhub.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import java.util.Date
import java.util.UUID

/**
 * Supported connection protocols.
 */
enum class ConnectionType {
    SSH,
    SFTP,
    RDP,
    TAILSCALE,
    LAN
}

/**
 * Authentication methods for SSH/SFTP connections.
 */
enum class AuthMethod {
    PASSWORD,
    SSH_KEY,
    SSH_AGENT,
    CERTIFICATE
}

/**
 * Connection status.
 */
enum class ConnectionStatus {
    DISCONNECTED,
    CONNECTING,
    CONNECTED,
    ERROR,
    TIMEOUT
}

/**
 * Core data model representing a saved connection configuration.
 * Persisted via Room database.
 */
@Entity(tableName = "connections")
@TypeConverters(Converters::class)
data class ConnectionConfig(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val type: ConnectionType,
    val host: String,
    val port: Int,
    val username: String? = null,
    val authMethod: AuthMethod = AuthMethod.PASSWORD,
    val sshKeyPath: String? = null,
    val useTls: Boolean = false,
    val tailscaleHostname: String? = null,
    val macAddress: String? = null,        // for Wake-on-LAN
    val tags: List<String> = emptyList(),
    val lastConnected: Date? = null,
    val createdAt: Date = Date(),
    val isFavorite: Boolean = false,
    val sortOrder: Int = 0
)

/**
 * Room type converters for complex types.
 */
class Converters {
    @TypeConverter
    fun fromConnectionType(value: ConnectionType): String = value.name

    @TypeConverter
    fun toConnectionType(value: String): ConnectionType = ConnectionType.valueOf(value)

    @TypeConverter
    fun fromAuthMethod(value: AuthMethod): String = value.name

    @TypeConverter
    fun toAuthMethod(value: String): AuthMethod = AuthMethod.valueOf(value)

    @TypeConverter
    fun fromTimestamp(value: Long?): Date? = value?.let { Date(it) }

    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? = date?.time

    @TypeConverter
    fun fromStringList(value: List<String>): String = value.joinToString(",")

    @TypeConverter
    fun toStringList(value: String): List<String> =
        if (value.isBlank()) emptyList() else value.split(",")
}
