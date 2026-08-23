package com.controlhub.app.data.model

/**
 * Represents a file or directory entry from an SFTP connection.
 */
data class FileEntry(
    val name: String,
    val path: String,
    val isDirectory: Boolean,
    val size: Long,
    val lastModified: Long,
    val permissions: String,
    val owner: String,
    val group: String,
    val isSymlink: Boolean = false,
    val symlinkTarget: String? = null
) {
    val extension: String
        get() = name.substringAfterLast('.', "")

    val formattedSize: String
        get() {
            if (isDirectory) return "—"
            val units = arrayOf("B", "KB", "MB", "GB", "TB")
            var size = size.toDouble()
            var unitIndex = 0
            while (size >= 1024 && unitIndex < units.size - 1) {
                size /= 1024
                unitIndex++
            }
            return "%.1f %s".format(size, units[unitIndex])
        }

    val isHidden: Boolean
        get() = name.startsWith(".")
}

/**
 * Transfer progress for file upload/download operations.
 */
data class TransferProgress(
    val fileName: String,
    val bytesTransferred: Long,
    val totalBytes: Long,
    val direction: TransferDirection,
    val status: TransferStatus = TransferStatus.IN_PROGRESS
) {
    val percentComplete: Float
        get() = if (totalBytes > 0) (bytesTransferred.toFloat() / totalBytes) * 100f else 0f
}

enum class TransferDirection { UPLOAD, DOWNLOAD }
enum class TransferStatus { PENDING, IN_PROGRESS, COMPLETED, FAILED, CANCELLED }
