package com.mazarati.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.PowerManager
import com.mazarati.app.R
import com.mazarati.app.prayer.PrayerTimeCalculator

class PrayerAlarmReceiver : BroadcastReceiver() {

    companion object {
        val azanResIds = listOf(
            R.raw.azan1,
            R.raw.azan2,
            R.raw.azan3,
            R.raw.azan4,
            R.raw.azan6,
            R.raw.azan7
        )
        val azanNames = listOf(
            "الأذان الأول (حقيبة المؤمن)",
            "الأذان الثاني (حقيبة المؤمن)",
            "الأذان الثالث (حقيبة المؤمن)",
            "الأذان الرابع (حقيبة المؤمن)",
            "الأذان الخامس (حقيبة المؤمن)",
            "الأذان السادس (حقيبة المؤمن)"
        )
    }

    override fun onReceive(context: Context, intent: Intent) {
        val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        val wl = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "MazaratiApp:AdhanWakeLock")
        wl.acquire(10_000L)

        val prayerName = intent.getStringExtra("prayer_name") ?: "الصلاة"
        val cityName = intent.getStringExtra("city_name") ?: "النجف الأشرف"
        val notifId = intent.getIntExtra("notif_id", 100)

        val prefs = context.getSharedPreferences("mazarati_prefs", Context.MODE_PRIVATE)
        val playAdhan = prefs.getBoolean("adhan_sound_enabled", true)
        val adhanVoice = prefs.getInt("adhan_voice_index", 0)

        if (playAdhan) {
            try {
                val resId = azanResIds.getOrElse(adhanVoice) { R.raw.azan1 }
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

        val cityIndex = prefs.getInt("selected_city_index", 0)
        val city = PrayerTimeCalculator.defaultCities.getOrElse(cityIndex) {
            PrayerTimeCalculator.defaultCities.first()
        }
        NotificationHelper.scheduleDailyPrayerAlarms(context, city)

        if (wl.isHeld) wl.release()
    }
}
