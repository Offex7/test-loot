package com.offex7.streamhub

data class StreamItem(
    val name: String,
    val url: String,
    val logoUrl: String? = null,
    val epgLogoUrl: String? = null,
    val groupTitle: String? = null,
    val isOffline: Boolean = false,
    val sourceUrls: List<String> = emptyList(),
    val tvgId: String? = null,
    val catchupSource: String? = null,
    val catchupDays: Int? = null,
    val catchupMode: String? = null
) { val key: String get() = url }

data class PlaylistSource(val name: String, val url: String)

data class UserPlaylist(
    val name: String,
    val url: String
) {
    val key: String get() = userPlaylistKey(url)
}

const val BUILTIN_SOURCE_PREFIX = "builtin:"
const val USER_SOURCE_PREFIX = "user:"
fun builtinSourceKey(index: Int): String = BUILTIN_SOURCE_PREFIX + index.coerceIn(0, TV_SOURCES.lastIndex)
fun userPlaylistKey(url: String): String = USER_SOURCE_PREFIX + url.trim()

enum class Section { TV, RADIO }
enum class AvailabilityStatus { UNKNOWN, ONLINE, OFFLINE }

private const val RELAX_LOGO = "https://avatars.mds.yandex.net/i?id=03476032ca5ccd22a23ac6b876142cd3_l-9291097-images-thumbs&n=13"

val RADIO_STATIONS = listOf(
    StreamItem("RECORD", "https://radiorecord.hostingradio.ru/rr_main96.aacp"),
    StreamItem("CHOCOLATE", "https://choco.hostingradio.ru:10010/fm"),
    StreamItem("ЭНЕРДЖИ", "https://hls-01-gpm.hostingradio.ru/energyfm7/playlist.m3u8"),
    StreamItem("ULTRA", "https://nashe1.hostingradio.ru:80/ultra-192.mp3?wcid=a1c5abce-19a9-4534-a834-0bc4557727e3&stationId=ultra-hd"),
    StreamItem("КАЛЬЯН РЭП", "https://dfm-kalianrap.hostingradio.ru/kalianrap96.aacp"),
    StreamItem("PIRATE STATION", "https://radiorecord.hostingradio.ru/ps96.aacp"),
    StreamItem("VOCAL DRUM", "https://dfm-drum.hostingradio.ru/drum96.aacp"),
    StreamItem("CHILL HOUSE", "https://radiorecord.hostingradio.ru/chil96.aacp"),
    StreamItem("PSY TRANCE", "https://dfm-psytrance.hostingradio.ru/psytrance96.aacp"),
    StreamItem("METALCORE", "https://srv02.gpmradio.ru:8443/stream/personal/aacp/64/860066"),
    StreamItem("RELAX", "https://srv01.gpmradio.ru/stream/trust/mp3/128/267", RELAX_LOGO),
    StreamItem("COMEDY CLUB", "https://hls-01-gpm.hostingradio.ru/comedyradio495/playlist.m3u8"),
    StreamItem("АВТОРАДИО", "https://hls-01-gpm.hostingradio.ru/avtoradio7/playlist.m3u8"),
    StreamItem("ЮГ МОЛОДОЙ", "https://listen7.myradio24.com/18718"),
    StreamItem("ЕВРОПА ПЛЮС", "https://hls-01-regions.emgsound.ru/11_msk/112/playlist.m3u8"),
    StreamItem("РЕТРО FM", "https://hls-01-sanremo.emgsound.ru/5/112/playlist.m3u8"),
    StreamItem("ХИТ FM", "https://hls-01-hitfm.hostingradio.ru/hitfm/playlist.m3u8"),
    StreamItem("НАШЕ РАДИО", "https://nashe1.hostingradio.ru:80/nashe-128.mp3"),
    StreamItem("DATASET [AI]", "https://region-ru4.tunio.ai/datasetradio.aac"),
    StreamItem("ГАМАЮН", "https://gamaun.online:8025/radio"),
    StreamItem("ШАНСОН", "https://chanson.hostingradio.ru:8041/chanson128.mp3"),
    StreamItem("МАЯК", "https://icecast-vgtrk.cdnvideo.ru/mayakfm_mp3_192kbps"),
    StreamItem("LOVE", "https://stream.gakku.kz:8443/love128.mp3"),
    StreamItem("ВЕСТИ FM", "http://icecast.vgtrk.cdnvideo.ru/vestifm_mp3_192kbps"),
    StreamItem("МАРУСЯ FM", "http://89.108.125.51:9000/marusya_eysk_revers"),
    StreamItem("РАДИО ДАЧА", "https://online2.gkvr.ru:8001/dacha_nsb_64.aac"),
    StreamItem("RAP CLASSIC", "https://radiorecord.hostingradio.ru/rapclassics96.aacp"),
    StreamItem("REMIX FM", "https://irp2.volna.top/remixfm.aacp"),
    StreamItem("НОВОЕ РАДИО", "https://hls.newradio.ru/novoeradio/playlist.m3u8"),
    StreamItem("ЮМОР FM", "https://srv01.gpmradio.ru/stream/trust/mp3/128/20"),
    StreamItem("ДЕТСКОЕ РАДИО", "https://hls-01-gpm.hostingradio.ru/detifm7/playlist.m3u8"),
    StreamItem("РАДИУС FM", "https://media2.datacenter.by:8002/radiusfm_main"),
    StreamItem("ЮНИСТАР", "https://mtest.by/hls/unistar_main/index.m3u8"),
    StreamItem("БОРНЕО", "https://live.borneo.ru:8888/128"),
    StreamItem("ГАРАЖ FM", "https://radio.promodj.com:443/garagefm-192"),
    StreamItem("НЕСТАНДАРТ", "https://listen.radionestandart.ru/128.mp3"),
    StreamItem("GASTRO", "http://admin.gastro-radio.ru:1040/stream"))

