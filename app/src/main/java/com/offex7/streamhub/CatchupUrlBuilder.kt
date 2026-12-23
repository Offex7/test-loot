package com.offex7.streamhub

import java.net.URI
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Builds URLs for common IPTV catch-up conventions.
 * Unix placeholders {utc}/{start} and {lutc}/{end} are epoch seconds;
 * {duration} is seconds. Xtream Codes uses local date/time and minutes in its
 * /timeshift/ URL, so it is generated separately.
 */
internal object CatchupUrlBuilder {
    private const val DEFAULT_WINDOW_SECONDS = 60L * 60L
    private const val MAX_WINDOW_SECONDS = 3L * 60L * 60L
    // Placeholder parsing is deliberately regex-free: a malformed Pattern must
    // never prevent CatchupUrlBuilder from initializing and taking down app startup.
    private val xtreamDateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd:HH-mm", Locale.US)

    fun normalizeMode(value: String?): String? = when (value?.trim()?.lowercase(Locale.ROOT)) {
        "append" -> "append"
        "default" -> "default"
        "shift", "timeshift" -> "shift"
        "flussonic", "flussonic-hls" -> "flussonic"
        "flussonic-ts", "fs" -> "flussonic-ts"
        "xc", "xtream", "xtream-codes", "xtream_codes" -> "xc"
        else -> null
    }

    fun build(channel: StreamItem, nowEpochSeconds: Long = System.currentTimeMillis() / 1000L): String? =
        runCatching { buildInternal(channel, nowEpochSeconds) }.getOrNull()

    private fun buildInternal(channel: StreamItem, nowEpochSeconds: Long): String? {
        if (channel.url.isBlank()) return null
        val mode = normalizeMode(channel.catchupMode)
        val source = channel.catchupSource?.trim()?.takeIf { it.isNotEmpty() }
        val hasCatchupMetadata = source != null || mode != null || (channel.catchupDays ?: 0) > 0
        if (!hasCatchupMetadata) return null
        // catchup-days is archive retention; request a bounded segment, not the entire retention period.
        val windowSeconds = if ((channel.catchupDays ?: 0) > 0) MAX_WINDOW_SECONDS else DEFAULT_WINDOW_SECONDS
        val end = nowEpochSeconds.coerceAtLeast(1L)
        val start = (end - windowSeconds).coerceAtLeast(1L)
        val durationSeconds = (end - start).coerceAtLeast(1L)
        val xtream = parseXtreamLiveUrl(channel.url)
        val values = placeholderValues(start, end, durationSeconds, xtream)
        val expandedSource = if (source == null) null else expand(source, values) ?: return null

        val archiveUrl = when (mode) {
            "shift" -> if (expandedSource != null) appendToLiveUrl(channel.url, expandedSource)
                else appendQuery(channel.url, "utc=$start&lutc=$end")
            "append" -> expandedSource?.let { appendToLiveUrl(channel.url, it) }
            "flussonic" -> expandedSource?.let { resolveAgainstLiveUrl(channel.url, it) }
                ?: buildFlussonicUrl(channel.url, start, durationSeconds, "archive")
            "flussonic-ts" -> expandedSource?.let { resolveAgainstLiveUrl(channel.url, it) }
                ?: buildFlussonicUrl(channel.url, start, durationSeconds, "video")
            "xc" -> expandedSource?.let { resolveAgainstLiveUrl(channel.url, it) }
                ?: buildXtreamUrl(channel.url, start, durationSeconds)
            "default" -> expandedSource?.let { resolveAgainstLiveUrl(channel.url, it) }
                ?: if (xtream != null) buildXtreamUrl(channel.url, start, durationSeconds) else null
            null -> expandedSource?.let { resolveAgainstLiveUrl(channel.url, it) }
                ?: if ((channel.catchupDays ?: 0) > 0 && xtream != null) buildXtreamUrl(channel.url, start, durationSeconds) else null
            else -> expandedSource?.let { resolveAgainstLiveUrl(channel.url, it) }
        }
        return archiveUrl?.takeIf(::isHttpUrl)
    }

