package com.controlhub.app

import com.controlhub.app.core.util.formatBytes
import com.controlhub.app.core.util.formatUptime
import com.controlhub.app.core.util.parseHostPort
import com.controlhub.app.core.util.truncate
import com.controlhub.app.data.model.*
import org.junit.Assert.*
import org.junit.Test

/**
 * Unit tests for core models and utilities.
 */
class ConnectionConfigTest {

    @Test
    fun `connection config creates with default values`() {
        val config = ConnectionConfig(
            name = "Test Server",
            type = ConnectionType.SSH,
            host = "192.168.1.100",
            port = 22,
            username = "admin"
        )

        assertNotNull(config.id)
        assertEquals("Test Server", config.name)
        assertEquals(ConnectionType.SSH, config.type)
        assertEquals(22, config.port)
        assertEquals(AuthMethod.PASSWORD, config.authMethod)
        assertFalse(config.isFavorite)
    }

    @Test
    fun `server metrics health check`() {
        val healthy = ServerMetrics(
            connectionId = "test",
            cpuUsagePercent = 50f,
            memoryUsedMb = 4096,
            memoryTotalMb = 8192,
            diskUsedGb = 50f,
            diskTotalGb = 200f,
            networkRxKbps = 1000,
            networkTxKbps = 500,
            uptimeSeconds = 86400,
            loadAverage = listOf(1.0f, 0.8f, 0.5f),
            processCount = 150
        )
        assertTrue(healthy.isHealthy)

        val unhealthy = healthy.copy(cpuUsagePercent = 95f)
        assertFalse(unhealthy.isHealthy)
    }

    @Test
    fun `file entry formatted size`() {
        val file = FileEntry(
            name = "data.bin",
            path = "/home/user/data.bin",
            isDirectory = false,
            size = 1536000,
            lastModified = System.currentTimeMillis(),
            permissions = "-rw-r--r--",
            owner = "user",
            group = "user"
        )

        assertEquals("1.5 MB", file.formattedSize)
        assertEquals("bin", file.extension)
        assertFalse(file.isHidden)
    }

    @Test
    fun `hidden file detection`() {
        val hidden = FileEntry(
            name = ".bashrc",
            path = "/home/user/.bashrc",
            isDirectory = false,
            size = 256,
            lastModified = 0,
            permissions = "-rw-r--r--",
            owner = "user",
            group = "user"
        )
        assertTrue(hidden.isHidden)
    }

    @Test
    fun `uptime formatting`() {
        assertEquals("1d 0h 0m 0s", 86400L.formatUptime())
        assertEquals("2h 30m 15s", 9015L.formatUptime())
        assertEquals("45s", 45L.formatUptime())
    }

    @Test
    fun `bytes formatting`() {
        assertEquals("1.0 KB", 1024L.formatBytes())
        assertEquals("1.5 MB", 1572864L.formatBytes())
        assertEquals("2.0 GB", 2147483648L.formatBytes())
    }

    @Test
    fun `host port parsing`() {
        assertEquals("example.com" to 22, "example.com:22".parseHostPort(22))
        assertEquals("example.com" to 22, "example.com".parseHostPort(22))
        assertEquals("192.168.1.1" to 3389, "192.168.1.1:3389".parseHostPort(3389))
    }

    @Test
    fun `string truncation`() {
        assertEquals("Hello", "Hello".truncate(10))
        assertEquals("Hello\u2026", "Hello World".truncate(6))
    }

    @Test
    fun `transfer progress calculation`() {
        val progress = TransferProgress(
            fileName = "backup.tar.gz",
            bytesTransferred = 500_000_000,
            totalBytes = 1_000_000_000,
            direction = TransferDirection.UPLOAD
        )
        assertEquals(50f, progress.percentComplete, 0.01f)
    }
}
