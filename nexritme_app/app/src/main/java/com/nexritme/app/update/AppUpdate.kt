package com.nexritme.app.update

import android.content.Context
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

internal data class AppUpdate(
    val versionName: String,
    val apkUrl: String,
    val sha256Url: String?,
    val notesUrl: String
)

internal enum class UpdateMode { TELL_ME, DOWNLOAD_ASK, AUTO_INSTALL }

internal object UpdatePrefs {
    private const val NAME = "nexritme_updates"
    private fun prefs(context: Context) =
        context.getSharedPreferences(NAME, Context.MODE_PRIVATE)

    fun autoCheck(context: Context): Boolean =
        prefs(context).getBoolean("auto_check", true)

    fun setAutoCheck(context: Context, value: Boolean) {
        prefs(context).edit().putBoolean("auto_check", value).apply()
    }

    fun mode(context: Context): UpdateMode =
        runCatching {
            UpdateMode.valueOf(
                prefs(context).getString("mode", UpdateMode.TELL_ME.name)!!
            )
        }.getOrDefault(UpdateMode.TELL_ME)

    fun setMode(context: Context, mode: UpdateMode) {
        prefs(context).edit().putString("mode", mode.name).apply()
    }

    fun lastCheckMillis(context: Context): Long =
        prefs(context).getLong("last_check", 0L)

    fun setLastCheckMillis(context: Context, value: Long) {
        prefs(context).edit().putLong("last_check", value).apply()
    }
}

internal object AppUpdater {
    private const val API_URL =
        "https://api.github.com/repos/fahmirizrev/NexRitme/releases/latest"
    private const val LATEST_URL =
        "https://github.com/fahmirizrev/NexRitme/releases/latest"
    const val CHECK_INTERVAL_MILLIS = 24L * 60L * 60L * 1000L

    /** Returns the latest release when it is newer than [currentVersion]. */
    fun checkForUpdate(currentVersion: String): AppUpdate? {
        val update = fetchLatestFromApi() ?: fetchLatestFromRedirect()
        return update?.takeIf { isNewer(it.versionName, currentVersion) }
    }

    private fun fetchLatestFromApi(): AppUpdate? = runCatching {
        val json = JSONObject(httpGetText(API_URL))
        val tag = json.getString("tag_name")
        val assets = json.getJSONArray("assets")
        var apkUrl: String? = null
        var shaUrl: String? = null
        for (i in 0 until assets.length()) {
            val asset = assets.getJSONObject(i)
            val name = asset.getString("name")
            val url = asset.getString("browser_download_url")
            when {
                name.endsWith(".apk") -> apkUrl = url
                name.endsWith(".apk.sha256") -> shaUrl = url
            }
        }
        val apk = apkUrl ?: return@runCatching null
        AppUpdate(
            versionName = tag.removePrefix("v"),
            apkUrl = apk,
            sha256Url = shaUrl,
            notesUrl = json.optString("html_url", LATEST_URL)
        )
    }.getOrNull()

    /** Fallback when the GitHub API is rate-limited: follow the latest-release redirect. */
    private fun fetchLatestFromRedirect(): AppUpdate? = runCatching {
        val connection = open(LATEST_URL)
        connection.instanceFollowRedirects = false
        val location = connection.getHeaderField("Location") ?: return@runCatching null
        connection.disconnect()
        val tag = location.substringAfterLast("/tag/").substringBefore("?")
        if (tag.isBlank() || tag == location) return@runCatching null
        val base = "https://github.com/fahmirizrev/NexRitme/releases/download/$tag"
        AppUpdate(
            versionName = tag.removePrefix("v"),
            apkUrl = "$base/NexRitme-$tag.apk",
            sha256Url = "$base/NexRitme-$tag.apk.sha256",
            notesUrl = location
        )
    }.getOrNull()

    /**
     * Downloads the APK into cache and verifies its SHA-256 against the
     * release checksum asset when present. Returns the verified file.
     */
    fun downloadAndVerify(context: Context, update: AppUpdate): File {
        val dir = File(context.cacheDir, "updates").apply { mkdirs() }
        val target = File(dir, "NexRitme-v${update.versionName}.apk")
        val connection = open(update.apkUrl)
        connection.inputStream.use { input ->
            target.outputStream().use { output -> input.copyTo(output) }
        }
        val expected = update.sha256Url?.let { url ->
            runCatching {
                httpGetText(url).trim().split(Regex("\\s+")).first().lowercase()
            }.getOrNull()
        }
        if (expected != null) {
            val actual = sha256Hex(target)
            check(actual == expected) {
                "Downloaded update failed SHA-256 verification."
            }
        }
        return target
    }

    fun sha256Hex(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    private fun open(url: String): HttpURLConnection =
        (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15_000
            readTimeout = 30_000
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "NexRitme-Android")
        }

    private fun httpGetText(url: String): String {
        val connection = open(url)
        check(connection.responseCode in 200..299) {
            "HTTP ${connection.responseCode}"
        }
        return connection.inputStream.bufferedReader().use { it.readText() }
    }

    /** Semver-ish compare; a -dev/-beta suffix sorts below the plain release. */
    fun isNewer(candidate: String, current: String): Boolean =
        compareVersions(candidate, current) > 0

    fun compareVersions(a: String, b: String): Int {
        fun parts(version: String): Pair<List<Int>, Boolean> {
            val clean = version.trim().removePrefix("v")
            val core = clean.substringBefore("-")
            val prerelease = clean.contains("-")
            val numbers = core.split(".").map { it.toIntOrNull() ?: 0 }
            return numbers to prerelease
        }
        val (aNumbers, aPre) = parts(a)
        val (bNumbers, bPre) = parts(b)
        for (i in 0 until maxOf(aNumbers.size, bNumbers.size)) {
            val diff = aNumbers.getOrElse(i) { 0 } - bNumbers.getOrElse(i) { 0 }
            if (diff != 0) return diff
        }
        return when {
            aPre == bPre -> 0
            aPre -> -1
            else -> 1
        }
    }
}
