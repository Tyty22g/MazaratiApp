package com.mazarati.app.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.mazarati.app.MainActivity
import com.mazarati.app.R
import com.mazarati.app.data.model.CityLocation
import com.mazarati.app.prayer.PrayerTimeCalculator
import java.util.Calendar

object NotificationHelper {
    const val CHANNEL_PRAYER = "prayer_times_channel"
    const val CHANNEL_GENERAL = "general_updates_channel"

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            val prayerChannel = NotificationChannel(
                CHANNEL_PRAYER,
                "مواقيت الصلاة والأذان",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "تنبيهات مواقيت الصلاة اليومية"
                enableVibration(true)
            }

            val generalChannel = NotificationChannel(
                CHANNEL_GENERAL,
                "البثوث والمزارات",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "إشعارات البثوث المباشرة والأدعية اليومية"
            }

            manager.createNotificationChannel(prayerChannel)
            manager.createNotificationChannel(generalChannel)
        }
    }

    fun showNotification(context: Context, id: Int, title: String, body: String, channelId: String = CHANNEL_PRAYER) {
        createChannels(context)
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context, id, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notif_mosque)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(id, notification)
    }

    fun scheduleDailyPrayerAlarms(context: Context, city: CityLocation) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val times = PrayerTimeCalculator.calculate(city)

        val prayers = listOf(
            Triple(101, "صلاة الفجر", times.fajrMinutes),
            Triple(102, "صلاة الظهر", times.dhuhrMinutes),
            Triple(103, "صلاة العصر", times.asrMinutes),
            Triple(104, "صلاة المغرب", times.maghribMinutes),
            Triple(105, "صلاة العشاء", times.ishaMinutes)
        )

        val now = Calendar.getInstance()
        for ((id, name, totalMinutes) in prayers) {
            val cal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, totalMinutes / 60)
                set(Calendar.MINUTE, totalMinutes % 60)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                if (before(now)) {
                    add(Calendar.DAY_OF_YEAR, 1)
                }
            }

            val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                putExtra("prayer_name", name)
                putExtra("city_name", city.nameAr)
                putExtra("notif_id", id)
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context, id, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val showIntent = PendingIntent.getActivity(
                context, 0, Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            try {
                alarmManager.setAlarmClock(
                    AlarmManager.AlarmClockInfo(cal.timeInMillis, showIntent),
                    pendingIntent
                )
            } catch (_: SecurityException) {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pendingIntent)
            }
        }
    }
}
