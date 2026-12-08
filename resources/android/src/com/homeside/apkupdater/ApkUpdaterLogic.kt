package com.homeside.apkupdater

/**
 * State of a download, without depending on Android.
 *
 * The native layer maps the `DownloadManager` constants onto this enum, so the
 * part that decides what PHP is told can be tested on a plain JVM, with no
 * emulator and no Robolectric.
 */
enum class DownloadState(val wire: String) {
    Pending("pending"),
    Running("running"),
    Paused("paused"),
    Successful("successful"),
    Failed("failed"),
    Unknown("unknown"),
}

/**
 * The plugin's pure rules: nothing here touches a `Context`, an `Intent` or a
 * cursor.
 *
 * Everything that can go wrong silently —a percentage divided by zero, an id
 * that arrives as a string, a checksum in upper case, a file name containing
 * `../`— lives in this file and has its own test.
 */
object ApkUpdaterLogic {

    fun stateName(state: DownloadState): String = state.wire

    /**
     * Percentage 0..100. An unknown total (0 or negative) is reported as 0
     * instead of dividing by zero; anything past 100% is clamped.
     */
    fun progress(downloaded: Long, total: Long): Int {
        if (total <= 0L || downloaded <= 0L) {
            return 0
        }

        return ((downloaded.toDouble() / total.toDouble()) * 100).toInt().coerceIn(0, 100)
    }

    /**
     * Ids arrive as a number or as a string depending on how the bridge
     * serialises them; anything else (or a non-positive id) is rejected.
     */
    fun parseId(raw: Any?): Long? {
        val id = when (raw) {
            // JSON can hand `42` over as a Double: accept it when it is a whole
            // number, and reject 3.5 instead of silently truncating it to 3.
            is Number -> raw.toLong().takeIf { candidate -> raw.toDouble() == candidate.toDouble() }
            is String -> raw.trim().toLongOrNull()
            else -> null
        } ?: return null

        return if (id > 0L) id else null
    }

    fun isValidSha256(value: String?): Boolean {
        val candidate = value?.trim() ?: return false

        return candidate.length == 64 && candidate.all { character ->
            character.isDigit() || character.lowercaseChar() in 'a'..'f'
        }
    }

    /**
     * Comparison tolerant of case and surrounding whitespace, which is how
     * hashes arrive from a hand-edited manifest.
     */
    fun checksumMatches(actual: String?, expected: String?): Boolean {
        if (actual == null || expected == null) {
            return false
        }

        return actual.trim().equals(expected.trim(), ignoreCase = true)
    }

    fun toHex(bytes: ByteArray): String = bytes.joinToString(separator = "") { byte ->
        "%02x".format(byte)
    }

    /**
     * The file name comes from a remote manifest, so it is treated as untrusted
     * input: no paths, no odd characters, always `.apk`.
     */
    fun safeFileName(raw: String?, fallback: String = "update.apk"): String {
        val candidate = raw
            ?.trim()
            ?.substringAfterLast('/')
            ?.substringAfterLast('\\')
            ?.takeIf { it.isNotEmpty() && it != "." && it != ".." }

        if (candidate == null) {
            return fallback
        }

        val cleaned = candidate
            .replace(Regex("[^A-Za-z0-9._-]"), "_")
            .trimStart('.')

        if (cleaned.isEmpty()) {
            return fallback
        }

        // The limit applies to the final name, leaving room for ".apk".
        val maxLength = 120
        val base = cleaned
            .removeSuffix(".apk")
            .removeSuffix(".APK")
            .take(maxLength - 4)
            .trimEnd('.', '_', '-')

        return if (base.isEmpty()) fallback else "$base.apk"
    }
}
