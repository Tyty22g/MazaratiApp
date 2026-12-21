package com.mazarati.app.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.mazarati.app.prayer.PrayerTimeCalculator
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class NotificationWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val prefs = applicationContext.getSharedPreferences("mazarati_prefs", Context.MODE_PRIVATE)

        // 1. Ensure daily prayer alarms stay scheduled
        if (prefs.getBoolean("prayer_notifications", true)) {
            val cityIndex = prefs.getInt("selected_city_index", 0)
            val city = PrayerTimeCalculator.defaultCities.getOrElse(cityIndex) {
                PrayerTimeCalculator.defaultCities.first()
            }
            NotificationHelper.scheduleDailyPrayerAlarms(applicationContext, city)
        }

        // 2. Check for new Admin notifications from GitHub content.json
        try {
            val url = URL("https://raw.githubusercontent.com/Tyty22g/MazaratiApp/main/content.json?t=${System.currentTimeMillis()}")
            val conn = url.openConnection() as HttpURLConnection
            conn.connectTimeout = 5000
            conn.readTimeout = 5000
            if (conn.responseCode == 200) {
                val json = JSONObject(conn.inputStream.bufferedReader().readText())
                val notifs = json.optJSONArray("notifications")
                if (notifs != null && notifs.length() > 0) {
                    val lastSeenId = prefs.getLong("last_admin_notif_id", 0L)
                    var maxId = lastSeenId
                    for (i in 0 until notifs.length()) {
                        val n = notifs.getJSONObject(i)
                        val id = n.optLong("id", 0L)
                        if (id > lastSeenId) {
                            NotificationHelper.showNotification(
                                context = applicationContext,
                                id = (id % Int.MAX_VALUE).toInt(),
                                title = n.optString("title", "إشعار جديد"),
                                body = n.optString("body", ""),
                                channelId = NotificationHelper.CHANNEL_GENERAL
                            )
                            if (id > maxId) maxId = id
                        }
                    }
                    if (maxId > lastSeenId) {
                        prefs.edit().putLong("last_admin_notif_id", maxId).apply()
                    }
                }
            }
        } catch (_: Exception) {
        }

        return Result.success()
    }
}