    private fun placeholderValues(
        start: Long,
        end: Long,
        durationSeconds: Long,
        xtream: XtreamLiveParts?
    ): Map<String, String> {
        val localStart = Instant.ofEpochSecond(start).atZone(ZoneId.systemDefault())
        return buildMap {
            put("utc", start.toString())
            put("start", start.toString())
            put("from", start.toString())
            put("lutc", end.toString())
            put("end", end.toString())
            put("to", end.toString())
            put("duration", durationSeconds.toString())
            put("duration_seconds", durationSeconds.toString())
            put("duration_minutes", (durationSeconds / 60L).coerceAtLeast(1L).toString())
            put("utcnow", end.toString())
            xtream?.let {
                put("username", it.username)
                put("password", it.password)
                put("stream", it.streamFile.substringBeforeLast('.', it.streamFile))
                put("stream_id", it.streamFile.substringBeforeLast('.', it.streamFile))
                put("extension", it.streamFile.substringAfterLast('.', "ts"))
            }
            // Common Kodi-style date placeholders. Uppercase M is minutes; lowercase m is month.
            put("Y", localStart.year.toString())
            put("y", (localStart.year % 100).toString().padStart(2, '0'))
            put("m", localStart.monthValue.toString().padStart(2, '0'))
            put("d", localStart.dayOfMonth.toString().padStart(2, '0'))
            put("H", localStart.hour.toString().padStart(2, '0'))
            put("M", localStart.minute.toString().padStart(2, '0'))
            put("S", localStart.second.toString().padStart(2, '0'))
            put("yyyy", localStart.year.toString())
            put("MM", localStart.monthValue.toString().padStart(2, '0'))
            put("dd", localStart.dayOfMonth.toString().padStart(2, '0'))
            put("HH", localStart.hour.toString().padStart(2, '0'))
            put("mm", localStart.minute.toString().padStart(2, '0'))
            put("ss", localStart.second.toString().padStart(2, '0'))
        }
    }

