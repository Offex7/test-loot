package com.offex7.streamhub

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDateTime

class HolidayNotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != HolidayManager.ACTION_HOLIDAY_ALARM) return
        val appContext = context.applicationContext
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                if (!SettingsStore(appContext).holidayNotificationsEnabled()) return@launch
                val now = LocalDateTime.now()
                if (now.hour !in 9..17) return@launch
                ensureChannel(appContext)
                val occurrences = HolidayManager.holidaysOn(appContext, now.toLocalDate())
                    .filterNot {
                        HolidayManager.wasPushSent(appContext, it) ||
                            HolidayManager.wasDialogShown(appContext, it)
                    }
                val permissionGranted = Build.VERSION.SDK_INT < 33 ||
                    ContextCompat.checkSelfPermission(appContext, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
                occurrences.forEach { occurrence ->
                    if (permissionGranted) {
                        val openIntent = Intent(appContext, MainActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                            putExtra(HolidayManager.EXTRA_HOLIDAY_DATE, occurrence.occurrenceDate.toString())
                            putExtra(HolidayManager.EXTRA_HOLIDAY_NAME, occurrence.holiday.name)
                        }
                        val requestCode = (occurrence.occurrenceDate.toString() + occurrence.holiday.name).hashCode()
                        val contentIntent = PendingIntent.getActivity(
                            appContext, requestCode, openIntent,
                            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                        )
                        val title = "Сегодня важная дата!"
                        val name = occurrence.holiday.name
                        val description = occurrence.holiday.description.replace(Regex("\\s+"), " ").trim()
                        val notificationText = title + "\n\n" + name + "\n" + description
                        val notification = NotificationCompat.Builder(appContext, CHANNEL_ID)
                            .setSmallIcon(R.drawable.ic_holiday_notification)
                            .setContentText(notificationText)
                            .setStyle(NotificationCompat.BigTextStyle().bigText(notificationText))
                            .setContentIntent(contentIntent)
                            .setAutoCancel(true)
                            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                            .build()
                        runCatching { NotificationManagerCompat.from(appContext).notify(requestCode, notification) }
                    }
                    HolidayManager.markPushSent(appContext, occurrence)
                }
            } finally {
                runCatching { HolidayManager.scheduleNextAlarm(appContext) }
                pendingResult.finish()
            }
        }
    }

    private fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.getSystemService(NotificationManager::class.java)?.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "Памятные даты", NotificationManager.IMPORTANCE_DEFAULT)
                    .apply { description = "Напоминания о памятных датах" }
            )
        }
    }

    companion object { private const val CHANNEL_ID = "radio_tv_holidays" }
}
