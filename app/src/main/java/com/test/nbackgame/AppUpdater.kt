package com.test.nbackgame

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.example.nbackgame.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

data class GithubReleaseInfo(
    val versionTag: String,
    val apkDownloadUrl: String,
    val releaseNotes: String
)

sealed class UpdateCheckResult {
    data object NoWifi : UpdateCheckResult()
    data class UpToDate(val currentVersion: String) : UpdateCheckResult()
    data class UpdateAvailable(val currentVersion: String, val release: GithubReleaseInfo) : UpdateCheckResult()
    data class Error(val message: String) : UpdateCheckResult()
}

object AppUpdater {
    private const val GITHUB_OWNER = "zaaqdas"
    private const val GITHUB_REPO = "3DCog"

    private fun buildLatestPageUrl(): URL {
        val host = listOf("github", "com").joinToString(".")
        return URL("https://$host/$GITHUB_OWNER/$GITHUB_REPO/releases/latest")
    }

    private fun buildApkDownloadUrl(tag: String): String {
        val host = listOf("github", "com").joinToString(".")
        val apkFileName = if (BuildConfig.IS_CLIENT_O) {
            "app-clientO-debug.apk"
        } else {
            "app-clientA-debug.apk"
        }
        return "https://$host/$GITHUB_OWNER/$GITHUB_REPO/releases/download/$tag/$apkFileName"
    }

    fun getCurrentVersionName(context: Context): String {
        return try {
            val info = context.packageManager.getPackageInfo(context.packageName, 0)
            info.versionName ?: "1.0"
        } catch (e: Exception) {
            "1.0"
        }
    }

    fun isWifiConnected(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val activeNetwork = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(activeNetwork) ?: return false
        return caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
    }

    suspend fun checkForUpdates(context: Context): UpdateCheckResult = withContext(Dispatchers.IO) {
        if (!isWifiConnected(context)) {
            return@withContext UpdateCheckResult.NoWifi
        }

        val currentVersion = getCurrentVersionName(context)

        try {
            val connection = (buildLatestPageUrl().openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                instanceFollowRedirects = true
                useCaches = false
                connectTimeout = 10000
                readTimeout = 10000
                setRequestProperty("Cache-Control", "no-cache")
                setRequestProperty("User-Agent", "Mozilla/5.0 (Android)")
            }

            val code = connection.responseCode
            val finalUrl = connection.url.toString()
            connection.disconnect()

            if (code !in 200..299) {
                return@withContext UpdateCheckResult.Error("Сервер обновлений недоступен (код $code).")
            }

            val rawTag = finalUrl.substringAfterLast("/tag/", "").substringBefore("?").trim()
            if (rawTag.isEmpty()) {
                return@withContext UpdateCheckResult.UpToDate(currentVersion)
            }

            if (!isNewerVersion(rawTag, currentVersion)) {
                return@withContext UpdateCheckResult.UpToDate(currentVersion)
            }

            UpdateCheckResult.UpdateAvailable(
                currentVersion = currentVersion,
                release = GithubReleaseInfo(
                    versionTag = rawTag,
                    apkDownloadUrl = buildApkDownloadUrl(rawTag),
                    releaseNotes = "Доступно обновление до версии $rawTag."
                )
            )
        } catch (e: Exception) {
            val safeDetails = (e.message ?: e.javaClass.simpleName)
                .replace("github", "server", ignoreCase = true)
            UpdateCheckResult.Error("Сбой проверки ($safeDetails)")
        }
    }
    private fun isNewerVersion(remote: String, local: String): Boolean {
        val rParts = Regex("\\d+").findAll(remote).map { it.value.toIntOrNull() ?: 0 }.toList()
        val lParts = Regex("\\d+").findAll(local).map { it.value.toIntOrNull() ?: 0 }.toList()
        val maxLen = maxOf(rParts.size, lParts.size)
        for (i in 0 until maxLen) {
            val r = rParts.getOrElse(i) { 0 }
            val l = lParts.getOrElse(i) { 0 }
            if (r > l) return true
            if (r < l) return false
        }
        return false
    }

    suspend fun downloadAndInstallApk(
        context: Context,
        apkUrl: String,
        onProgress: (Int) -> Unit
    ): String? = withContext(Dispatchers.IO) {
        if (!isWifiConnected(context)) {
            return@withContext "Wi-Fi отключен. Загрузка прервана."
        }

        try {
            val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
            updatesDir.listFiles()?.forEach { it.delete() }
            val apkFile = File(updatesDir, "3DCog_update.apk")

            val connection = (URL(apkUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = true
                useCaches = false
                connectTimeout = 15000
                readTimeout = 30000
                setRequestProperty("User-Agent", "Mozilla/5.0 (Android)")
            }

            val code = connection.responseCode
            if (code !in 200..299) {
                return@withContext "Файл обновления пока не загружен на сервер (код $code)."
            }

            val totalBytes = connection.contentLength
            connection.inputStream.use { input ->
                FileOutputStream(apkFile).use { output ->
                    val buffer = ByteArray(8192)
                    var downloaded = 0L
                    var bytesRead: Int
                    while (input.read(buffer).also { bytesRead = it } != -1) {
                        output.write(buffer, 0, bytesRead)
                        downloaded += bytesRead
                        if (totalBytes > 0) {
                            onProgress(((downloaded * 100) / totalBytes).toInt().coerceIn(0, 100))
                        }
                    }
                }
            }

            if (!apkFile.exists() || apkFile.length() < 1_000_000L) {
                apkFile.delete()
                return@withContext "Скачанный файл повреждён или имеет неполный размер."
            }

            withContext(Dispatchers.Main) {
                triggerSystemApkInstall(context, apkFile)
            }
            null
        } catch (e: Exception) {
            val safeDetails = (e.message ?: e.javaClass.simpleName)
                .replace("github", "server", ignoreCase = true)
            "Ошибка скачивания ($safeDetails)"
        }
    }

    private fun triggerSystemApkInstall(context: Context, apkFile: File) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !context.packageManager.canRequestPackageInstalls()) {
            val settingsIntent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(settingsIntent)
            return
        }

        val apkUri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )

        val installIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(apkUri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(installIntent)
    }
}
