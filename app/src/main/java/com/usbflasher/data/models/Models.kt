package com.usbflasher.data.models

// ─── OS Category ────────────────────────────────────────────────────────────

enum class OSCategory {
    WINDOWS, LINUX, RASPBERRY_PI
}

// ─── Raspberry Pi Models ─────────────────────────────────────────────────────

enum class RaspberryPiModel(val displayName: String, val arch: String) {
    RPI_1("Raspberry Pi 1", "armv6"),
    RPI_2("Raspberry Pi 2", "armv7"),
    RPI_3("Raspberry Pi 3", "armv8 / 64-bit"),
    RPI_4("Raspberry Pi 4", "armv8 / 64-bit"),
    RPI_5("Raspberry Pi 5", "armv8 / 64-bit"),
    RPI_ZERO("Raspberry Pi Zero", "armv6"),
    RPI_ZERO_2W("Raspberry Pi Zero 2 W", "armv8 / 64-bit"),
    RPI_400("Raspberry Pi 400", "armv8 / 64-bit")
}

// ─── Flash Method ─────────────────────────────────────────────────────────────

enum class FlashMethod {
    DD_RAW,          // dd if=iso of=device bs=4M  — Linux ISOs, RPi images
    WINDOWS_COPY,    // Format NTFS + copy files + inject bootloader
    HYBRID            // dd first sector then copy (some ISOs)
}

// ─── OS Entry ─────────────────────────────────────────────────────────────────

data class OSEntry(
    val id: String,
    val name: String,
    val version: String,
    val category: OSCategory,
    val description: String,
    val downloadUrl: String,
    val fileSize: Long,            // bytes
    val checksum: String,          // SHA256
    val flashMethod: FlashMethod,
    val architecture: String = "x86_64",
    val raspberryPiModels: List<RaspberryPiModel> = emptyList(), // empty = not RPi
    val isRecommended: Boolean = false,
    val iconRes: String = ""       // drawable resource name
)

// ─── USB Device Info ──────────────────────────────────────────────────────────

data class USBDeviceInfo(
    val devicePath: String,     // e.g. /dev/sda
    val deviceName: String,     // e.g. "SanDisk Ultra"
    val sizeBytes: Long,
    val vendor: String = "",
    val product: String = "",
    val isWritable: Boolean = true
) {
    val sizeFormatted: String get() {
        val gb = sizeBytes / (1024.0 * 1024.0 * 1024.0)
        val mb = sizeBytes / (1024.0 * 1024.0)
        return if (gb >= 1.0) "%.1f GB".format(gb) else "%.0f MB".format(mb)
    }
}

// ─── Flash State ──────────────────────────────────────────────────────────────

sealed class FlashState {
    object Idle : FlashState()
    object Preparing : FlashState()
    data class Formatting(val progress: Float) : FlashState()
    data class Writing(val progress: Float, val speedMBps: Float, val etaSecs: Int) : FlashState()
    data class Verifying(val progress: Float) : FlashState()
    object Done : FlashState()
    data class Error(val message: String, val cause: Throwable? = null) : FlashState()
}

// ─── Download State ───────────────────────────────────────────────────────────

sealed class DownloadState {
    object Idle : DownloadState()
    data class Downloading(
        val progress: Float,
        val downloadedBytes: Long,
        val totalBytes: Long,
        val speedKBps: Float
    ) : DownloadState()
    object Verifying : DownloadState()
    data class Done(val filePath: String) : DownloadState()
    data class Error(val message: String) : DownloadState()
}
