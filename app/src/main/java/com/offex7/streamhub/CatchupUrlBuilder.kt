package com.offex7.streamhub

import java.net.URI

/**
 * Expands common IPTV catchup parameters.
 * {utc}/{start} are Unix seconds for the beginning; {lutc}/{end} for the end;
 * {duration} is the requested duration in seconds.
 */
internal object CatchupUrlBuilder {
    private const val DEFAULT_WINDOW_SECONDS = 60L * 60L
    private const val MAX_WINDOW_SECONDS = 3L * 60L * 60L

    fun build(channel: StreamItem, nowEpochSeconds: Long = System.currentTimeMillis() / 1000L): String? {
        val source = channel.catchupSource?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val durationSeconds = if (channel.catchupDays > 0) MAX_WINDOW_SECONDS else DEFAULT_WINDOW_SECONDS
        val end = nowEpochSeconds.coerceAtLeast(1L)
        val start = (end - durationSeconds).coerceAtLeast(1L)
        val values = mapOf(
            "utc" to start.toString(),
            "start" to start.toString(),
            "lutc" to end.toString(),
            "end" to end.toString(),
            "duration" to (end - start).toString()
        )
        val tokenPattern = Regex("""\{([A-Za-z][A-Za-z0-9_]*)}""")
        val tokens = tokenPattern.findAll(source).toList()
        if (tokens.isEmpty()) return null
        if (tokens.any { it.groupValues[1].lowercase() !in values }) return null

        val expanded = tokenPattern.replace(source) { match ->
            values[match.groupValues[1].lowercase()].orEmpty()
        }
        val url = when {
            expanded.startsWith("?") || expanded.startsWith("&") -> {
                val base = channel.url.substringBefore('#')
                val separator = if (base.contains('?')) "&" else "?"
                base + separator + expanded.trimStart('?', '&')
            }
            expanded.startsWith("//") -> {
                val scheme = runCatching { URI(channel.url).scheme }.getOrNull() ?: "https"
                "$scheme:$expanded"
            }
            Regex("""^[a-z][a-z0-9+.-]*://""", RegexOption.IGNORE_CASE).containsMatchIn(expanded) ->
                expanded
            else -> runCatching { URI(channel.url).resolve(expanded).toString() }.getOrNull()
                ?: return null
        }
        return runCatching {
            val parsed = URI(url)
            url.takeIf { parsed.scheme.equals("http", true) || parsed.scheme.equals("https", true) }
        }.getOrNull()
    }
}
