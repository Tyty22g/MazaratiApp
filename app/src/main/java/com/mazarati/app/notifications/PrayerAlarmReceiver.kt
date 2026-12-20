package com.mazarati.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class PrayerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prayerName = intent.getStringExtra("prayer_name") ?: "الصلاة"
        val cityName = intent.getStringExtra("city_name") ?: "النجف الأشرف"
        val notifId = intent.getIntExtra("notif_id", 100)

        NotificationHelper.showNotification(
            context = context,
            id = notifId,
            title = "حان الآن موعد $prayerName",
            body = "حسب التوقيت المحلي لمدينة $cityName",
            channelId = NotificationHelper.CHANNEL_PRAYER
        )
    }
}