    private fun expand(template: String, values: Map<String, String>): String? {
        val result = StringBuilder(template.length)
        var index = 0
        while (index < template.length) {
            val tokenStart = when {
                template[index] == '
    private fun tokenValue(name: String, values: Map<String, String>): String? =
        values[name] ?: values[name.lowercase(Locale.ROOT)]

    private fun appendToLiveUrl(liveUrl: String, suffix: String): String? {
        if (isAbsoluteHttpUrl(suffix)) return suffix
        if (suffix.startsWith("?") || suffix.startsWith("&")) {
            return appendQuery(liveUrl, suffix.trimStart('?', '&'))
        }
        if (suffix.contains('=') && !suffix.contains('/')) return appendQuery(liveUrl, suffix)
        return resolveAgainstLiveUrl(liveUrl, suffix)
    }

    private fun appendQuery(liveUrl: String, query: String): String {
        val base = liveUrl.substringBefore('#')
        val separator = if (base.contains('?')) "&" else "?"
        return base + separator + query.trimStart('?', '&')
    }

    private fun resolveAgainstLiveUrl(liveUrl: String, candidate: String): String? {
        if (isAbsoluteHttpUrl(candidate)) return candidate
        if (candidate.startsWith("//")) {
            val scheme = runCatching { URI(liveUrl).scheme }.getOrNull() ?: return null
            return "$scheme:$candidate"
        }
        return runCatching { URI(liveUrl).resolve(candidate).toString() }.getOrNull()
    }

    private fun buildFlussonicUrl(
        liveUrl: String,
        start: Long,
        durationSeconds: Long,
        playlistPrefix: String
    ): String? {
        val uri = runCatching { URI(liveUrl) }.getOrNull() ?: return null
        val authority = uri.rawAuthority ?: return null
        val path = uri.rawPath.orEmpty()
        val directory = path.substring(0, path.lastIndexOf('/') + 1)
        // archive-* is a completed DVR interval; video-* is the TS-segment playlist.
        val archiveName = "$playlistPrefix-$start-$durationSeconds.m3u8"
        val query = uri.rawQuery?.let { "?$it" }.orEmpty()
        return "${uri.scheme}://$authority$directory$archiveName$query"
    }

    private fun buildXtreamUrl(liveUrl: String, start: Long, durationSeconds: Long): String? {
        val uri = runCatching { URI(liveUrl) }.getOrNull() ?: return null
        val authority = uri.rawAuthority ?: return null
        val parts = parseXtreamLiveUrl(liveUrl) ?: return null
        val dateTime = xtreamDateFormatter.format(Instant.ofEpochSecond(start).atZone(ZoneId.systemDefault()))
        val durationMinutes = (durationSeconds / 60L).coerceAtLeast(1L)
        val path = parts.prefixSegments + listOf(
            "timeshift", parts.username, parts.password, durationMinutes.toString(), dateTime, parts.streamFile
        ) + parts.suffixSegments
        val query = uri.rawQuery?.let { "?$it" }.orEmpty()
        return "${uri.scheme}://$authority/" + path.joinToString("/") + query
    }

    private fun parseXtreamLiveUrl(url: String): XtreamLiveParts? {
        val uri = runCatching { URI(url) }.getOrNull() ?: return null
        val segments = uri.rawPath.orEmpty().split('/').filter { it.isNotBlank() }
        val liveIndex = segments.indexOfLast { it.equals("live", ignoreCase = true) }
        if (liveIndex < 0 || liveIndex + 3 >= segments.size) return null
        return XtreamLiveParts(
            prefixSegments = segments.take(liveIndex),
            username = segments[liveIndex + 1],
            password = segments[liveIndex + 2],
            streamFile = segments[liveIndex + 3],
            suffixSegments = segments.drop(liveIndex + 4)
        )
    }

    private fun isAbsoluteHttpUrl(value: String): Boolean = runCatching {
        val uri = URI(value)
        uri.isAbsolute && (uri.scheme.equals("http", true) || uri.scheme.equals("https", true))
    }.getOrDefault(false)

    private fun isHttpUrl(value: String): Boolean = isAbsoluteHttpUrl(value)

    private data class XtreamLiveParts(
        val prefixSegments: List<String>,
        val username: String,
        val password: String,
        val streamFile: String,
        val suffixSegments: List<String>
    )
}
 && index + 1 < template.length && template[index + 1] == '{' -> index + 2
                template[index] == '{' -> index + 1
                else -> -1
            }
            if (tokenStart < 0) {
                result.append(template[index])
                index++
                continue
            }
            val tokenEnd = template.indexOf('}', tokenStart)
            if (tokenEnd < 0) {
                result.append(template[index])
                index++
                continue
            }
            val name = template.substring(tokenStart, tokenEnd)
            if (!isPlaceholderName(name)) {
                result.append(template[index])
                index++
                continue
            }
            val value = tokenValue(name, values) ?: return null
            result.append(value)
            index = tokenEnd + 1
        }
        return result.toString()
    }

    private fun isPlaceholderName(name: String): Boolean {
        if (name.isEmpty() || !isAsciiLetter(name.first())) return false
        return name.drop(1).all { isAsciiLetter(it) || it in '0'..'9' || it == '_' }
    }

    private fun isAsciiLetter(char: Char): Boolean =
        char in 'A'..'Z' || char in 'a'..'z'

    private fun tokenValue(name: String, values: Map<String, String>): String? =
        values[name] ?: values[name.lowercase(Locale.ROOT)]

    private fun appendToLiveUrl(liveUrl: String, suffix: String): String? {
        if (isAbsoluteHttpUrl(suffix)) return suffix
        if (suffix.startsWith("?") || suffix.startsWith("&")) {
            return appendQuery(liveUrl, suffix.trimStart('?', '&'))
        }
        if (suffix.contains('=') && !suffix.contains('/')) return appendQuery(liveUrl, suffix)
        return resolveAgainstLiveUrl(liveUrl, suffix)
    }

    private fun appendQuery(liveUrl: String, query: String): String {
        val base = liveUrl.substringBefore('#')
        val separator = if (base.contains('?')) "&" else "?"
        return base + separator + query.trimStart('?', '&')
    }

    private fun resolveAgainstLiveUrl(liveUrl: String, candidate: String): String? {
        if (isAbsoluteHttpUrl(candidate)) return candidate
        if (candidate.startsWith("//")) {
            val scheme = runCatching { URI(liveUrl).scheme }.getOrNull() ?: return null
            return "$scheme:$candidate"
        }
        return runCatching { URI(liveUrl).resolve(candidate).toString() }.getOrNull()
    }

    private fun buildFlussonicUrl(
        liveUrl: String,
        start: Long,
        durationSeconds: Long,
        playlistPrefix: String
    ): String? {
        val uri = runCatching { URI(liveUrl) }.getOrNull() ?: return null
        val authority = uri.rawAuthority ?: return null
        val path = uri.rawPath.orEmpty()
        val directory = path.substring(0, path.lastIndexOf('/') + 1)
        // archive-* is a completed DVR interval; video-* is the TS-segment playlist.
        val archiveName = "$playlistPrefix-$start-$durationSeconds.m3u8"
        val query = uri.rawQuery?.let { "?$it" }.orEmpty()
        return "${uri.scheme}://$authority$directory$archiveName$query"
    }

    private fun buildXtreamUrl(liveUrl: String, start: Long, durationSeconds: Long): String? {
        val uri = runCatching { URI(liveUrl) }.getOrNull() ?: return null
        val authority = uri.rawAuthority ?: return null
        val parts = parseXtreamLiveUrl(liveUrl) ?: return null
        val dateTime = xtreamDateFormatter.format(Instant.ofEpochSecond(start).atZone(ZoneId.systemDefault()))
        val durationMinutes = (durationSeconds / 60L).coerceAtLeast(1L)
        val path = parts.prefixSegments + listOf(
            "timeshift", parts.username, parts.password, durationMinutes.toString(), dateTime, parts.streamFile
        ) + parts.suffixSegments
        val query = uri.rawQuery?.let { "?$it" }.orEmpty()
        return "${uri.scheme}://$authority/" + path.joinToString("/") + query
    }

    private fun parseXtreamLiveUrl(url: String): XtreamLiveParts? {
        val uri = runCatching { URI(url) }.getOrNull() ?: return null
        val segments = uri.rawPath.orEmpty().split('/').filter { it.isNotBlank() }
        val liveIndex = segments.indexOfLast { it.equals("live", ignoreCase = true) }
        if (liveIndex < 0 || liveIndex + 3 >= segments.size) return null
        return XtreamLiveParts(
            prefixSegments = segments.take(liveIndex),
            username = segments[liveIndex + 1],
            password = segments[liveIndex + 2],
            streamFile = segments[liveIndex + 3],
            suffixSegments = segments.drop(liveIndex + 4)
        )
    }

    private fun isAbsoluteHttpUrl(value: String): Boolean = runCatching {
        val uri = URI(value)
        uri.isAbsolute && (uri.scheme.equals("http", true) || uri.scheme.equals("https", true))
    }.getOrDefault(false)

    private fun isHttpUrl(value: String): Boolean = isAbsoluteHttpUrl(value)

    private data class XtreamLiveParts(
        val prefixSegments: List<String>,
        val username: String,
        val password: String,
        val streamFile: String,
        val suffixSegments: List<String>
    )
}
