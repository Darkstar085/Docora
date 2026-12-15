package com.sipun.docora.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

data class AppReleaseInfo(
    val versionName: String,
    val title: String,
    val notes: String,
    val releaseDate: String?,
    val htmlUrl: String,
    val apkUrl: String?,
    val apkSizeBytes: Long
)

sealed interface UpdateCheckResult {
    data class UpdateAvailable(val release: AppReleaseInfo) : UpdateCheckResult
    data object UpToDate : UpdateCheckResult
    data class Error(val message: String) : UpdateCheckResult
}

class AppUpdater(private val context: Context) {

    companion object {
        private const val LATEST_RELEASE_API =
            "https://api.github.com/repos/Darkstar085/Docora/releases/latest"

        internal fun isNewerVersion(remote: String, current: String): Boolean {
            val remoteParts = remote.split('.', '-', '+').mapNotNull { it.toIntOrNull() }
            val currentParts = current.split('.', '-', '+').mapNotNull { it.toIntOrNull() }
            val maxLen = maxOf(remoteParts.size, currentParts.size)
            for (i in 0 until maxLen) {
                val r = remoteParts.getOrElse(i) { 0 }
                val c = currentParts.getOrElse(i) { 0 }
                if (r != c) return r > c
            }
            return false
        }
    }

    fun currentVersionName(): String =
        runCatching {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.0.0"
        }.getOrDefault("1.0.0")

    fun canInstallPackages(): Boolean =
        context.packageManager.canRequestPackageInstalls()

    fun installPermissionIntent(): Intent =
        Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            Uri.fromParts("package", context.packageName, null)
        )

    suspend fun checkForUpdate(): UpdateCheckResult = withContext(Dispatchers.IO) {
        runCatching {
            val connection = (URL(LATEST_RELEASE_API).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 10_000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "Docora-Android/${currentVersionName()}")
            }
            try {
                val code = connection.responseCode
                if (code == HttpURLConnection.HTTP_NOT_FOUND) {
                    return@withContext UpdateCheckResult.UpToDate
                }
                if (code !in 200..299) {
                    return@withContext UpdateCheckResult.Error("GitHub returned HTTP $code")
                }
                val body = connection.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(body)
                val tag = json.optString("tag_name").trim()
                val remoteVersion = tag.removePrefix("v").removePrefix("V").trim()
                if (remoteVersion.isEmpty() || !isNewerVersion(remoteVersion, currentVersionName())) {
                    return@withContext UpdateCheckResult.UpToDate
                }
                val assets = json.optJSONArray("assets")
                var chosenUrl: String? = null
                var chosenSize = 0L
                val supportedAbis = Build.SUPPORTED_ABIS.toList()
                if (assets != null) {
                    val apkAssets = buildList {
                        for (i in 0 until assets.length()) {
                            val asset = assets.optJSONObject(i) ?: continue
                            val name = asset.optString("name")
                            if (name.endsWith(".apk", ignoreCase = true)) {
                                add(
                                    Triple(
                                        name,
                                        asset.optString("browser_download_url"),
                                        asset.optLong("size", 0L)
                                    )
                                )
                            }
                        }
                    }
                    val abiMatch = apkAssets.firstOrNull { (name, _, _) ->
                        supportedAbis.any { abi -> name.contains(abi, ignoreCase = true) }
                    } ?: apkAssets.firstOrNull()
                    if (abiMatch != null && abiMatch.second.isNotBlank()) {
                        chosenUrl = abiMatch.second
                        chosenSize = abiMatch.third
                    }
                }
                val publishedAt = json.optString("published_at")
                    .takeIf { it.length >= 10 }
                    ?.substring(0, 10)
                UpdateCheckResult.UpdateAvailable(
                    AppReleaseInfo(
                        versionName = remoteVersion,
                        title = json.optString("name").ifBlank { "Docora v$remoteVersion" },
                        notes = json.optString("body").ifBlank { "New release available." },
                        releaseDate = publishedAt,
                        htmlUrl = json.optString("html_url")
                            .ifBlank { "https://github.com/Darkstar085/Docora/releases/latest" },
                        apkUrl = chosenUrl,
                        apkSizeBytes = chosenSize
                    )
                )
            } finally {
                connection.disconnect()
            }
        }.getOrElse { error ->
            if (error is CancellationException) throw error
            UpdateCheckResult.Error(error.message ?: "Unable to check for updates.")
        }
    }

    suspend fun downloadApk(
        apkUrl: String,
        onProgress: (downloadedBytes: Long, totalBytes: Long) -> Unit
    ): File = withContext(Dispatchers.IO) {
        val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
        val partFile = File(updatesDir, "docora-update.apk.part")
        val targetFile = File(updatesDir, "docora-update.apk")
        partFile.delete()
        targetFile.delete()

        val connection = (URL(apkUrl).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            instanceFollowRedirects = true
            connectTimeout = 15_000
            readTimeout = 30_000
            setRequestProperty("User-Agent", "Docora-Android/${currentVersionName()}")
        }
        try {
            val code = connection.responseCode
            if (code !in 200..299) {
                error("Download failed (HTTP $code)")
            }
            val total = connection.contentLengthLong
            var downloaded = 0L
            connection.inputStream.use { input ->
                partFile.outputStream().use { output ->
                    val buffer = ByteArray(16 * 1024)
                    while (true) {
                        coroutineContext.ensureActive()
                        val read = input.read(buffer)
                        if (read <= 0) break
                        output.write(buffer, 0, read)
                        downloaded += read
                        onProgress(downloaded, total)
                    }
                }
            }
            if (!partFile.renameTo(targetFile)) {
                partFile.copyTo(targetFile, overwrite = true)
                partFile.delete()
            }
            targetFile
        } finally {
            connection.disconnect()
        }
    }

    fun installApk(apkFile: File) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}
