package com.mazarati.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.mazarati.app.prayer.PrayerTimeCalculator

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val prefs = context.getSharedPreferences("mazarati_prefs", Context.MODE_PRIVATE)
            val enabled = prefs.getBoolean("prayer_notifications", true)
            if (enabled) {
                val cityIndex = prefs.getInt("selected_city_index", 0)
                val city = PrayerTimeCalculator.defaultCities.getOrElse(cityIndex) {
                    PrayerTimeCalculator.defaultCities.first()
                }
                NotificationHelper.scheduleDailyPrayerAlarms(context, city)
            }
        }
    }
}
