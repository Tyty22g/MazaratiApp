package com.mazarati.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import com.mazarati.app.R

class PrayerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prayerName = intent.getStringExtra("prayer_name") ?: "الصلاة"
        val cityName = intent.getStringExtra("city_name") ?: "النجف الأشرف"
        val notifId = intent.getIntExtra("notif_id", 100)

        val prefs = context.getSharedPreferences("mazarati_prefs", Context.MODE_PRIVATE)
        val playAdhan = prefs.getBoolean("adhan_sound_enabled", true)
        val adhanVoice = prefs.getInt("adhan_voice_index", 0)

        if (playAdhan) {
            try {
                val resId = if (adhanVoice == 1) R.raw.azan2 else R.raw.azan1
                val mp = MediaPlayer.create(context, resId)
                mp?.apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    setOnCompletionListener { it.release() }
                    start()
                }
            } catch (_: Exception) {
            }
        }

        NotificationHelper.showNotification(
            context = context,
            id = notifId,
            title = "حان الآن موعد $prayerName",
            body = "حسب التوقيت المحلي لمدينة $cityName",
            channelId = NotificationHelper.CHANNEL_PRAYER
        )

        // Reschedule for tomorrow
        val cityIndex = prefs.getInt("selected_city_index", 0)
        val city = com.mazarati.app.prayer.PrayerTimeCalculator.defaultCities.getOrElse(cityIndex) {
            com.mazarati.app.prayer.PrayerTimeCalculator.defaultCities.first()
        }
        NotificationHelper.scheduleDailyPrayerAlarms(context, city)
    }
}
