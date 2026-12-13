package com.offex7.streamhub

import android.content.Context
import android.util.AtomicFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.net.URI
import java.security.MessageDigest
import java.util.Locale
import java.util.concurrent.TimeUnit

class PlaylistRepository(
    private val context: Context,
    private val store: SettingsStore
) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .callTimeout(60, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    private data class ResolvedSource(val key: String, val name: String, val url: String)
    private data class DownloadedPlaylist(val text: String, val finalUrl: String)

    private val fallbackByName = mutableMapOf<String, List<String>>()
    @Volatile private var warming = false

    private suspend fun allSources(): List<ResolvedSource> {
        val builtins = TV_SOURCES.mapIndexed { index, source ->
            ResolvedSource(builtinSourceKey(index), source.name, source.url)
        }
        val users = store.userPlaylists().map { playlist ->
            ResolvedSource(playlist.key, playlist.name, playlist.url)
        }
        return users + builtins
    }

    private fun cacheFile(source: ResolvedSource): File {
        val id = if (source.key.startsWith(BUILTIN_SOURCE_PREFIX)) {
            "tv_playlist_${source.key.removePrefix(BUILTIN_SOURCE_PREFIX)}"
        } else {
            "tv_playlist_user_${sha256(source.url).take(20)}"
        }
        return File(context.filesDir, "$id.m3u")
    }

    private fun stampFile(source: ResolvedSource): File =
        File(context.filesDir, "${cacheFile(source).name}.timestamp")

    suspend fun loadCached(sourceKey: String): List<StreamItem>? = withContext(Dispatchers.IO) {
        val source = allSources().firstOrNull { it.key == sourceKey } ?: return@withContext null
        val playlist = cacheFile(source)
        val stamp = stampFile(source)
        val ts = runCatching { readCacheAtomically(stamp).toLongOrNull() }.getOrNull()
            ?: return@withContext null
        if (System.currentTimeMillis() - ts in 0..86_400_000L) {
            runCatching { parse(readCacheAtomically(playlist), source.url) }.getOrNull()
        } else null
    }

    suspend fun loadSource(sourceKey: String): Result<List<StreamItem>> = withContext(Dispatchers.IO) {
        val source = allSources().firstOrNull { it.key == sourceKey }
            ?: return@withContext Result.failure(IllegalStateException("Источник не найден"))
        val downloaded = withTimeoutOrNull(65_000L) {
            runCatching { download(source.url) }.getOrNull()
        } ?: return@withContext Result.failure(IllegalStateException("Таймаут загрузки источника"))
        runCatching {
            val items = parse(downloaded.text, downloaded.finalUrl)
            if (items.isEmpty()) error("Пустой плейлист")
            writeCache(source, items)
            items
        }
    }

    suspend fun warmFallbacks() {
        if (warming) return
        synchronized(this) {
            if (warming) return
            warming = true
        }
        try {
            coroutineScope {
                allSources().map { source ->
                    async(Dispatchers.IO) {
                        runCatching {
                            val list = loadCached(source.key) ?: run {
                                val downloaded = download(source.url)
                                parse(downloaded.text, downloaded.finalUrl).also { writeCache(source, it) }
                            }
                            list.forEach { item ->
                                val key = normalizeChannelName(item.name)
                                if (key.isNotBlank()) synchronized(fallbackByName) {
                                    val old = fallbackByName[key].orEmpty()
                                    if (item.url !in old) fallbackByName[key] = old + item.url
                                }
                            }
                        }
                    }
                }.awaitAll()
            }
        } finally {
            warming = false
        }
    }

    fun fallbackUrlsFor(name: String): List<String> =
        synchronized(fallbackByName) { fallbackByName[normalizeChannelName(name)].orEmpty() }

    private fun writeCache(source: ResolvedSource, items: List<StreamItem>) {
        runCatching {
            writeCacheAtomically(cacheFile(source), toM3u(items))
            writeCacheAtomically(stampFile(source), System.currentTimeMillis().toString())
        }
    }

    private fun readCacheAtomically(file: File): String =
        AtomicFile(file).openRead().bufferedReader(Charsets.UTF_8).use { it.readText() }

    private fun writeCacheAtomically(file: File, content: String) {
        val atomicFile = AtomicFile(file)
        val output = atomicFile.startWrite()
        try {
            output.write(content.toByteArray(Charsets.UTF_8))
            output.fd.sync()
            atomicFile.finishWrite(output)
        } catch (error: Throwable) {
            atomicFile.failWrite(output)
            throw error
        }
    }

    private fun download(url: String): DownloadedPlaylist {
        val response = client.newCall(
            Request.Builder()
                .url(url)
                .header("User-Agent", "Radio.TV/4.8")
                .build()
        ).execute()
        return response.use { r ->
            if (!r.isSuccessful) error("HTTP ${r.code}")
            val body = r.body?.string().orEmpty().removePrefix("\uFEFF")
            if (body.isBlank()) error("Пустой ответ")
            DownloadedPlaylist(body, r.request.url.toString())
        }
    }

    private fun parse(text: String, baseUrl: String): List<StreamItem> {
        val result = mutableListOf<StreamItem>()
        var name: String? = null
        var logo: String? = null
        var epg: String? = null
        var catchupSource: String? = null
        var catchupDays: Int? = null
        var catchupMode: String? = null

        text.lineSequence().map { it.trim().removePrefix("\uFEFF") }.forEach { line ->
            when {
                line.startsWith("#EXTINF", true) -> {
                    val fallbackName = line.substringAfterLast(",", "Без названия").trim().ifBlank { "Без названия" }
                    name = attrRaw(line, "tvg-name")?.trim()?.takeIf { it.isNotBlank() } ?: fallbackName
                    logo = attr(line, "tvg-logo", baseUrl)
                    epg = attr(line, "epg-logo", baseUrl) ?: attr(line, "logo", baseUrl)
                    catchupMode = runCatching { CatchupUrlBuilder.normalizeMode(attrRaw(line, "catchup")) }.getOrNull()
                    catchupSource = runCatching { attrRaw(line, "catchup-source") }.getOrNull()?.trim()?.takeIf { it.isNotBlank() }
                    catchupDays = runCatching { attrRaw(line, "catchup-days")?.toIntOrNull()?.coerceAtLeast(0) }.getOrNull()
                }
                !line.startsWith("#") && !line.startsWith(";") && name != null && line.isNotBlank() -> {
                    val streamUrl = resolveUrl(baseUrl, line)
                    if (streamUrl.startsWith("http://", true) || streamUrl.startsWith("https://", true)) {
                        result += StreamItem(
                            name = name!!,
                            url = streamUrl,
                            logoUrl = logo,
                            epgLogoUrl = epg,
                            catchupSource = catchupSource,
                            catchupDays = catchupDays,
                            catchupMode = catchupMode
                        )
                        name = null
                        logo = null
                        epg = null
                        catchupSource = null
                        catchupDays = null
                        catchupMode = null
                    }
                }
            }
        }
        return result
    }

    private fun attr(line: String, key: String, baseUrl: String): String? =
        attrRaw(line, key)?.let { resolveUrl(baseUrl, it) }

    private fun attrRaw(line: String, key: String): String? {
        val regex = Regex(
            """(?:^|\s)$key\s*=\s*(?:"([^"]+)"|'([^']+)'|([^\s]+))""",
            RegexOption.IGNORE_CASE
        )
        val match = regex.find(line) ?: return null
        return listOf(
            match.groupValues.getOrNull(1),
            match.groupValues.getOrNull(2),
            match.groupValues.getOrNull(3)
        ).firstOrNull { !it.isNullOrBlank() }
    }

    private fun resolveUrl(baseUrl: String, candidate: String): String =
        runCatching { URI(baseUrl).resolve(candidate).toString() }.getOrElse { candidate }

    private fun sha256(value: String): String =
        MessageDigest.getInstance("SHA-256").digest(value.toByteArray()).joinToString("") { "%02x".format(it) }

    private fun toM3u(items: List<StreamItem>): String = buildString {
        appendLine("#EXTM3U")
        items.forEach {
            val logo = it.logoUrl?.let { value -> " tvg-logo=\"$value\"" }.orEmpty()
            val catchup = buildString {
                it.catchupMode?.takeIf { value -> value.isNotBlank() }
                    ?.let { value -> append(" catchup=\"$value\"") }
                it.catchupSource?.takeIf { value -> value.isNotBlank() }
                    ?.let { value -> append(" catchup-source=\"$value\"") }
                it.catchupDays?.takeIf { value -> value > 0 }
                    ?.let { value -> append(" catchup-days=\"$value\"") }
            }
            appendLine("#EXTINF:-1$logo$catchup,${it.name}")
            appendLine(it.url)
        }
    }

    private fun normalizeChannelName(value: String): String =
        value.lowercase(Locale.ROOT)
            .replace(Regex("\\(.*?\\)"), " ")
            .replace(Regex("\\[.*?]"), " ")
            .replace(Regex("\\b(fhd|uhd|hd|sd|4k|1080p|720p|576p|480p|50fps|60fps)\\b"), " ")
            .filter(Char::isLetterOrDigit)
}