val RADIO_LOGO_URLS = mapOf(
    "RECORD" to "https://sun9-58.vkuserphoto.ru/s/v1/ig2/IiddqILI9W20xtBjGASd1Wc2qaE8CtlNMcM4HP7_rOxeHWqZHsTZQrxChaHjZF90iod1cWtN-YKmKEhzRcRW4WNu.jpg?quality=96&cs=640x0",
    "CHOCOLATE" to "https://avatars.mds.yandex.net/i?id=1e60272039bd4313b6db31715603bcbd_l-5207916-images-thumbs&n=13",
    "ЭНЕРДЖИ" to "https://www.energyfm.ru/favicon.ico",
    "ULTRA" to "https://is1-ssl.mzstatic.com/image/thumb/Purple221/v4/38/a2/31/38a23119-5f63-f992-f243-410ebdbe2e92/AppIcon-1x_U007epad-0-1-85-220-0.png/1200x630wa.jpg",
    "КАЛЬЯН РЭП" to "https://dfm.ru/b/d/a9C4t_hQkezt5PerPjcva6o4JuuCN9MOEI0j77hVMcD9iKP0DLhWWxZENyFfMZsgTgVNeCjIRm2cyeWlz8QjcNK6FJXYlqOLWg=z2mWS9XkQNQR-Eyvb39g-w.webp",
    "PIRATE STATION" to "https://avatars.mds.yandex.net/i?id=716a7e3af7b104f3440332533174c9675b6caf11-7549373-images-thumbs&n=13",
    "VOCAL DRUM" to "https://avatars.mds.yandex.net/i?id=32e06202154c0631649a6d0b54f5f6d0_l-5287214-images-thumbs&n=13",
    "CHILL HOUSE" to "https://avatars.mds.yandex.net/i?id=cdb7307dc06845c2738e64bc70cb8042385cadb1-3986577-images-thumbs&n=13",
    "PSY TRANCE" to "https://dfm.ru/b/d/a9C4t_hQkezt4_erPjcva6o4JuuCN9MOEI0j77hVMcD9iKP0DLhWWxZENyFfMZsgTgVNeCjIRm2cyeWlz8QjcNK6FJXYlqOLWg=cz1cYtES_SBOB1fZ0h832A.webp",
    "METALCORE" to "https://lh3.ggpht.com/3F-VojAzJppXcdFDGvjZ_55ONQyBo4mlpEqbIS9n5w-kG-W4NxT2MqdQU5qcwsXJ7g=s180",
    "ЮГ МОЛОДОЙ" to "https://yug-radio.ru/writable/uploads/grafskiy-photos/________________________-mobile.jpg"
)
const val RADIO_LOGO_FALLBACK_URL = "https://avatars.mds.yandex.net/i?id=0a9808b1a359810ad95a4407bb71fa8b_l-5146492-images-thumbs&n=13"

val TV_SOURCES = listOf(
    PlaylistSource("Источник 1 — default", "https://m3u.dev/p/58VexAGT.m3u8"),
    PlaylistSource("Источник 2 - rezerv1", "https://m3u.su/tru"),
    PlaylistSource("Источник 3 - rezerv2", "https://raw.githubusercontent.com/CrocoUser/zabava-project/refs/heads/main/zabava-ef.m3u"),
    PlaylistSource("Источник 4 - WORLD", "https://romaxa55.github.io/world_ip_tv/output/index.m3u"),
    PlaylistSource("Источник 5 - MOBILE", "https://m3u.su/dzm2")
)
val TV_PLAYLIST_URLS = TV_SOURCES.map { it.url }