package com.offex7.streamhub

import android.content.Context
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.LocalDate

private val Context.dataStore by preferencesDataStore(
    name = "streamhub_settings",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() }
)

data class UsageSession(
    val channelId: String,
    val startedAtMs: Long,
    val baseTotalSeconds: Long,
    val baseChannelSeconds: Long
)

class SettingsStore(private val context: Context) {
    private val sectionKey = stringPreferencesKey("last_section")
    private val sourceKey = intPreferencesKey("tv_source_index")
    private val tvSourceInitializedKey = booleanPreferencesKey("tv_source_initialized_v1")
    private val activeSourceKeyStorage = stringPreferencesKey("tv_active_source")
    private val userPlaylistsStorage = stringPreferencesKey("tv_user_playlists_v1")
    private val exitKey = longPreferencesKey("last_exit_time")
    private val tvNameKey = stringPreferencesKey("last_tv_name")
    private val tvUrlKey = stringPreferencesKey("last_tv_url")
    private val tvLogoKey = stringPreferencesKey("last_tv_logo")
    private val radioNameKey = stringPreferencesKey("last_radio_name")
    private val radioUrlKey = stringPreferencesKey("last_radio_url")
    private val radioLogoKey = stringPreferencesKey("last_radio_logo")
    private val tvFavoritesKey = stringSetPreferencesKey("favorites_tv")
    private val radioFavoritesKey = stringSetPreferencesKey("favorites_radio")
    private val tvFavoriteTimesKey = stringPreferencesKey("favorites_tv_added_at_v1")
    private val tvFavoritesByPlaylistKey = stringPreferencesKey("favorites_tv_by_playlist_v1")
    private val tvFavoriteTimesByPlaylistKey = stringPreferencesKey("favorites_tv_added_at_by_playlist_v1")
    private val hiddenChannelsByPlaylistKey = stringPreferencesKey("hidden_channels_by_playlist_v1")
    private val hiddenTvGroupsByPlaylistKey = stringPreferencesKey("hidden_tv_groups_by_playlist_v1")
    private val notificationsEnabledKey = booleanPreferencesKey("notifications_enabled_v1")
    private val holidayNotificationsEnabledKey = booleanPreferencesKey("holiday_notifications_enabled_v1")
    private val holidayDialogShownKey = stringSetPreferencesKey("holiday_dialog_shown_v1")
    private val remoteConnectionMethodKey = stringPreferencesKey("remote_connection_method_v1")
    private val radioFavoriteTimesKey = stringPreferencesKey("favorites_radio_added_at_v1")
    private val pipKey = booleanPreferencesKey("pip_on_minimize")
    private val tvUsageKey = longPreferencesKey("usage_tv_seconds")
    private val radioUsageKey = longPreferencesKey("usage_radio_seconds")
    private val tvChannelUsageKey = stringPreferencesKey("usage_tv_channels")
    private val radioStationUsageKey = stringPreferencesKey("usage_radio_stations")
    private val energyWarningLastShownKey = longPreferencesKey("energy_warning_last_shown_at_v1")
    private val tvUsageSessionChannelKey = stringPreferencesKey("usage_session_tv_channel_v1")
    private val tvUsageSessionStartedKey = longPreferencesKey("usage_session_tv_started_at_v1")
    private val tvUsageSessionBaseTotalKey = longPreferencesKey("usage_session_tv_base_total_v1")
    private val tvUsageSessionBaseChannelKey = longPreferencesKey("usage_session_tv_base_channel_v1")
    private val radioUsageSessionChannelKey = stringPreferencesKey("usage_session_radio_channel_v1")
    private val radioUsageSessionStartedKey = longPreferencesKey("usage_session_radio_started_at_v1")
    private val radioUsageSessionBaseTotalKey = longPreferencesKey("usage_session_radio_base_total_v1")
    private val radioUsageSessionBaseChannelKey = longPreferencesKey("usage_session_radio_base_channel_v1")
    private val tvScrollIndexKey = intPreferencesKey("tv_scroll_index")
    private val tvScrollOffsetKey = intPreferencesKey("tv_scroll_offset")
    private val radioScrollIndexKey = intPreferencesKey("radio_scroll_index")
    private val radioScrollOffsetKey = intPreferencesKey("radio_scroll_offset")
    private val channelZoomsStorage = stringPreferencesKey("tv_channel_zooms_v1")
    private val firstLaunchKey = booleanPreferencesKey("first_launch_v2")
    private val hiddenChannelsKey = stringSetPreferencesKey("hiddenChannels")
    private val tvSearchHistoryKey = stringPreferencesKey("search_history_tv_v1")
    private val remoteKeyboardHistoryKey = stringPreferencesKey("remote_keyboard_history_v1")
    private val radioSearchHistoryKey = stringPreferencesKey("search_history_radio_v1")
    private val energySavingModeKey = stringPreferencesKey("energy_saving_mode_v1")
    private val hapticsKey = booleanPreferencesKey("haptics_enabled_v1")
    private val autoStartKey = booleanPreferencesKey("autostart_android_tv_v1")
    private val soundFeedbackKey = booleanPreferencesKey("sound_feedback_enabled_v1")
    private val equalizerBassKey = intPreferencesKey("radio_eq_bass_v1")
    private val equalizerMidKey = intPreferencesKey("radio_eq_mid_v1")
    private val equalizerTrebleKey = intPreferencesKey("radio_eq_treble_v1")
    private val equalizerPresetKey = stringPreferencesKey("radio_eq_preset_v1")
    private val normalizeKey = booleanPreferencesKey("radio_normalize_v1")
    private val updateDismissUntilKey = longPreferencesKey("update_dismiss_until_v1")
    private val updateDismissVersionKey = stringPreferencesKey("update_dismiss_version_v1")
    private val consecutiveCrashesKey = intPreferencesKey("consecutive_crashes")
    private val safeModeActivatedKey = booleanPreferencesKey("safe_mode_activated")
    private val safeModeActivationCountKey = intPreferencesKey("safe_mode_activation_count")

    suspend fun disclaimerShown(): Boolean = context.dataStore.data.first()[firstLaunchKey] ?: false
    suspend fun setDisclaimerShown(shown: Boolean) { context.dataStore.edit { it[firstLaunchKey] = shown } }

