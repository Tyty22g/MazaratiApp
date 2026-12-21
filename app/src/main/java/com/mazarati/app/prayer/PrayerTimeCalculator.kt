package com.mazarati.app.prayer

import com.mazarati.app.data.model.CityLocation
import java.util.Calendar
import kotlin.math.*

data class PrayerTimesResult(
    val fajr: String,
    val sunrise: String,
    val dhuhr: String,
    val asr: String,
    val sunset: String,
    val maghrib: String,
    val isha: String,
    val midnight: String,
    val fajrMinutes: Int,
    val dhuhrMinutes: Int,
    val asrMinutes: Int,
    val maghribMinutes: Int,
    val ishaMinutes: Int
)

object PrayerTimeCalculator {

    val defaultCities = listOf(
        CityLocation("النجف الأشرف", 31.9960, 44.3148, 3.0),
        CityLocation("كربلاء المقدسة", 32.6160, 44.0249, 3.0),
        CityLocation("بغداد", 33.3152, 44.3661, 3.0),
        CityLocation("بابل (الحلة)", 32.4637, 44.4196, 3.0),
        CityLocation("الهاشمية (بابل)", 32.3690, 44.6660, 3.0),
        CityLocation("البصرة", 30.5085, 47.7804, 3.0),
        CityLocation("نينوى (الموصل)", 36.3489, 43.1577, 3.0),
        CityLocation("أربيل", 36.1911, 44.0092, 3.0),
        CityLocation("السليمانية", 35.5613, 45.4309, 3.0),
        CityLocation("دهوك", 36.8669, 42.9503, 3.0),
        CityLocation("كركوك", 35.4681, 44.3922, 3.0),
        CityLocation("الأنبار (الرمادي)", 33.4258, 43.2992, 3.0),
        CityLocation("ديالى (بعقوبة)", 33.7481, 44.6436, 3.0),
        CityLocation("واسط (الكوت)", 32.5128, 45.8182, 3.0),
        CityLocation("ذي قار (الناصرية)", 31.0439, 46.2573, 3.0),
        CityLocation("ميسان (العمارة)", 31.8356, 47.1448, 3.0),
        CityLocation("المثنى (السماوة)", 31.3320, 45.2944, 3.0),
        CityLocation("القادسية (الديوانية)", 31.9929, 44.9255, 3.0),
        CityLocation("صلاح الدين (تكريت)", 34.6158, 43.6786, 3.0),
        CityLocation("مكة المكرمة", 21.4225, 39.8262, 3.0),
        CityLocation("المدينة المنورة", 24.4672, 39.6112, 3.0),
        CityLocation("قم المقدسة", 34.6416, 50.8746, 3.5),
        CityLocation("مشهد المقدسة", 36.2605, 59.6168, 3.5)
    )

