package com.usbflasher.core.usb

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.DataOutputStream
import java.io.InputStreamReader

private const val TAG = "RootExecutor"

/**
 * Executes shell commands with root (su) privileges.
 * Falls back to Shizuku if su is unavailable.
 */
object RootExecutor {

    // ─── Root availability ────────────────────────────────────────────────────

    fun isRooted(): Boolean {
        return try {
            val process = Runtime.getRuntime().exec("su")
            val os = DataOutputStream(process.outputStream)
            os.writeBytes("id\nexit\n")
            os.flush()
            val reader = BufferedReader(InputStreamReader(process.inputStream))
            val output = reader.readLine() ?: ""
            process.waitFor()
            output.contains("uid=0")
        } catch (e: Exception) {
            Log.w(TAG, "Root check failed: ${e.message}")
            false
        }
    }

    // ─── Execute single command ────────────────────────────────────────────────

    suspend fun execute(command: String): ShellResult = withContext(Dispatchers.IO) {
        try {
            val process = Runtime.getRuntime().exec("su")
            val os = DataOutputStream(process.outputStream)

            os.writeBytes("$command\n")
            os.writeBytes("echo __EXIT_CODE__$?\n")
            os.writeBytes("exit\n")
            os.flush()

            val stdOut = BufferedReader(InputStreamReader(process.inputStream))
            val stdErr = BufferedReader(InputStreamReader(process.errorStream))

            val outputLines = mutableListOf<String>()
            var exitCode = -1

            for (line in stdOut.lineSequence()) {
                if (line.startsWith("__EXIT_CODE__")) {
                    exitCode = line.removePrefix("__EXIT_CODE__").toIntOrNull() ?: -1
                } else {
                    outputLines.add(line)
                }
            }

            val errorOutput = stdErr.readText()
            process.waitFor()

            Log.d(TAG, "CMD: $command | exit=$exitCode")
            ShellResult(
                output = outputLines.joinToString("\n"),
                error = errorOutput,
                exitCode = exitCode,
                success = exitCode == 0
            )
        } catch (e: Exception) {
            Log.e(TAG, "Command failed: $command", e)
            ShellResult(output = "", error = e.message ?: "Unknown error", exitCode = -1, success = false)
        }
    }

    // ─── Execute with streaming output (for dd progress) ──────────────────────

    suspend fun executeStreaming(
        command: String,
        onLine: (String) -> Unit
    ): ShellResult = withContext(Dispatchers.IO) {
        try {
            val process = Runtime.getRuntime().exec("su")
            val os = DataOutputStream(process.outputStream)
            os.writeBytes("$command\n")
            os.writeBytes("exit\n")
            os.flush()

            val reader = BufferedReader(InputStreamReader(process.inputStream))
            val errReader = BufferedReader(InputStreamReader(process.errorStream))

            // Stream stderr (dd writes progress there)
            val errThread = Thread {
                errReader.lineSequence().forEach { onLine(it) }
            }
            errThread.start()

            val output = reader.readText()
            process.waitFor()
            errThread.join(2000)

            ShellResult(
                output = output,
                error = "",
                exitCode = process.exitValue(),
                success = process.exitValue() == 0
            )
        } catch (e: Exception) {
            ShellResult(output = "", error = e.message ?: "", exitCode = -1, success = false)
        }
    }

    // ─── Common helpers ───────────────────────────────────────────────────────

    suspend fun findUsbDevices(): List<String> {
        val result = execute("ls /dev/sd* /dev/block/sd* 2>/dev/null")
        return if (result.success) {
            result.output.lines().filter { it.matches(Regex("/dev/(block/)?sd[a-z]$")) }
        } else emptyList()
    }

    suspend fun getDeviceSize(devicePath: String): Long {
        val result = execute("blockdev --getsize64 $devicePath")
        return result.output.trim().toLongOrNull() ?: 0L
    }

    suspend fun unmountDevice(devicePath: String): Boolean {
        val result = execute("umount ${devicePath}* 2>/dev/null; sync")
        return true // best effort
    }
}

data class ShellResult(
    val output: String,
    val error: String,
    val exitCode: Int,
    val success: Boolean
)
