package com.usbflasher.core.format

import android.util.Log
import com.usbflasher.core.usb.RootExecutor
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

private const val TAG = "USBFormatter"

enum class FileSystem { FAT32, NTFS, EXFAT, EXT4 }

class USBFormatter {

    /**
     * Formats the USB device with the chosen filesystem.
     * Emits progress 0.0–1.0 as a Flow.
     */
    fun format(devicePath: String, fileSystem: FileSystem, label: String = "USB"): Flow<Float> = flow {
        emit(0.0f)

        // Step 1: Unmount
        RootExecutor.execute("umount ${devicePath}* 2>/dev/null")
        emit(0.1f)

        // Step 2: Wipe partition table
        val wipe = RootExecutor.execute("wipefs -a $devicePath")
        if (!wipe.success) throw Exception("Failed to wipe device: ${wipe.error}")
        emit(0.2f)

        // Step 3: Create new MBR partition table
        val parted = RootExecutor.execute(
            "parted -s $devicePath mklabel msdos"
        )
        if (!parted.success) throw Exception("Failed to create partition table: ${parted.error}")
        emit(0.3f)

        // Step 4: Create primary partition
        val mkpart = RootExecutor.execute(
            "parted -s $devicePath mkpart primary ${fileSystem.partedType()} 1MiB 100%"
        )
        if (!mkpart.success) throw Exception("Failed to create partition: ${mkpart.error}")
        emit(0.5f)

        // Step 5: Set boot flag for Windows/FAT
        if (fileSystem == FileSystem.FAT32 || fileSystem == FileSystem.NTFS) {
            RootExecutor.execute("parted -s $devicePath set 1 boot on")
        }
        emit(0.6f)

        // Step 6: Format partition
        val partition = "${devicePath}1"
        val formatCmd = when (fileSystem) {
            FileSystem.FAT32 -> "mkfs.fat -F 32 -n \"$label\" $partition"
            FileSystem.NTFS  -> "mkfs.ntfs -f -L \"$label\" $partition"
            FileSystem.EXFAT -> "mkfs.exfat -n \"$label\" $partition"
            FileSystem.EXT4  -> "mkfs.ext4 -L \"$label\" $partition"
        }

        Log.d(TAG, "Format cmd: $formatCmd")
        val format = RootExecutor.execute(formatCmd)
        if (!format.success) throw Exception("Format failed: ${format.error}")
        emit(0.9f)

        // Step 7: Sync
        RootExecutor.execute("sync")
        emit(1.0f)

        Log.d(TAG, "Format complete: $devicePath as $fileSystem")
    }

    private fun FileSystem.partedType(): String = when (this) {
        FileSystem.FAT32 -> "fat32"
        FileSystem.NTFS  -> "ntfs"
        FileSystem.EXFAT -> "fat32" // parted uses fat32 label for exfat too
        FileSystem.EXT4  -> "ext4"
    }
}
