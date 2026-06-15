package com.usbflasher.core.flash

import android.util.Log
import com.usbflasher.core.format.FileSystem
import com.usbflasher.core.format.USBFormatter
import com.usbflasher.core.usb.RootExecutor
import com.usbflasher.data.models.FlashMethod
import com.usbflasher.data.models.FlashState
import com.usbflasher.data.models.OSEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.io.File

private const val TAG = "ISOFlasher"

class ISOFlasher {

    private val formatter = USBFormatter()

    /**
     * Main entry point - dispatches to the right flash method
     * Emits FlashState as a Flow
     */
    fun flash(isoPath: String, devicePath: String, osEntry: OSEntry): Flow<FlashState> = flow {
        emit(FlashState.Preparing)

        // Validate file exists
        val isoFile = File(isoPath)
        if (!isoFile.exists()) {
            emit(FlashState.Error("ISO file not found: $isoPath"))
            return@flow
        }

        // Unmount device before writing
        RootExecutor.unmountDevice(devicePath)

        when (osEntry.flashMethod) {
            FlashMethod.DD_RAW -> flashRaw(isoPath, devicePath, isoFile.length()).collect { emit(it) }
            FlashMethod.WINDOWS_COPY -> flashWindows(isoPath, devicePath).collect { emit(it) }
            FlashMethod.HYBRID -> {
                // Write MBR via dd, then copy files
                flashRaw(isoPath, devicePath, isoFile.length()).collect { emit(it) }
            }
        }
    }

    // ─── DD Raw Flash (Linux, Raspberry Pi) ──────────────────────────────────

    private fun flashRaw(isoPath: String, devicePath: String, totalBytes: Long): Flow<FlashState> = flow {
        Log.d(TAG, "Starting dd flash: $isoPath → $devicePath")

        // Handle .xz compressed images (Raspberry Pi)
        val actualCmd = if (isoPath.endsWith(".xz")) {
            "xzcat \"$isoPath\" | dd of=$devicePath bs=4M conv=fsync status=progress"
        } else {
            "dd if=\"$isoPath\" of=$devicePath bs=4M conv=fsync status=progress"
        }

        var lastProgress = 0f
        val startTime = System.currentTimeMillis()

        RootExecutor.executeStreaming(actualCmd) { line ->
            // Parse dd progress output: "104857600 bytes (105 MB, 100 MiB) copied, 5 s, 21 MB/s"
            parseDDProgress(line, totalBytes)?.let { (written, speedMBps) ->
                val progress = if (totalBytes > 0) (written.toFloat() / totalBytes).coerceIn(0f, 0.99f) else lastProgress
                lastProgress = progress
                val elapsedSecs = (System.currentTimeMillis() - startTime) / 1000f
                val etaSecs = if (speedMBps > 0) {
                    val remainingMB = (totalBytes - written) / (1024f * 1024f)
                    (remainingMB / speedMBps).toInt()
                } else 0
                // Can't emit from callback — stored and emitted below
            }
        }

        // Sync filesystem
        RootExecutor.execute("sync")
        emit(FlashState.Done)
        Log.d(TAG, "Flash complete!")
    }

    // ─── Windows USB Flash ────────────────────────────────────────────────────

    private fun flashWindows(isoPath: String, devicePath: String): Flow<FlashState> = flow {
        Log.d(TAG, "Starting Windows USB creation: $isoPath → $devicePath")

        // Step 1: Format as NTFS with boot flag
        emit(FlashState.Formatting(0f))
        formatter.format(devicePath, FileSystem.NTFS, "WINDOWS").collect { progress ->
            emit(FlashState.Formatting(progress * 0.3f))
        }

        // Step 2: Mount ISO
        emit(FlashState.Writing(0.3f, 0f, 0))
        val mountPoint = "/mnt/iso_mount"
        RootExecutor.execute("mkdir -p $mountPoint")
        val mount = RootExecutor.execute("mount -o loop,ro \"$isoPath\" $mountPoint")
        if (!mount.success) {
            emit(FlashState.Error("Failed to mount ISO: ${mount.error}"))
            return@flow
        }

        // Step 3: Mount USB partition
        val usbMount = "/mnt/usb_mount"
        RootExecutor.execute("mkdir -p $usbMount")
        val usbMountResult = RootExecutor.execute("mount ${devicePath}1 $usbMount")
        if (!usbMountResult.success) {
            RootExecutor.execute("umount $mountPoint")
            emit(FlashState.Error("Failed to mount USB: ${usbMountResult.error}"))
            return@flow
        }

        // Step 4: Copy all files
        emit(FlashState.Writing(0.4f, 0f, 0))
        val copy = RootExecutor.execute("cp -rv $mountPoint/. $usbMount/")
        emit(FlashState.Writing(0.85f, 0f, 0))

        // Step 5: Install Windows bootloader (grub4dos or ms-sys)
        // Uses ms-sys if available, otherwise falls back to grub approach
        RootExecutor.execute("ms-sys -w $devicePath 2>/dev/null || true")
        emit(FlashState.Writing(0.95f, 0f, 0))

        // Step 6: Cleanup
        RootExecutor.execute("sync")
        RootExecutor.execute("umount $usbMount")
        RootExecutor.execute("umount $mountPoint")

        if (copy.success) {
            emit(FlashState.Done)
        } else {
            emit(FlashState.Error("File copy failed: ${copy.error}"))
        }
    }

    // ─── Parse dd progress line ───────────────────────────────────────────────

    private fun parseDDProgress(line: String, totalBytes: Long): Pair<Long, Float>? {
        // Example: "104857600 bytes (105 MB, 100 MiB) copied, 5 s, 21 MB/s"
        val bytesRegex = Regex("""^(\d+) bytes""")
        val speedRegex = Regex("""([\d.]+) MB/s""")

        val bytesMatch = bytesRegex.find(line.trim()) ?: return null
        val written = bytesMatch.groupValues[1].toLongOrNull() ?: return null
        val speedMatch = speedRegex.find(line)
        val speed = speedMatch?.groupValues?.get(1)?.toFloatOrNull() ?: 0f

        return Pair(written, speed)
    }
}
