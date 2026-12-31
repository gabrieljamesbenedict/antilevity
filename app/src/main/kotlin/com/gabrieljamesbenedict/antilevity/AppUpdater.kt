package com.gabrieljamesbenedict.antilevity

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

class AppUpdater(private val activity: AppCompatActivity) {

    private val executor = Executors.newSingleThreadExecutor()
    private val prefs by lazy {
        activity.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    data class ReleaseInfo(
        val tagName: String,
        val version: String,
        val notes: String,
        val apkUrl: String,
        val apkSize: Long,
        val sha256: String?
    )

    fun checkForUpdates(force: Boolean = false) {
        cleanupOldApk()

        val now = System.currentTimeMillis()
        val lastCheck = prefs.getLong(KEY_LAST_CHECK_MS, 0L)
        if (!force && now - lastCheck < CHECK_INTERVAL_MS) {
            return
        }

        executor.execute {
            val release = fetchLatestRelease() ?: return@execute
            prefs.edit().putLong(KEY_LAST_CHECK_MS, System.currentTimeMillis()).apply()

            val currentVersion = getCurrentVersionName()
            if (!isNewerVersion(release.version, currentVersion)) {
                return@execute
            }

            activity.runOnUiThread {
                if (isActivityUnavailable()) return@runOnUiThread
                promptUpdate(release, currentVersion)
            }
        }
    }

    fun shutdown() {
        executor.shutdownNow()
    }

    private fun promptUpdate(release: ReleaseInfo, currentVersion: String) {
        val summary = buildString {
            append("A new version of Antilevity is available ($currentVersion → ${release.version}).")
            if (release.notes.isNotBlank()) {
                append("\n\n")
                append(release.notes.take(MAX_NOTES_LENGTH))
                if (release.notes.length > MAX_NOTES_LENGTH) append("…")
            }
        }

        AlertDialog.Builder(activity)
            .setTitle("Update available")
            .setMessage(summary)
            .setPositiveButton("Update") { _, _ ->
                startUpdate(release)
            }
            .setNegativeButton("Later", null)
            .show()
    }

    private fun startUpdate(release: ReleaseInfo) {
        if (!activity.packageManager.canRequestPackageInstalls()) {
            AlertDialog.Builder(activity)
                .setTitle("Allow app installs")
                .setMessage(
                    "To install updates directly inside Antilevity, please allow " +
                        "\"Install unknown apps\" on the next screen, then tap Update again."
                )
                .setPositiveButton("Open settings") { _, _ ->
                    val settingsIntent = Intent(
                        Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                        Uri.parse("package:${activity.packageName}")
                    )
                    activity.startActivity(settingsIntent)
                }
                .setNegativeButton("Cancel", null)
                .show()
            return
        }

        downloadAndInstall(release)
    }

    private fun downloadAndInstall(release: ReleaseInfo) {
        val cancelled = AtomicBoolean(false)

        val padding = (24 * activity.resources.displayMetrics.density).toInt()
        val container = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(padding, padding / 2, padding, padding / 4)
        }
        val statusText = TextView(activity).apply {
            text = "Connecting…"
        }
        val progressBar = ProgressBar(
            activity,
            null,
            android.R.attr.progressBarStyleHorizontal
        ).apply {
            isIndeterminate = true
            max = 100
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = padding / 2
            }
        }
        container.addView(statusText)
        container.addView(progressBar)

        val dialog = AlertDialog.Builder(activity)
            .setTitle("Downloading ${release.tagName}")
            .setView(container)
            .setCancelable(false)
            .setNegativeButton("Cancel") { _, _ ->
                cancelled.set(true)
            }
            .show()

