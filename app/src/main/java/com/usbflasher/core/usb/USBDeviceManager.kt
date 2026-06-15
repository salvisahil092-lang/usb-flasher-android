package com.usbflasher.core.usb

import android.content.Context
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import android.util.Log
import com.usbflasher.data.models.USBDeviceInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val TAG = "USBDeviceManager"

class USBDeviceManager(private val context: Context) {

    private val usbManager = context.getSystemService(Context.USB_SERVICE) as UsbManager

    // ─── Detect connected USB drives ──────────────────────────────────────────

    suspend fun getConnectedDevices(): List<USBDeviceInfo> = withContext(Dispatchers.IO) {
        val devices = mutableListOf<USBDeviceInfo>()

        // Try root-based detection first (most reliable)
        if (RootExecutor.isRooted()) {
            devices.addAll(detectViaRoot())
        }

        // Supplement with Android USB Host API
        if (devices.isEmpty()) {
            devices.addAll(detectViaUsbApi())
        }

        Log.d(TAG, "Found ${devices.size} USB device(s)")
        devices
    }

    // ─── Root-based detection (reads /proc/partitions) ────────────────────────

    private suspend fun detectViaRoot(): List<USBDeviceInfo> {
        val devicePaths = RootExecutor.findUsbDevices()
        return devicePaths.mapNotNull { path ->
            try {
                val size = RootExecutor.getDeviceSize(path)
                if (size < 64 * 1024 * 1024) return@mapNotNull null // skip <64MB

                val vendorResult = RootExecutor.execute(
                    "cat /sys/block/${path.substringAfterLast('/')}/device/vendor 2>/dev/null"
                )
                val modelResult = RootExecutor.execute(
                    "cat /sys/block/${path.substringAfterLast('/')}/device/model 2>/dev/null"
                )

                USBDeviceInfo(
                    devicePath = path,
                    deviceName = "${vendorResult.output.trim()} ${modelResult.output.trim()}".trim()
                        .ifEmpty { "USB Drive" },
                    sizeBytes = size,
                    vendor = vendorResult.output.trim(),
                    product = modelResult.output.trim()
                )
            } catch (e: Exception) {
                Log.w(TAG, "Failed to get info for $path: ${e.message}")
                null
            }
        }
    }

    // ─── USB Host API detection ───────────────────────────────────────────────

    private fun detectViaUsbApi(): List<USBDeviceInfo> {
        return usbManager.deviceList.values
            .filter { it.isMassStorage() }
            .map { device ->
                USBDeviceInfo(
                    devicePath = "/dev/block/sda", // best guess without root
                    deviceName = device.productName ?: "USB Drive",
                    sizeBytes = 0L,
                    vendor = device.manufacturerName ?: "",
                    product = device.productName ?: ""
                )
            }
    }

    // ─── USB Host API permission ──────────────────────────────────────────────

    fun hasPermission(device: UsbDevice): Boolean = usbManager.hasPermission(device)

    fun requestPermission(device: UsbDevice, pendingIntent: android.app.PendingIntent) {
        usbManager.requestPermission(device, pendingIntent)
    }

    // ─── Unmount device before flashing ──────────────────────────────────────

    suspend fun unmountDevice(devicePath: String): Boolean {
        return RootExecutor.unmountDevice(devicePath)
    }

    // ─── Check if USB is mass storage class ──────────────────────────────────

    private fun UsbDevice.isMassStorage(): Boolean {
        for (i in 0 until interfaceCount) {
            val iface = getInterface(i)
            if (iface.interfaceClass == 8) return true // USB_CLASS_MASS_STORAGE
        }
        return false
    }
}