    fun calculateForDayOffset(city: CityLocation, dayOffset: Int): PrayerTimesResult {
        val cal = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, dayOffset)
        }
        return calculate(city, cal)
    }

    fun calculate(city: CityLocation, calendar: Calendar = Calendar.getInstance()): PrayerTimesResult {
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val jd = julianDate(year, month, day) - city.longitude / (15.0 * 24.0)

        // Exact Haqibat Al-Mu'min / Iraqi Jafari angles: Fajr 18.0°, Maghrib 4.0°, Isha 14.0°
        val fajrAngle = 18.0
        val maghribAngle = 4.0
        val ishaAngle = 14.0

        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sin(deg2rad(g)) + 0.020 * sin(deg2rad(2 * g)))
        val e = 23.439 - 0.00000036 * d

        val ra = rad2deg(atan2(cos(deg2rad(e)) * sin(deg2rad(l)), cos(deg2rad(l)))) / 15.0
        val eqt = q / 15.0 - fixHour(ra)
        val decl = rad2deg(asin(sin(deg2rad(e)) * sin(deg2rad(l))))

        val dhuhrTime = fixHour(12.0 + city.timeZoneOffset - city.longitude / 15.0 - eqt)
        val sunriseTime = dhuhrTime - sunAngleTime(0.833, city.latitude, decl)
        val sunsetTime = dhuhrTime + sunAngleTime(0.833, city.latitude, decl)

        val fajrTime = dhuhrTime - sunAngleTime(fajrAngle, city.latitude, decl)
        val asrTime = dhuhrTime + asrAngleTime(1.0, city.latitude, decl)
        val maghribTime = dhuhrTime + sunAngleTime(maghribAngle, city.latitude, decl)
        val ishaTime = dhuhrTime + sunAngleTime(ishaAngle, city.latitude, decl)
        val midnightTime = fixHour(sunsetTime + (fixHour(fajrTime - sunsetTime)) / 2.0)

        return PrayerTimesResult(
            fajr = formatTime12h(fajrTime),
            sunrise = formatTime12h(sunriseTime),
            dhuhr = formatTime12h(dhuhrTime),
            asr = formatTime12h(asrTime),
            sunset = formatTime12h(sunsetTime),
            maghrib = formatTime12h(maghribTime),
            isha = formatTime12h(ishaTime),
            midnight = formatTime12h(midnightTime),
            fajrMinutes = toMinutes(fajrTime),
            dhuhrMinutes = toMinutes(dhuhrTime),
            asrMinutes = toMinutes(asrTime),
            maghribMinutes = toMinutes(maghribTime),
            ishaMinutes = toMinutes(ishaTime)
        )
    }

    fun getNextPrayer(times: PrayerTimesResult): Pair<String, String> {
        val now = Calendar.getInstance()
        val nowMinutes = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
        return when {
            nowMinutes < times.fajrMinutes -> "صلاة الفجر" to times.fajr
            nowMinutes < times.dhuhrMinutes -> "صلاة الظهر" to times.dhuhr
            nowMinutes < times.asrMinutes -> "صلاة العصر" to times.asr
            nowMinutes < times.maghribMinutes -> "صلاة المغرب" to times.maghrib
            nowMinutes < times.ishaMinutes -> "صلاة العشاء" to times.isha
            else -> "صلاة الفجر" to times.fajr
        }
    }

    private fun sunAngleTime(angle: Double, lat: Double, decl: Double): Double {
        val term1 = -sin(deg2rad(angle)) - sin(deg2rad(lat)) * sin(deg2rad(decl))
        val term2 = cos(deg2rad(lat)) * cos(deg2rad(decl))
        val cosVal = (term1 / term2).coerceIn(-1.0, 1.0)
        return rad2deg(acos(cosVal)) / 15.0
    }

    private fun asrAngleTime(factor: Double, lat: Double, decl: Double): Double {
        val angle = -rad2deg(atan(1.0 / (factor + tan(deg2rad(abs(lat - decl))))))
        return sunAngleTime(angle, lat, decl)
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun deg2rad(d: Double) = d * PI / 180.0
    private fun rad2deg(r: Double) = r * 180.0 / PI
    private fun fixAngle(a: Double): Double {
        val res = a - 360.0 * floor(a / 360.0)
        return if (res < 0) res + 360.0 else res
    }
    private fun fixHour(h: Double): Double {
        val res = h - 24.0 * floor(h / 24.0)
        return if (res < 0) res + 24.0 else res
    }

    private fun toMinutes(time: Double): Int {
        val fixed = fixHour(time + 0.5 / 60.0)
        val hours = floor(fixed).toInt()
        val mins = floor((fixed - hours) * 60.0).toInt()
        return hours * 60 + mins
    }

    private fun formatTime12h(time: Double): String {
        val fixed = fixHour(time + 0.5 / 60.0)
        val hours24 = floor(fixed).toInt()
        val mins = floor((fixed - hours24) * 60.0).toInt()
        val period = if (hours24 < 12) "ص" else "م"
        val hours12 = when {
            hours24 == 0 -> 12
            hours24 > 12 -> hours24 - 12
            else -> hours24
        }
        return String.format("%02d:%02d %s", hours12, mins, period)
    }
}
