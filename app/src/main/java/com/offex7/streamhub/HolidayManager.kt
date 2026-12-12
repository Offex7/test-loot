package com.offex7.streamhub

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import org.json.JSONObject
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

data class Holiday(val date: LocalDate, val name: String, val description: String, val isFloating: Boolean, val durationDays: Int = 1)
data class HolidayOccurrence(val holiday: Holiday, val occurrenceDate: LocalDate)

object HolidayManager {
    const val EXTRA_HOLIDAY_DATE = "com.offex7.streamhub.extra.HOLIDAY_DATE"
    const val EXTRA_HOLIDAY_NAME = "com.offex7.streamhub.extra.HOLIDAY_NAME"
    const val ACTION_HOLIDAY_ALARM = "com.offex7.streamhub.action.HOLIDAY_ALARM"
    private const val PREFS = "holiday_schedule_v1"
    private const val ALARM_REQUEST_CODE = 5202
    private const val MAX_FLOATING_YEAR = 2040
    private val fullDate = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale("ru"))
    private data class Fixed(val month: Int, val day: Int, val name: String, val description: String, val duration: Int)
    private data class Floating(val name: String, val description: String, val dates: Map<Int, List<LocalDate>>, val duration: Int)
    private data class Catalog(val fixed: List<Fixed>, val floating: List<Floating>)
    @Volatile private var cached: Catalog? = null

    private fun catalog(context: Context): Catalog {
        cached?.let { return it }
        return synchronized(this) {
            cached?.let { return@synchronized it }
            val root = context.applicationContext.assets.open("holidays.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
            val json = JSONObject(root)
            val fixed = buildList {
                val array = json.optJSONArray("fixed") ?: org.json.JSONArray()
                for (i in 0 until array.length()) {
                    val item = array.optJSONObject(i) ?: continue
                    val month = item.optInt("month", 0); val day = item.optInt("day", 0)
                    val name = item.optString("name").trim()
                    if (month !in 1..12 || day !in 1..31 || name.isBlank()) continue
                    add(Fixed(month, day, name, item.optString("description"), item.optInt("durationDays", 1).coerceIn(1, 31)))
                }
            }.distinctBy { "${it.month}-${it.day}-${it.name}" }
            val floating = buildList {
                val array = json.optJSONArray("floating") ?: org.json.JSONArray()
                for (i in 0 until array.length()) {
                    val item = array.optJSONObject(i) ?: continue
                    val name = item.optString("name").trim()
                    if (name.isBlank()) continue
                    val objectDates = item.optJSONObject("dates") ?: JSONObject()
                    val dates = buildMap {
                        val keys = objectDates.keys()
                        while (keys.hasNext()) {
                            val y = keys.next(); val year = y.toIntOrNull() ?: continue
                            val raw = objectDates.optJSONArray(y) ?: continue
                            val parsed = buildList {
                                for (j in 0 until raw.length()) runCatching { LocalDate.parse(raw.optString(j)) }.getOrNull()?.let(::add)
                            }.distinct().sorted()
                            if (parsed.isNotEmpty()) put(year, parsed)
                        }
                    }
                    add(Floating(name, item.optString("description"), dates, item.optInt("durationDays", 1).coerceIn(1, 31)))
                }
            }.distinctBy { it.name }
            Catalog(fixed, floating).also { cached = it }
        }
    }

    private fun startsIn(context: Context, year: Int): List<Holiday> {
        val data = catalog(context)
        val fixed = data.fixed.mapNotNull { item ->
            runCatching { Holiday(LocalDate.of(year, item.month, item.day), item.name, item.description, false, item.duration) }.getOrNull()
        }
        val floating = data.floating.flatMap { item ->
            item.dates[year].orEmpty().map { Holiday(it, item.name, item.description, true, item.duration) }
        }
        return (fixed + floating).distinctBy { "${it.date}|${it.name}" }.sortedWith(compareBy<Holiday> { it.date }.thenBy { it.name })
    }

    fun holidaysOn(context: Context, day: LocalDate): List<HolidayOccurrence> =
        startsIn(context, day.year).filter {
            day == it.date || (it.durationDays > 1 && day == it.date.plusDays((it.durationDays - 1).toLong()))
        }.map { HolidayOccurrence(it, day) }

    suspend fun pendingToday(context: Context, day: LocalDate = LocalDate.now()): List<HolidayOccurrence> =
        holidaysOn(context, day).filterNot { wasDialogShown(context, it) }

    suspend fun markDialogShown(context: Context, occurrence: HolidayOccurrence) {
        SettingsStore(context.applicationContext)
            .markHolidayDialogShown(occurrence.occurrenceDate, occurrence.holiday.name)
    }

    suspend fun wasDialogShown(context: Context, occurrence: HolidayOccurrence): Boolean {
        val store = SettingsStore(context.applicationContext)
        if (store.hasHolidayDialogBeenShown(occurrence.occurrenceDate, occurrence.holiday.name)) return true
        // Migrate a viewed flag saved by v5.2 from SharedPreferences to DataStore.
        val legacyKey = "dialog:${occurrence.occurrenceDate}:${occurrence.holiday.name}"
        val legacyShown = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(legacyKey, false)
        if (legacyShown) store.markHolidayDialogShown(occurrence.occurrenceDate, occurrence.holiday.name)
        return legacyShown
    }

    fun wasPushSent(context: Context, occurrence: HolidayOccurrence): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean("push:${occurrence.occurrenceDate}:${occurrence.holiday.name}", false)

    fun markPushSent(context: Context, occurrence: HolidayOccurrence) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean("push:${occurrence.occurrenceDate}:${occurrence.holiday.name}", true).apply()
    }

    fun nextUpcoming(context: Context, from: LocalDate = LocalDate.now()): Holiday? =
        (from.year..maxOf(from.year + 1, MAX_FLOATING_YEAR)).flatMap { startsIn(context, it) }
            .filter { !it.date.isBefore(from) }.minByOrNull { it.date }

    fun formatDate(date: LocalDate): String = date.format(fullDate)
    fun formatDateShort(date: LocalDate): String = date.format(DateTimeFormatter.ofPattern("d MMMM", Locale("ru")))

    fun formatDateLabel(occurrence: HolidayOccurrence): String {
        val h = occurrence.holiday
        return if (h.durationDays > 1) "${formatDate(h.date)} — ${formatDate(h.date.plusDays((h.durationDays - 1).toLong()))}"
        else formatDate(occurrence.occurrenceDate)
    }

    fun cancelAlarm(context: Context) {
        context.getSystemService(AlarmManager::class.java)?.cancel(alarmPendingIntent(context))
    }

    suspend fun scheduleNextAlarm(context: Context) {
        if (!SettingsStore(context.applicationContext).holidayNotificationsEnabled()) {
            cancelAlarm(context); return
        }
        val now = LocalDateTime.now()
        val day = now.toLocalDate()
        val hasPendingToday = holidaysOn(context, day).any { !wasPushSent(context, it) && !wasDialogShown(context, it) }
        val target = when {
            hasPendingToday && now.hour in 9..17 -> now.plusSeconds(8)
            hasPendingToday && now.hour < 9 -> day.atTime(9, 0)
            else -> day.plusDays(1).atTime(9, 0)
        }
        context.getSystemService(AlarmManager::class.java)?.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            target.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli(),
            alarmPendingIntent(context)
        )
    }

    private fun alarmPendingIntent(context: Context): PendingIntent =
        PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST_CODE,
            Intent(context, HolidayNotificationReceiver::class.java).setAction(ACTION_HOLIDAY_ALARM),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
}