        executor.execute {
            val updatesDir = File(activity.cacheDir, UPDATES_DIR).apply { mkdirs() }
            val apkFile = File(updatesDir, UPDATE_APK_NAME)
            if (apkFile.exists()) apkFile.delete()

            try {
                val connection = (URL(release.apkUrl).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    instanceFollowRedirects = true
                    connectTimeout = CONNECT_TIMEOUT_MS
                    readTimeout = READ_TIMEOUT_MS
                    setRequestProperty("User-Agent", USER_AGENT)
                }

                val responseCode = connection.responseCode
                if (responseCode != HttpURLConnection.HTTP_OK) {
                    throw IllegalStateException("Download failed (HTTP $responseCode)")
                }

                val totalBytes = if (connection.contentLengthLong > 0) {
                    connection.contentLengthLong
                } else {
                    release.apkSize
                }

                val digest = MessageDigest.getInstance("SHA-256")
                var downloadedBytes = 0L
                val buffer = ByteArray(16 * 1024)

                connection.inputStream.use { input ->
                    FileOutputStream(apkFile).use { output ->
                        while (true) {
                            if (cancelled.get()) {
                                apkFile.delete()
                                return@execute
                            }
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            digest.update(buffer, 0, read)
                            downloadedBytes += read

                            val percent = if (totalBytes > 0) {
                                ((downloadedBytes * 100) / totalBytes).toInt().coerceIn(0, 100)
                            } else {
                                -1
                            }

                            activity.runOnUiThread {
                                if (isActivityUnavailable() || cancelled.get()) return@runOnUiThread
                                if (percent >= 0) {
                                    progressBar.isIndeterminate = false
                                    progressBar.progress = percent
                                    statusText.text = formatProgress(downloadedBytes, totalBytes, percent)
                                } else {
                                    progressBar.isIndeterminate = true
                                    statusText.text = "Downloaded ${formatMb(downloadedBytes)}"
                                }
                            }
                        }
                        output.flush()
                    }
                }
                connection.disconnect()

                if (release.sha256 != null) {
                    val actualHash = digest.digest().joinToString("") { "%02x".format(it) }
                    if (!actualHash.equals(release.sha256, ignoreCase = true)) {
                        apkFile.delete()
                        throw SecurityException("Downloaded APK failed integrity check.")
                    }
                }

                activity.runOnUiThread {
                    if (dialog.isShowing) dialog.dismiss()
                    if (isActivityUnavailable() || cancelled.get()) return@runOnUiThread
                    launchInstaller(apkFile)
                }
            } catch (e: Exception) {
                apkFile.delete()
                activity.runOnUiThread {
                    if (dialog.isShowing) dialog.dismiss()
                    if (isActivityUnavailable() || cancelled.get()) return@runOnUiThread
                    Toast.makeText(
                        activity,
                        e.message ?: "Update download failed.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    private fun launchInstaller(apkFile: File) {
        val apkUri = FileProvider.getUriForFile(
            activity,
            "${activity.packageName}.fileprovider",
            apkFile
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(apkUri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            activity.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(
                activity,
                "Could not open package installer.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun fetchLatestRelease(): ReleaseInfo? {
        var connection: HttpURLConnection? = null
        return try {
            connection = (URL(LATEST_RELEASE_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", USER_AGENT)
            }

            if (connection.responseCode != HttpURLConnection.HTTP_OK) return null

            val body = connection.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val tagName = json.optString("tag_name").trim()
            if (tagName.isEmpty()) return null

            val assets = json.optJSONArray("assets") ?: return null
            var apkUrl: String? = null
            var apkSize = -1L
            var sha256: String? = null

            for (i in 0 until assets.length()) {
                val asset = assets.getJSONObject(i)
                val name = asset.optString("name")
                if (name.endsWith(".apk", ignoreCase = true)) {
                    apkUrl = asset.optString("browser_download_url")
                    apkSize = asset.optLong("size", -1L)
                    val digestRaw = asset.optString("digest", "")
                    if (digestRaw.startsWith("sha256:", ignoreCase = true)) {
                        sha256 = digestRaw.substringAfter(':').trim()
                    }
                    break
                }
            }

            if (apkUrl.isNullOrBlank()) return null

            ReleaseInfo(
                tagName = tagName,
                version = tagName.removePrefix("v").removePrefix("V"),
                notes = json.optString("body", "").trim(),
                apkUrl = apkUrl,
                apkSize = apkSize,
                sha256 = sha256
            )
        } catch (_: Exception) {
            null
        } finally {
            connection?.disconnect()
        }
    }

    private fun getCurrentVersionName(): String {
        return try {
            @Suppress("DEPRECATION")
            activity.packageManager.getPackageInfo(activity.packageName, 0).versionName ?: "0.0.0"
        } catch (_: Exception) {
            "0.0.0"
        }
    }

    private fun isNewerVersion(remote: String, current: String): Boolean {
        val remoteParts = parseVersionParts(remote)
        val currentParts = parseVersionParts(current)
        val maxLen = maxOf(remoteParts.size, currentParts.size)
        for (i in 0 until maxLen) {
            val r = remoteParts.getOrElse(i) { 0 }
            val c = currentParts.getOrElse(i) { 0 }
            if (r != c) return r > c
        }
        return false
    }

    private fun parseVersionParts(version: String): List<Int> {
        return version
            .substringBefore('-')
            .substringBefore('+')
            .split('.')
            .map { it.trim().toIntOrNull() ?: 0 }
    }

    private fun cleanupOldApk() {
        try {
            val apkFile = File(File(activity.cacheDir, UPDATES_DIR), UPDATE_APK_NAME)
            if (apkFile.exists()) apkFile.delete()
        } catch (_: Exception) {
            // Ignore cleanup errors.
        }
    }

    private fun isActivityUnavailable(): Boolean {
        return activity.isFinishing || activity.isDestroyed
    }

    private fun formatProgress(downloaded: Long, total: Long, percent: Int): String {
        return "${formatMb(downloaded)} / ${formatMb(total)} ($percent%)"
    }

    private fun formatMb(bytes: Long): String {
        val mb = bytes / (1024.0 * 1024.0)
        return String.format("%.1f MB", mb)
    }

    companion object {
        private const val LATEST_RELEASE_URL =
            "https://api.github.com/repos/gabrieljamesbenedict/antilevity/releases/latest"
        private const val USER_AGENT = "Antilevity-Android"
        private const val PREFS_NAME = "app_updater"
        private const val KEY_LAST_CHECK_MS = "last_check_ms"
        private const val CHECK_INTERVAL_MS = 12L * 60L * 60L * 1000L
        private const val CONNECT_TIMEOUT_MS = 10_000
        private const val READ_TIMEOUT_MS = 30_000
        private const val MAX_NOTES_LENGTH = 500
        private const val UPDATES_DIR = "updates"
        private const val UPDATE_APK_NAME = "update.apk"
    }
}
