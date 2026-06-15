package com.usbflasher.core.download

import android.content.Context
import android.util.Log
import com.usbflasher.data.models.DownloadState
import com.usbflasher.data.models.OSEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.concurrent.TimeUnit

private const val TAG = "ISODownloader"

class ISODownloader(private val context: Context) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(0, TimeUnit.SECONDS) // no timeout for large files
        .build()

    private val downloadDir: File
        get() = File(context.getExternalFilesDir(null), "ISOs").also { it.mkdirs() }

    // ─── Download with progress ───────────────────────────────────────────────

    fun download(osEntry: OSEntry): Flow<DownloadState> = flow {
        emit(DownloadState.Idle)

        val outputFile = File(downloadDir, getFileName(osEntry))

        // Resume if partial file exists
        val existingBytes = if (outputFile.exists()) outputFile.length() else 0L

        if (outputFile.exists() && outputFile.length() == osEntry.fileSize) {
            Log.d(TAG, "File already downloaded: ${outputFile.path}")
            emit(DownloadState.Done(outputFile.absolutePath))
            return@flow
        }

        val request = Request.Builder()
            .url(osEntry.downloadUrl)
            .apply {
                if (existingBytes > 0) {
                    header("Range", "bytes=$existingBytes-") // resume support
                }
            }
            .build()

        withContext(Dispatchers.IO) {
            try {
                val response = client.newCall(request).execute()
                if (!response.isSuccessful) {
                    throw Exception("HTTP ${response.code}: ${response.message}")
                }

                val body = response.body ?: throw Exception("Empty response body")
                val contentLength = body.contentLength()
                val totalBytes = if (contentLength > 0) existingBytes + contentLength else osEntry.fileSize

                val buffer = ByteArray(8192)
                var downloadedBytes = existingBytes
                val startTime = System.currentTimeMillis()

                FileOutputStream(outputFile, existingBytes > 0).use { fos ->
                    body.byteStream().use { input ->
                        var bytesRead: Int
                        while (input.read(buffer).also { bytesRead = it } != -1) {
                            fos.write(buffer, 0, bytesRead)
                            downloadedBytes += bytesRead

                            val elapsed = (System.currentTimeMillis() - startTime) / 1000f
                            val speedKBps = if (elapsed > 0) ((downloadedBytes - existingBytes) / 1024f / elapsed) else 0f
                            val progress = if (totalBytes > 0) downloadedBytes.toFloat() / totalBytes else 0f

                            emit(DownloadState.Downloading(
                                progress = progress.coerceIn(0f, 1f),
                                downloadedBytes = downloadedBytes,
                                totalBytes = totalBytes,
                                speedKBps = speedKBps
                            ))
                        }
                    }
                }

                // Verify checksum if available
                if (osEntry.checksum.isNotEmpty() && !osEntry.checksum.contains("verify_at_runtime")) {
                    emit(DownloadState.Verifying)
                    val verified = verifyChecksum(outputFile, osEntry.checksum)
                    if (!verified) {
                        outputFile.delete()
                        emit(DownloadState.Error("Checksum verification failed. File deleted."))
                        return@withContext
                    }
                }

                Log.d(TAG, "Download complete: ${outputFile.absolutePath}")
                emit(DownloadState.Done(outputFile.absolutePath))

            } catch (e: Exception) {
                Log.e(TAG, "Download failed", e)
                emit(DownloadState.Error(e.message ?: "Unknown download error"))
            }
        }
    }

    // ─── SHA256 checksum verification ────────────────────────────────────────

    private fun verifyChecksum(file: File, expectedChecksum: String): Boolean {
        return try {
            val expected = expectedChecksum
                .removePrefix("sha256:")
                .removePrefix("md5:")
                .lowercase()
                .trim()

            val algorithm = if (expectedChecksum.startsWith("sha256:")) "SHA-256" else "MD5"
            val digest = MessageDigest.getInstance(algorithm)

            file.inputStream().use { input ->
                val buffer = ByteArray(8192)
                var read: Int
                while (input.read(buffer).also { read = it } != -1) {
                    digest.update(buffer, 0, read)
                }
            }

            val actual = digest.digest().joinToString("") { "%02x".format(it) }
            Log.d(TAG, "Checksum: expected=$expected actual=$actual")
            actual == expected
        } catch (e: Exception) {
            Log.w(TAG, "Checksum verification error: ${e.message}")
            false
        }
    }

    // ─── File management ──────────────────────────────────────────────────────

    private fun getFileName(osEntry: OSEntry): String {
        val url = osEntry.downloadUrl
        return url.substringAfterLast('/')
    }

    fun getCachedFilePath(osEntry: OSEntry): String? {
        val file = File(downloadDir, getFileName(osEntry))
        return if (file.exists() && file.length() > 0) file.absolutePath else null
    }

    fun deleteCache(osEntry: OSEntry): Boolean {
        val file = File(downloadDir, getFileName(osEntry))
        return file.delete()
    }

    fun getCacheSize(): Long {
        return downloadDir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }

    fun formatSize(bytes: Long): String {
        val gb = bytes / (1024.0 * 1024.0 * 1024.0)
        val mb = bytes / (1024.0 * 1024.0)
        return if (gb >= 1.0) "%.1f GB".format(gb) else "%.0f MB".format(mb)
    }
}