    fun notificationsEnabledFlow(): Flow<Boolean> =
        context.dataStore.data.map { it[notificationsEnabledKey] ?: true }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[notificationsEnabledKey] = enabled }
    }

    fun holidayNotificationsEnabledFlow(): Flow<Boolean> =
        context.dataStore.data.map { it[holidayNotificationsEnabledKey] ?: true }

    suspend fun holidayNotificationsEnabled(): Boolean =
        context.dataStore.data.first()[holidayNotificationsEnabledKey] ?: true

    suspend fun setHolidayNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[holidayNotificationsEnabledKey] = enabled }
    }

    suspend fun hasHolidayDialogBeenShown(day: LocalDate, holidayName: String): Boolean {
        val marker = day.toString() + "|" + holidayName.trim()
        return context.dataStore.data.first()[holidayDialogShownKey]?.contains(marker) == true
    }

    suspend fun markHolidayDialogShown(day: LocalDate, holidayName: String) {
        val marker = day.toString() + "|" + holidayName.trim()
        val cutoff = LocalDate.now().minusDays(90)
        context.dataStore.edit { preferences ->
            val recent = preferences[holidayDialogShownKey].orEmpty().filter { saved ->
                runCatching { !LocalDate.parse(saved.substringBefore("|")).isBefore(cutoff) }
                    .getOrDefault(false)
            }
            preferences[holidayDialogShownKey] = (recent + marker).toSet()
        }
    }

    fun remoteConnectionMethodFlow(): Flow<String> =
        context.dataStore.data.map { values ->
            when (values[remoteConnectionMethodKey]) {
                "manual" -> "manual"
                "bluetooth" -> "bluetooth"
                else -> "auto"
            }
        }

    suspend fun setRemoteConnectionMethod(value: String) {
        val method = when (value) {
            "manual" -> "manual"
            "bluetooth" -> "bluetooth"
            else -> "auto"
        }
        context.dataStore.edit { it[remoteConnectionMethodKey] = method }
    }

    private fun decodePlaylistSetMap(raw: String?): MutableMap<String, Set<String>> = runCatching {
        val json = org.json.JSONObject(raw.orEmpty())
        val result = linkedMapOf<String, Set<String>>()
        val keys = json.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            val array = json.optJSONArray(key) ?: continue
            val values = linkedSetOf<String>()
            for (index in 0 until array.length()) array.optString(index).takeIf { it.isNotBlank() }?.let(values::add)
            result[key] = values
        }
        result
    }.getOrDefault(linkedMapOf())

    private fun encodePlaylistSetMap(values: Map<String, Set<String>>): String = org.json.JSONObject().apply {
        values.forEach { (key, ids) -> put(key, org.json.JSONArray().apply { ids.forEach { put(it) } }) }
    }.toString()

    private fun decodePlaylistTimesMap(raw: String?): MutableMap<String, Map<String, Long>> = runCatching {
        val json = org.json.JSONObject(raw.orEmpty())
        val result = linkedMapOf<String, Map<String, Long>>()
        val keys = json.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            val item = json.optJSONObject(key) ?: continue
            val times = linkedMapOf<String, Long>()
            val timeKeys = item.keys()
            while (timeKeys.hasNext()) {
                val id = timeKeys.next()
                val value = item.optLong(id, 0L)
                if (value > 0L) times[id] = value
            }
            result[key] = times
        }
        result
    }.getOrDefault(linkedMapOf())

    private fun encodePlaylistTimesMap(values: Map<String, Map<String, Long>>): String = org.json.JSONObject().apply {
        values.forEach { (key, times) -> put(key, org.json.JSONObject().apply { times.forEach { (id, time) -> put(id, time) } }) }
    }.toString()

    /** Moves v4.4's unscoped TV state into the first source opened after upgrading. */
    private suspend fun migrateLegacyPlaylistState(playlistId: String) {
        if (playlistId.isBlank()) return
        context.dataStore.edit { prefs ->
            val favorites = decodePlaylistSetMap(prefs[tvFavoritesByPlaylistKey])
            if (!favorites.containsKey(playlistId)) {
                favorites[playlistId] = prefs[tvFavoritesKey].orEmpty()
                prefs[tvFavoritesByPlaylistKey] = encodePlaylistSetMap(favorites)
                prefs.remove(tvFavoritesKey)
            }
            val favoriteTimes = decodePlaylistTimesMap(prefs[tvFavoriteTimesByPlaylistKey])
            if (!favoriteTimes.containsKey(playlistId)) {
                favoriteTimes[playlistId] = decodeFavoriteTimes(prefs[tvFavoriteTimesKey])
                prefs[tvFavoriteTimesByPlaylistKey] = encodePlaylistTimesMap(favoriteTimes)
                prefs.remove(tvFavoriteTimesKey)
            }
            val hidden = decodePlaylistSetMap(prefs[hiddenChannelsByPlaylistKey])
            if (!hidden.containsKey(playlistId)) {
                hidden[playlistId] = prefs[hiddenChannelsKey].orEmpty()
                prefs[hiddenChannelsByPlaylistKey] = encodePlaylistSetMap(hidden)
                prefs.remove(hiddenChannelsKey)
            }
        }
    }

    fun hiddenTvGroupsFlow(playlistId: String): Flow<Set<String>> =
        context.dataStore.data.map { decodePlaylistSetMap(it[hiddenTvGroupsByPlaylistKey])[playlistId].orEmpty() }

    suspend fun hiddenTvGroups(playlistId: String): Set<String> =
        decodePlaylistSetMap(context.dataStore.data.first()[hiddenTvGroupsByPlaylistKey])[playlistId].orEmpty()

    suspend fun setTvGroupHidden(groupTitle: String, hidden: Boolean, playlistId: String) {
        val group = groupTitle.trim()
        if (group.isBlank() || playlistId.isBlank()) return
        context.dataStore.edit { prefs ->
            val map = decodePlaylistSetMap(prefs[hiddenTvGroupsByPlaylistKey])
            val values = map[playlistId].orEmpty().toMutableSet()
            if (hidden) values.add(group) else values.remove(group)
            if (values.isEmpty()) map.remove(playlistId) else map[playlistId] = values
            prefs[hiddenTvGroupsByPlaylistKey] = encodePlaylistSetMap(map)
        }
    }

    fun hiddenChannelsFlow(playlistId: String? = null): Flow<Set<String>> =
        if (playlistId.isNullOrBlank()) {
            context.dataStore.data.map { it[hiddenChannelsKey] ?: emptySet() }
        } else {
            context.dataStore.data.map { decodePlaylistSetMap(it[hiddenChannelsByPlaylistKey])[playlistId].orEmpty() }
        }

    suspend fun hiddenChannels(playlistId: String? = null): Set<String> {
        if (playlistId.isNullOrBlank()) return context.dataStore.data.first()[hiddenChannelsKey] ?: emptySet()
        migrateLegacyPlaylistState(playlistId)
        return decodePlaylistSetMap(context.dataStore.data.first()[hiddenChannelsByPlaylistKey])[playlistId].orEmpty()
    }

    suspend fun addHiddenChannel(channelId: String, playlistId: String? = null) {
        val id = channelId.trim()
        if (id.isBlank()) return
        if (!playlistId.isNullOrBlank()) migrateLegacyPlaylistState(playlistId)
        context.dataStore.edit { prefs ->
            if (playlistId.isNullOrBlank()) {
                val set = (prefs[hiddenChannelsKey] ?: emptySet()).toMutableSet()
                set.add(id)
                prefs[hiddenChannelsKey] = set
            } else {
                val map = decodePlaylistSetMap(prefs[hiddenChannelsByPlaylistKey])
                map[playlistId] = (map[playlistId].orEmpty() + id).toSet()
                prefs[hiddenChannelsByPlaylistKey] = encodePlaylistSetMap(map)
            }
        }
    }

    suspend fun removeHiddenChannel(channelId: String, playlistId: String? = null) {
        val id = channelId.trim()
        if (id.isBlank()) return
        if (!playlistId.isNullOrBlank()) migrateLegacyPlaylistState(playlistId)
        context.dataStore.edit { prefs ->
            if (playlistId.isNullOrBlank()) {
                val set = (prefs[hiddenChannelsKey] ?: emptySet()).toMutableSet()
                set.remove(id)
                prefs[hiddenChannelsKey] = set
            } else {
                val map = decodePlaylistSetMap(prefs[hiddenChannelsByPlaylistKey])
                map[playlistId] = map[playlistId].orEmpty() - id
                prefs[hiddenChannelsByPlaylistKey] = encodePlaylistSetMap(map)
            }
        }
    }

    suspend fun clearHiddenChannels(playlistId: String? = null) {
        if (!playlistId.isNullOrBlank()) migrateLegacyPlaylistState(playlistId)
        context.dataStore.edit { prefs ->
            if (playlistId.isNullOrBlank()) prefs[hiddenChannelsKey] = emptySet()
            else {
                val map = decodePlaylistSetMap(prefs[hiddenChannelsByPlaylistKey])
                map[playlistId] = emptySet()
                prefs[hiddenChannelsByPlaylistKey] = encodePlaylistSetMap(map)
            }
        }
    }


    suspend fun lastSection(): Section? = context.dataStore.data.first()[sectionKey]?.let { runCatching { Section.valueOf(it) }.getOrNull() }
    suspend fun setSection(section: Section) { context.dataStore.edit { it[sectionKey] = section.name } }
    suspend fun clearSection() { context.dataStore.edit { it.remove(sectionKey) } }

    suspend fun consecutiveCrashes(): Int =
        context.dataStore.data.first()[consecutiveCrashesKey] ?: 0

    suspend fun safeModeActivated(): Boolean =
        context.dataStore.data.first()[safeModeActivatedKey] ?: false

    suspend fun safeModeActivationCount(): Int =
        context.dataStore.data.first()[safeModeActivationCountKey] ?: 0

    /** Called synchronously by CrashLogger's uncaught-exception handler. */
    suspend fun recordUncaughtCrash(): Int {
        var updatedCount = 0
        context.dataStore.edit { preferences ->
            updatedCount = ((preferences[consecutiveCrashesKey] ?: 0) + 1).coerceAtMost(10_000)
            preferences[consecutiveCrashesKey] = updatedCount
        }
        return updatedCount
    }

    /** Clear the counter only after the first screen and its restoration path complete. */
    suspend fun markStartupSuccessful() {
        context.dataStore.edit { it[consecutiveCrashesKey] = 0 }
    }

    /**
     * Two uncaught failures in a row force a clean launch. Saved UI state is
     * also discarded by MainActivity by passing null to super.onCreate().
     */
    suspend fun activateSafeModeIfNeeded(): Boolean {
        var activated = false
        context.dataStore.edit { preferences ->
            if ((preferences[consecutiveCrashesKey] ?: 0) >= 2) {
                preferences.remove(sectionKey)
                preferences.remove(exitKey)
                preferences.remove(tvNameKey)
                preferences.remove(tvUrlKey)
                preferences.remove(tvLogoKey)
                preferences.remove(hiddenTvGroupsByPlaylistKey)
                preferences.remove(tvScrollIndexKey)
                preferences.remove(tvScrollOffsetKey)
                preferences[safeModeActivatedKey] = true
                preferences[safeModeActivationCountKey] =
                    ((preferences[safeModeActivationCountKey] ?: 0) + 1).coerceAtMost(10_000)
                activated = true
            }
        }
        return activated
    }

    /** Discard only cold-start restoration state; favorites and user settings remain intact. */
    suspend fun clearColdStartRestoreState() {
        context.dataStore.edit { preferences ->
            preferences.remove(sectionKey)
            preferences.remove(exitKey)
            preferences.remove(tvNameKey)
            preferences.remove(tvUrlKey)
            preferences.remove(tvLogoKey)
            preferences.remove(hiddenTvGroupsByPlaylistKey)
            preferences.remove(tvScrollIndexKey)
            preferences.remove(tvScrollOffsetKey)
        }
    }

    suspend fun sourceIndex(): Int = context.dataStore.data.first()[sourceKey] ?: 0
    suspend fun ensureInitialTvSource(): Boolean {
        val prefs = context.dataStore.data.first()
        if (prefs[tvSourceInitializedKey] == true) return false
        context.dataStore.edit {
            it[activeSourceKeyStorage] = builtinSourceKey(0)
            it[sourceKey] = 0
            it[tvSourceInitializedKey] = true
        }
        return true
    }


    suspend fun setSourceIndex(index: Int) {
        setActiveSourceKey(builtinSourceKey(index))
    }

    suspend fun activeSourceKey(): String {
        val prefs = context.dataStore.data.first()
        return prefs[activeSourceKeyStorage] ?: builtinSourceKey(prefs[sourceKey] ?: 0)
    }

    fun activeSourceFlow(): Flow<String> =
        context.dataStore.data.map { prefs ->
            prefs[activeSourceKeyStorage] ?: builtinSourceKey(prefs[sourceKey] ?: 0)
        }

    suspend fun setActiveSourceKey(key: String) {
        val normalized = key.trim()
        if (normalized.isBlank()) return
        context.dataStore.edit {
            it[activeSourceKeyStorage] = normalized
            if (normalized.startsWith(BUILTIN_SOURCE_PREFIX)) {
                normalized.removePrefix(BUILTIN_SOURCE_PREFIX).toIntOrNull()?.let { index ->
                    it[sourceKey] = index.coerceIn(0, TV_SOURCES.lastIndex)
                }
            }
        }
    }

    suspend fun userPlaylists(): List<UserPlaylist> {
        val raw = context.dataStore.data.first()[userPlaylistsStorage].orEmpty()
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val json = org.json.JSONArray(raw)
            buildList {
                for (i in 0 until json.length()) {
                    val item = json.optJSONObject(i) ?: continue
                    val name = item.optString("name").trim()
                    val url = item.optString("url").trim()
                    if (name.isNotBlank() && (url.startsWith("http://", true) || url.startsWith("https://", true))) {
                        add(UserPlaylist(name, url))
                    }
                }
            }
        }.getOrDefault(emptyList())
    }

    suspend fun addUserPlaylist(name: String, url: String): Boolean {
        val cleanName = name.trim()
        val cleanUrl = url.trim()
        if (cleanName.isBlank() || !(cleanUrl.startsWith("http://", true) || cleanUrl.startsWith("https://", true))) return false
        val current = userPlaylists()
        if (current.size >= 5 || current.any { it.url.equals(cleanUrl, ignoreCase = true) }) return false
        context.dataStore.edit { it[userPlaylistsStorage] = encodeUserPlaylists(current + UserPlaylist(cleanName, cleanUrl)) }
        return true
    }

    suspend fun removeUserPlaylist(url: String) {
        val cleanUrl = url.trim()
        val playlistId = userPlaylistKey(cleanUrl)
        val updated = userPlaylists().filterNot { it.url.equals(cleanUrl, ignoreCase = true) }
        context.dataStore.edit { prefs ->
            prefs[userPlaylistsStorage] = encodeUserPlaylists(updated)
            val favorites = decodePlaylistSetMap(prefs[tvFavoritesByPlaylistKey])
            favorites.remove(playlistId)
            prefs[tvFavoritesByPlaylistKey] = encodePlaylistSetMap(favorites)
            val favoriteTimes = decodePlaylistTimesMap(prefs[tvFavoriteTimesByPlaylistKey])
            favoriteTimes.remove(playlistId)
            prefs[tvFavoriteTimesByPlaylistKey] = encodePlaylistTimesMap(favoriteTimes)
            val hidden = decodePlaylistSetMap(prefs[hiddenChannelsByPlaylistKey])
            hidden.remove(playlistId)
            prefs[hiddenChannelsByPlaylistKey] = encodePlaylistSetMap(hidden)
        }
        val digest = java.security.MessageDigest.getInstance("SHA-256")
            .digest(cleanUrl.toByteArray())
            .joinToString("") { "%02x".format(it) }
            .take(20)
        listOf(
            "tv_v8_$digest.m3u",
            "tv_v8_$digest.timestamp",
            "tv_playlist_user_$digest.m3u",
            "tv_playlist_user_$digest.m3u.timestamp"
        ).forEach { name -> runCatching { java.io.File(context.filesDir, name).delete() } }
        if (activeSourceKey() == playlistId) setActiveSourceKey(builtinSourceKey(0))
    }

    private fun encodeUserPlaylists(items: List<UserPlaylist>): String =
        org.json.JSONArray().apply {
            items.forEach { put(org.json.JSONObject().apply { put("name", it.name); put("url", it.url) }) }
        }.toString()

    suspend fun lastExitTime(): Long = context.dataStore.data.first()[exitKey] ?: 0L
    suspend fun setLastExitTime(timestamp: Long) { context.dataStore.edit { it[exitKey] = timestamp } }

    suspend fun saveLastStream(section: Section, item: StreamItem) {
        context.dataStore.edit {
            when (section) {
                Section.TV -> {
                    it[tvNameKey] = item.name; it[tvUrlKey] = item.url
                    item.logoUrl?.let { value -> it[tvLogoKey] = value } ?: it.remove(tvLogoKey)
                }
                Section.RADIO -> {
                    it[radioNameKey] = item.name; it[radioUrlKey] = item.url
                    item.logoUrl?.let { value -> it[radioLogoKey] = value } ?: it.remove(radioLogoKey)
                }
            }
        }
    }

    suspend fun lastStream(section: Section): StreamItem? {
        val prefs = context.dataStore.data.first()
        val nk = if (section == Section.TV) tvNameKey else radioNameKey
        val uk = if (section == Section.TV) tvUrlKey else radioUrlKey
        val lk = if (section == Section.TV) tvLogoKey else radioLogoKey
        val name = prefs[nk] ?: return null
        val url = prefs[uk] ?: return null
        return StreamItem(name, url, prefs[lk])
    }

    suspend fun favorites(section: Section, playlistId: String? = null): Set<String> {
        if (section == Section.TV && !playlistId.isNullOrBlank()) {
            migrateLegacyPlaylistState(playlistId)
            return decodePlaylistSetMap(context.dataStore.data.first()[tvFavoritesByPlaylistKey])[playlistId].orEmpty()
        }
        return context.dataStore.data.first()[if (section == Section.TV) tvFavoritesKey else radioFavoritesKey] ?: emptySet()
    }

    suspend fun favoriteAddedAt(section: Section, playlistId: String? = null): Map<String, Long> {
        if (section == Section.TV && !playlistId.isNullOrBlank()) {
            migrateLegacyPlaylistState(playlistId)
            val prefs = context.dataStore.data.first()
            val favorites = decodePlaylistSetMap(prefs[tvFavoritesByPlaylistKey])[playlistId].orEmpty()
            val timesMap = decodePlaylistTimesMap(prefs[tvFavoriteTimesByPlaylistKey])
            val existing = timesMap[playlistId].orEmpty().toMutableMap()
            val missing = favorites.filterNot { existing.containsKey(it) }.sorted()
            if (missing.isNotEmpty()) {
                var next = maxOf(System.currentTimeMillis(), (existing.values.maxOrNull() ?: 0L) + 1L)
                missing.forEach { id -> existing[id] = next++ }
                timesMap[playlistId] = existing
                context.dataStore.edit { it[tvFavoriteTimesByPlaylistKey] = encodePlaylistTimesMap(timesMap) }
            }
            return existing
        }
        val prefs = context.dataStore.data.first()
        val favoriteKey = if (section == Section.TV) tvFavoritesKey else radioFavoritesKey
        val timeKey = if (section == Section.TV) tvFavoriteTimesKey else radioFavoriteTimesKey
        val favorites = prefs[favoriteKey].orEmpty()
        val existing = decodeFavoriteTimes(prefs[timeKey]).toMutableMap()
        val missing = favorites.filterNot { existing.containsKey(it) }.sorted()
        if (missing.isNotEmpty()) {
            var next = maxOf(System.currentTimeMillis(), (existing.values.maxOrNull() ?: 0L) + 1L)
            missing.forEach { id ->
                existing[id] = next
                next += 1L
            }
            context.dataStore.edit { it[timeKey] = encodeFavoriteTimes(existing) }
        }
        return existing
    }

    suspend fun setFavorite(section: Section, channelId: String, value: Boolean, playlistId: String? = null) {
        if (section == Section.TV && !playlistId.isNullOrBlank()) {
            migrateLegacyPlaylistState(playlistId)
            val id = channelId.trim()
            if (id.isBlank()) return
            context.dataStore.edit { prefs ->
                val favoritesMap = decodePlaylistSetMap(prefs[tvFavoritesByPlaylistKey])
                val set = favoritesMap[playlistId].orEmpty().toMutableSet()
                val timesMap = decodePlaylistTimesMap(prefs[tvFavoriteTimesByPlaylistKey])
                val times = timesMap[playlistId].orEmpty().toMutableMap()
                if (value) {
                    set.add(id)
                    times[id] = System.currentTimeMillis()
                } else {
                    set.remove(id)
                    times.remove(id)
                }
                favoritesMap[playlistId] = set
                timesMap[playlistId] = times
                prefs[tvFavoritesByPlaylistKey] = encodePlaylistSetMap(favoritesMap)
                prefs[tvFavoriteTimesByPlaylistKey] = encodePlaylistTimesMap(timesMap)
            }
            return
        }
        val id = channelId.trim()
        if (id.isBlank()) return
        context.dataStore.edit {
            val favoriteKey = if (section == Section.TV) tvFavoritesKey else radioFavoritesKey
            val timeKey = if (section == Section.TV) tvFavoriteTimesKey else radioFavoriteTimesKey
            val set = (it[favoriteKey] ?: emptySet()).toMutableSet()
            val times = decodeFavoriteTimes(it[timeKey]).toMutableMap()
            if (value) {
                set.add(id)
                val now = System.currentTimeMillis()
                val next = maxOf(now, (times.values.maxOrNull() ?: 0L) + 1L)
                times[id] = next
            } else {
                set.remove(id)
                times.remove(id)
            }
            it[favoriteKey] = set
            it[timeKey] = encodeFavoriteTimes(times)
        }
    }

    fun favoritesFlow(section: Section): Flow<Set<String>> =
        context.dataStore.data.map { it[if (section == Section.TV) tvFavoritesKey else radioFavoritesKey] ?: emptySet() }

    private fun decodeFavoriteTimes(raw: String?): Map<String, Long> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching {
            val json = org.json.JSONObject(raw)
            buildMap {
                json.keys().forEach { key ->
                    val value = json.optLong(key, 0L)
                    if (key.isNotBlank() && value > 0L) put(key, value)
                }
            }
        }.getOrDefault(emptyMap())
    }

    private fun encodeFavoriteTimes(values: Map<String, Long>): String =
        org.json.JSONObject().apply {
            values.filterValues { it > 0L }.forEach { (key, value) -> put(key, value) }
        }.toString()

    suspend fun pipEnabled(): Boolean = context.dataStore.data.first()[pipKey] ?: true
    suspend fun setPipEnabled(enabled: Boolean) { context.dataStore.edit { it[pipKey] = enabled } }

    fun usageFlow(section: Section): Flow<Long> = context.dataStore.data.map { it[if (section == Section.TV) tvUsageKey else radioUsageKey] ?: 0L }
    suspend fun addUsageSeconds(section: Section, seconds: Long) {
        if (seconds <= 0L) return
        context.dataStore.edit {
            val key = if (section == Section.TV) tvUsageKey else radioUsageKey
            it[key] = (it[key] ?: 0L) + seconds
        }
    }

    fun channelUsageFlow(section: Section): Flow<Map<String, Long>> =
        context.dataStore.data.map { prefs ->
            decodeUsageMap(prefs[if (section == Section.TV) tvChannelUsageKey else radioStationUsageKey])
        }

    suspend fun addChannelUsage(section: Section, usage: Map<String, Long>) {
        val cleaned = usage.filterValues { it > 0L }
        if (cleaned.isEmpty()) return
        context.dataStore.edit { prefs ->
            val key = if (section == Section.TV) tvChannelUsageKey else radioStationUsageKey
            val current = decodeUsageMap(prefs[key]).toMutableMap()
            cleaned.forEach { (id, seconds) ->
                if (id.isNotBlank() && seconds > 0L) current[id] = (current[id] ?: 0L) + seconds
            }
            prefs[key] = encodeUsageMap(current)
        }
    }

    suspend fun addPlaybackUsage(section: Section, usage: Map<String, Long>) {
        val total = usage.values.filter { it > 0L }.sum()
        if (total <= 0L) return
        context.dataStore.edit { prefs ->
            val totalKey = if (section == Section.TV) tvUsageKey else radioUsageKey
            val mapKey = if (section == Section.TV) tvChannelUsageKey else radioStationUsageKey
            prefs[totalKey] = (prefs[totalKey] ?: 0L) + total
            val current = decodeUsageMap(prefs[mapKey]).toMutableMap()
            usage.forEach { (id, seconds) ->
                if (id.isNotBlank() && seconds > 0L) current[id] = (current[id] ?: 0L) + seconds
            }
            prefs[mapKey] = encodeUsageMap(current)
        }
    }

    suspend fun resetUsage(section: Section) {
        val now = System.currentTimeMillis()
        val session = usageSession(section)
        context.dataStore.edit { prefs ->
            prefs[if (section == Section.TV) tvUsageKey else radioUsageKey] = 0L
            prefs[if (section == Section.TV) tvChannelUsageKey else radioStationUsageKey] = "{}"
            val channelKey = if (section == Section.TV) tvUsageSessionChannelKey else radioUsageSessionChannelKey
            val startedKey = if (section == Section.TV) tvUsageSessionStartedKey else radioUsageSessionStartedKey
            val baseTotalKey = if (section == Section.TV) tvUsageSessionBaseTotalKey else radioUsageSessionBaseTotalKey
            val baseChannelKey = if (section == Section.TV) tvUsageSessionBaseChannelKey else radioUsageSessionBaseChannelKey
            if (session != null) {
                prefs[channelKey] = session.channelId
                prefs[startedKey] = now
                prefs[baseTotalKey] = 0L
                prefs[baseChannelKey] = 0L
            } else {
                prefs.remove(channelKey)
                prefs.remove(startedKey)
                prefs.remove(baseTotalKey)
                prefs.remove(baseChannelKey)
            }
        }
    }

    suspend fun usageTotalSeconds(section: Section): Long =
        context.dataStore.data.first()[if (section == Section.TV) tvUsageKey else radioUsageKey] ?: 0L

    suspend fun channelUsageSnapshot(section: Section): Map<String, Long> {
        val prefs = context.dataStore.data.first()
        return decodeUsageMap(prefs[if (section == Section.TV) tvChannelUsageKey else radioStationUsageKey])
    }

    suspend fun usageSession(section: Section): UsageSession? {
        val prefs = context.dataStore.data.first()
        val channelKey = if (section == Section.TV) tvUsageSessionChannelKey else radioUsageSessionChannelKey
        val startedKey = if (section == Section.TV) tvUsageSessionStartedKey else radioUsageSessionStartedKey
        val baseTotalKey = if (section == Section.TV) tvUsageSessionBaseTotalKey else radioUsageSessionBaseTotalKey
        val baseChannelKey = if (section == Section.TV) tvUsageSessionBaseChannelKey else radioUsageSessionBaseChannelKey
        val channelId = prefs[channelKey]?.takeIf { it.isNotBlank() } ?: return null
        val startedAt = prefs[startedKey]?.takeIf { it > 0L } ?: return null
        return UsageSession(
            channelId = channelId,
            startedAtMs = startedAt,
            baseTotalSeconds = prefs[baseTotalKey] ?: 0L,
            baseChannelSeconds = prefs[baseChannelKey] ?: 0L
        )
    }

    fun usageSessionFlow(section: Section): Flow<UsageSession?> =
        context.dataStore.data.map { prefs ->
            val channelKey = if (section == Section.TV) tvUsageSessionChannelKey else radioUsageSessionChannelKey
            val startedKey = if (section == Section.TV) tvUsageSessionStartedKey else radioUsageSessionStartedKey
            val baseTotalKey = if (section == Section.TV) tvUsageSessionBaseTotalKey else radioUsageSessionBaseTotalKey
            val baseChannelKey = if (section == Section.TV) tvUsageSessionBaseChannelKey else radioUsageSessionBaseChannelKey
            val channelId = prefs[channelKey]?.takeIf { it.isNotBlank() }
            val startedAt = prefs[startedKey]?.takeIf { it > 0L }
            if (channelId == null || startedAt == null) null
            else UsageSession(
                channelId = channelId,
                startedAtMs = startedAt,
                baseTotalSeconds = prefs[baseTotalKey] ?: 0L,
                baseChannelSeconds = prefs[baseChannelKey] ?: 0L
            )
        }

    suspend fun saveUsageSession(section: Section, session: UsageSession) {
        context.dataStore.edit { prefs ->
            prefs[if (section == Section.TV) tvUsageSessionChannelKey else radioUsageSessionChannelKey] = session.channelId
            prefs[if (section == Section.TV) tvUsageSessionStartedKey else radioUsageSessionStartedKey] = session.startedAtMs
            prefs[if (section == Section.TV) tvUsageSessionBaseTotalKey else radioUsageSessionBaseTotalKey] = session.baseTotalSeconds
            prefs[if (section == Section.TV) tvUsageSessionBaseChannelKey else radioUsageSessionBaseChannelKey] = session.baseChannelSeconds
        }
    }

    suspend fun clearUsageSession(section: Section) {
        context.dataStore.edit { prefs ->
            prefs.remove(if (section == Section.TV) tvUsageSessionChannelKey else radioUsageSessionChannelKey)
            prefs.remove(if (section == Section.TV) tvUsageSessionStartedKey else radioUsageSessionStartedKey)
            prefs.remove(if (section == Section.TV) tvUsageSessionBaseTotalKey else radioUsageSessionBaseTotalKey)
            prefs.remove(if (section == Section.TV) tvUsageSessionBaseChannelKey else radioUsageSessionBaseChannelKey)
        }
    }

    suspend fun canShowEnergyWarning(now: Long = System.currentTimeMillis()): Boolean {
        val last = context.dataStore.data.first()[energyWarningLastShownKey] ?: 0L
        return last <= 0L || (now >= last && now - last >= 92L * 60L * 60L * 1000L)
    }

    suspend fun markEnergyWarningShown(now: Long = System.currentTimeMillis()) {
        context.dataStore.edit { it[energyWarningLastShownKey] = now }
    }

    private fun decodeUsageMap(raw: String?): Map<String, Long> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching {
            val json = org.json.JSONObject(raw)
            json.keys().asSequence().associateWith { key -> json.optLong(key, 0L).coerceAtLeast(0L) }
        }.getOrDefault(emptyMap())
    }

    private fun encodeUsageMap(map: Map<String, Long>): String =
        org.json.JSONObject().apply { map.forEach { (key, value) -> put(key, value.coerceAtLeast(0L)) } }.toString()

    suspend fun scrollPosition(section: Section): Pair<Int, Int> {
        val p = context.dataStore.data.first()
        val i = p[if (section == Section.TV) tvScrollIndexKey else radioScrollIndexKey] ?: 0
        val o = p[if (section == Section.TV) tvScrollOffsetKey else radioScrollOffsetKey] ?: 0
        return i.coerceAtLeast(0) to o.coerceAtLeast(0)
    }

    suspend fun saveScrollPosition(section: Section, index: Int, offset: Int) {
        context.dataStore.edit {
            if (section == Section.TV) { it[tvScrollIndexKey] = index; it[tvScrollOffsetKey] = offset }
            else { it[radioScrollIndexKey] = index; it[radioScrollOffsetKey] = offset }
        }
    }

    suspend fun channelZooms(): Map<String, Float> {
        val raw = context.dataStore.data.first()[channelZoomsStorage].orEmpty()
        return decodeZoomMap(raw)
    }

    suspend fun setChannelZoom(channelId: String, zoom: Float) {
        val id = channelId.trim()
        if (id.isBlank()) return
        val safeZoom = zoom.coerceIn(1f, 3f)
        context.dataStore.edit { prefs ->
            val current = decodeZoomMap(prefs[channelZoomsStorage]).toMutableMap()
            current[id] = safeZoom
            // Keep the store bounded in case the user watches many channels.
            while (current.size > 500) {
                current.remove(current.keys.first())
            }
            prefs[channelZoomsStorage] = encodeZoomMap(current)
        }
    }

    suspend fun removeChannelZoom(channelId: String) {
        val id = channelId.trim()
        if (id.isBlank()) return
        context.dataStore.edit { prefs ->
            val current = decodeZoomMap(prefs[channelZoomsStorage]).toMutableMap()
            current.remove(id)
            prefs[channelZoomsStorage] = encodeZoomMap(current)
        }
    }

    private fun decodeZoomMap(raw: String?): Map<String, Float> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching {
            val json = org.json.JSONObject(raw)
            json.keys().asSequence().associateWith { key ->
                json.optDouble(key, 1.0).toFloat().coerceIn(1f, 3f)
            }
        }.getOrDefault(emptyMap())
    }

    private fun encodeZoomMap(map: Map<String, Float>): String =
        org.json.JSONObject().apply {
            map.forEach { (id, zoom) -> put(id, zoom.toDouble()) }
        }.toString()


    fun remoteTextHistoryFlow(): Flow<List<String>> =
        context.dataStore.data.map { decodeRemoteTextHistory(it[remoteKeyboardHistoryKey]) }

    suspend fun remoteTextHistory(): List<String> =
        decodeRemoteTextHistory(context.dataStore.data.first()[remoteKeyboardHistoryKey])

    suspend fun rememberRemoteText(query: String) {
        val clean = query.trim().replace(Regex("\\s+"), " ").take(80)
        if (clean.isBlank()) return
        context.dataStore.edit { prefs ->
            val updated = (decodeRemoteTextHistory(prefs[remoteKeyboardHistoryKey]).filterNot { it.equals(clean, true) } + clean).takeLast(3)
            prefs[remoteKeyboardHistoryKey] = org.json.JSONArray(updated).toString()
        }
    }

    private fun decodeRemoteTextHistory(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val json = org.json.JSONArray(raw)
            buildList {
                for (index in 0 until json.length()) {
                    val value = json.optString(index).trim()
                    if (value.isNotBlank()) add(value.take(80))
                }
            }.distinctBy { it.lowercase() }.takeLast(3)
        }.getOrDefault(emptyList())
    }

    suspend fun searchHistory(section: Section): List<String> {
        val key = if (section == Section.TV) tvSearchHistoryKey else radioSearchHistoryKey
        return decodeSearchHistory(context.dataStore.data.first()[key])
    }

    suspend fun rememberSearch(section: Section, query: String) {
        val clean = query.trim().replace(Regex("\\s+"), " ").take(80)
        if (clean.isBlank()) return
        val key = if (section == Section.TV) tvSearchHistoryKey else radioSearchHistoryKey
        val current = decodeSearchHistory(context.dataStore.data.first()[key])
        val updated = buildList {
            add(clean)
            current.filterNot { it.equals(clean, ignoreCase = true) }.forEach { add(it) }
        }.take(4)
        context.dataStore.edit { it[key] = org.json.JSONArray(updated).toString() }
    }

    suspend fun clearSearchHistory(section: Section) {
        val key = if (section == Section.TV) tvSearchHistoryKey else radioSearchHistoryKey
        context.dataStore.edit { it.remove(key) }
    }

    private fun decodeSearchHistory(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val json = org.json.JSONArray(raw)
            buildList {
                for (i in 0 until json.length()) {
                    json.optString(i).trim().takeIf { it.isNotBlank() }?.let(::add)
                }
            }.distinctBy { it.lowercase(java.util.Locale.ROOT) }.take(4)
        }.getOrDefault(emptyList())
    }

    suspend fun energySavingMode(): String =
        context.dataStore.data.first()[energySavingModeKey] ?: "OFF"

    fun energySavingModeFlow(): Flow<String> =
        context.dataStore.data.map { it[energySavingModeKey] ?: "OFF" }

    suspend fun setEnergySavingMode(mode: String) {
        val normalized = mode.uppercase(java.util.Locale.ROOT)
        if (normalized !in setOf("AUTO", "ON", "OFF")) return
        context.dataStore.edit {
            it[energySavingModeKey] = normalized
            if (normalized == "ON") it[autoStartKey] = false
        }
    }

    suspend fun hapticsEnabled(): Boolean =
        context.dataStore.data.first()[hapticsKey] ?: true

    fun hapticsFlow(): Flow<Boolean> =
        context.dataStore.data.map { it[hapticsKey] ?: true }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[hapticsKey] = enabled }
    }

    suspend fun autoStartEnabled(): Boolean =
        context.dataStore.data.first()[autoStartKey] ?: true

    fun autoStartFlow(): Flow<Boolean> =
        context.dataStore.data.map { it[autoStartKey] ?: true }

    suspend fun setAutoStartEnabled(enabled: Boolean) {
        context.dataStore.edit {
            val energyMode = it[energySavingModeKey] ?: "OFF"
            it[autoStartKey] = if (energyMode == "ON") false else enabled
        }
    }

    fun soundFeedbackFlow(): Flow<Boolean> =
        context.dataStore.data.map { it[soundFeedbackKey] ?: true }

    suspend fun setSoundFeedbackEnabled(enabled: Boolean) {
        context.dataStore.edit { it[soundFeedbackKey] = enabled }
    }

    data class RadioEqualizerSettings(
        val bass: Int = 0,
        val mid: Int = 0,
        val treble: Int = 0,
        val preset: String = "Flat",
        val normalize: Boolean = false
    )

    suspend fun radioEqualizerSettings(): RadioEqualizerSettings {
        val prefs = context.dataStore.data.first()
        return RadioEqualizerSettings(
            bass = (prefs[equalizerBassKey] ?: 0).coerceIn(-1500, 1500),
            mid = (prefs[equalizerMidKey] ?: 0).coerceIn(-1500, 1500),
            treble = (prefs[equalizerTrebleKey] ?: 0).coerceIn(-1500, 1500),
            preset = prefs[equalizerPresetKey] ?: "Flat",
            normalize = prefs[normalizeKey] ?: false
        )
    }

    fun radioEqualizerFlow(): Flow<RadioEqualizerSettings> =
        context.dataStore.data.map { prefs ->
            RadioEqualizerSettings(
                bass = (prefs[equalizerBassKey] ?: 0).coerceIn(-1500, 1500),
                mid = (prefs[equalizerMidKey] ?: 0).coerceIn(-1500, 1500),
                treble = (prefs[equalizerTrebleKey] ?: 0).coerceIn(-1500, 1500),
                preset = prefs[equalizerPresetKey] ?: "Flat",
                normalize = prefs[normalizeKey] ?: false
            )
        }

    suspend fun setRadioEqualizer(settings: RadioEqualizerSettings) {
        context.dataStore.edit {
            it[equalizerBassKey] = settings.bass.coerceIn(-1500, 1500)
            it[equalizerMidKey] = settings.mid.coerceIn(-1500, 1500)
            it[equalizerTrebleKey] = settings.treble.coerceIn(-1500, 1500)
            it[equalizerPresetKey] = settings.preset.take(32)
            it[normalizeKey] = settings.normalize
        }
    }

    suspend fun isUpdateDismissed(versionName: String, now: Long = System.currentTimeMillis()): Boolean {
        val prefs = context.dataStore.data.first()
        return prefs[updateDismissVersionKey] == versionName &&
            (prefs[updateDismissUntilKey] ?: 0L) > now
    }

    suspend fun dismissUpdate(versionName: String, until: Long) {
        context.dataStore.edit {
            it[updateDismissVersionKey] = versionName
            it[updateDismissUntilKey] = until
        }
    }


    private val backupStringNames = setOf(
        userPlaylistsStorage.name,
        activeSourceKeyStorage.name,
        tvFavoritesByPlaylistKey.name,
        tvFavoriteTimesByPlaylistKey.name,
        hiddenChannelsByPlaylistKey.name,
        hiddenTvGroupsByPlaylistKey.name,
        tvFavoriteTimesKey.name,
        radioFavoriteTimesKey.name,
        equalizerPresetKey.name,
        energySavingModeKey.name,
        remoteConnectionMethodKey.name
    )
    private val backupIntNames = setOf(
        sourceKey.name,
        equalizerBassKey.name,
        equalizerMidKey.name,
        equalizerTrebleKey.name
    )
    private val backupBooleanNames = setOf(
        notificationsEnabledKey.name,
        holidayNotificationsEnabledKey.name,
        pipKey.name,
        hapticsKey.name,
        autoStartKey.name,
        soundFeedbackKey.name,
        normalizeKey.name
    )
    private val backupSetNames = setOf(
        tvFavoritesKey.name,
        radioFavoritesKey.name,
        hiddenChannelsKey.name
    )
    private fun validateBackupPlaylistJson(raw: String) {
        val array = org.json.JSONArray(raw)
        require(array.length() <= 5) { "В резервной копии больше 5 пользовательских плейлистов." }
        for (index in 0 until array.length()) {
            val item = array.optJSONObject(index) ?: error("Некорректная запись плейлиста.")
            val name = item.optString("name").trim()
            val url = item.optString("url").trim()
            require(name.isNotBlank() && name.length <= 120) { "Некорректное название плейлиста." }
            require(url.length <= 2048 && (url.startsWith("http://", true) || url.startsWith("https://", true))) {
                "В резервной копии найден некорректный URL плейлиста."
            }
        }
    }

    private fun validateBackupSetMap(raw: String) {
        val json = org.json.JSONObject(raw)
        require(json.length() <= 32) { "Слишком много плейлистов в резервной копии." }
        val keys = json.keys()
        while (keys.hasNext()) {
            val playlistId = keys.next()
            require(playlistId.isNotBlank() && playlistId.length <= 256) { "Некорректный идентификатор плейлиста." }
            val array = json.optJSONArray(playlistId) ?: error("Некорректный список каналов в резервной копии.")
            require(array.length() <= 10000) { "Слишком много каналов в резервной копии." }
            for (index in 0 until array.length()) {
                val channelId = array.optString(index)
                require(channelId.isNotBlank() && channelId.length <= 512) { "Некорректный идентификатор канала." }
            }
        }
    }

    private fun validateBackupPlaylistTimesMap(raw: String) {
        val json = org.json.JSONObject(raw)
        require(json.length() <= 32) { "Слишком много плейлистов в резервной копии." }
        val playlists = json.keys()
        while (playlists.hasNext()) {
            val playlistId = playlists.next()
            require(playlistId.isNotBlank() && playlistId.length <= 256) { "Некорректный идентификатор плейлиста." }
            val times = json.optJSONObject(playlistId) ?: error("Некорректная карта времени избранного.")
            require(times.length() <= 10000) { "Слишком много записей времени избранного." }
            val channelIds = times.keys()
            while (channelIds.hasNext()) {
                val channelId = channelIds.next()
                val timestamp = times.opt(channelId)
                require(channelId.isNotBlank() && channelId.length <= 512 && timestamp is Number && timestamp.toLong() > 0L) {
                    "Некорректная запись времени избранного."
                }
            }
        }
    }

    private fun validateBackupFavoriteTimes(raw: String) {
        val times = org.json.JSONObject(raw)
        require(times.length() <= 10000) { "Слишком много записей времени избранного." }
        val channelIds = times.keys()
        while (channelIds.hasNext()) {
            val channelId = channelIds.next()
            val timestamp = times.opt(channelId)
            require(channelId.isNotBlank() && channelId.length <= 512 && timestamp is Number && timestamp.toLong() > 0L) {
                "Некорректная запись времени избранного."
            }
        }
    }

    suspend fun exportSettingsBackup(): String {
        val preferences = context.dataStore.data.first()
        val values = org.json.JSONObject()
        preferences.asMap().forEach { (key, value) ->
            val name = key.name
            if (
                name !in backupStringNames &&
                name !in backupIntNames &&
                name !in backupBooleanNames &&
                name !in backupSetNames
            ) return@forEach

            when (value) {
                is String -> values.put(name, value)
                is Int -> values.put(name, value)
                is Boolean -> values.put(name, value)
                is Set<*> -> values.put(
                    name,
                    org.json.JSONArray().apply {
                        value.filterIsInstance<String>().forEach { put(it) }
                    }
                )
            }
        }
        return org.json.JSONObject()
            .put("format", "radiotv-settings")
            .put("schemaVersion", 1)
            .put("values", values)
            .toString(2)
    }

    suspend fun importSettingsBackup(raw: String) {
        require(raw.toByteArray(Charsets.UTF_8).size <= 2_000_000) { "Файл резервной копии слишком большой." }
        val root = org.json.JSONObject(raw)
        require(root.optString("format") == "radiotv-settings") { "Это не файл настроек Radio.TV." }
        require(root.optInt("schemaVersion", -1) == 1) { "Неподдерживаемая версия резервной копии." }
        val values = root.optJSONObject("values") ?: error("В резервной копии отсутствуют настройки.")
        require(values.length() <= 64) { "Слишком много параметров в резервной копии." }

        // Validate the entire payload before touching DataStore, so a broken file cannot partially apply.
        backupStringNames.forEach { name ->
            if (!values.has(name)) return@forEach
            val value = values.opt(name) as? String ?: error("Некорректный параметр $name.")
            require(value.length <= 256_000) { "Слишком большое значение параметра $name." }
            when (name) {
                userPlaylistsStorage.name -> validateBackupPlaylistJson(value)
                tvFavoritesByPlaylistKey.name, hiddenChannelsByPlaylistKey.name, hiddenTvGroupsByPlaylistKey.name -> validateBackupSetMap(value)
                tvFavoriteTimesByPlaylistKey.name -> validateBackupPlaylistTimesMap(value)
                tvFavoriteTimesKey.name, radioFavoriteTimesKey.name -> validateBackupFavoriteTimes(value)
                energySavingModeKey.name -> require(value in setOf("OFF", "ON", "AUTO")) { "Некорректный режим энергосбережения." }
                remoteConnectionMethodKey.name -> require(value in setOf("auto", "manual", "bluetooth")) { "Некорректный способ подключения пульта." }
                equalizerPresetKey.name -> require(value.length <= 32) { "Некорректный пресет эквалайзера." }
                activeSourceKeyStorage.name -> require(value.isNotBlank()) { "Некорректный активный плейлист." }
            }
        }
        backupSetNames.forEach { name ->
            if (!values.has(name)) return@forEach
            val array = values.optJSONArray(name) ?: error("Некорректный список параметра $name.")
            require(array.length() <= 10000) { "Слишком много элементов в параметре $name." }
            for (index in 0 until array.length()) {
                val value = array.optString(index)
                require(value.isNotBlank() && value.length <= 512) { "Некорректный элемент параметра $name." }
            }
        }
        backupIntNames.forEach { name ->
            if (values.has(name)) require(values.opt(name) is Number) { "Некорректный числовой параметр $name." }
        }
        backupBooleanNames.forEach { name ->
            if (values.has(name)) require(values.opt(name) is Boolean) { "Некорректный логический параметр $name." }
        }

        context.dataStore.edit { preferences ->
            backupStringNames.forEach { name ->
                val key = stringPreferencesKey(name)
                if (values.has(name)) preferences[key] = values.getString(name)
                else preferences.remove(key)
            }
            backupIntNames.forEach { name ->
                val key = intPreferencesKey(name)
                if (values.has(name)) {
                    val value = values.getInt(name)
                    val safeValue = when (name) {
                        sourceKey.name -> value.coerceIn(0, 100)
                        else -> value.coerceIn(-1500, 1500)
                    }
                    preferences[key] = safeValue
                } else {
                    preferences.remove(key)
                }
            }
            backupBooleanNames.forEach { name ->
                val key = booleanPreferencesKey(name)
                if (values.has(name)) preferences[key] = values.getBoolean(name)
                else preferences.remove(key)
            }
            backupSetNames.forEach { name ->
                val key = stringSetPreferencesKey(name)
                if (values.has(name)) {
                    val array = values.getJSONArray(name)
                    preferences[key] = buildSet {
                        for (index in 0 until array.length()) add(array.getString(index))
                    }
                } else {
                    preferences.remove(key)
                }
            }
        }
    }

    suspend fun resetAll() { context.dataStore.edit { it.clear() } }
}