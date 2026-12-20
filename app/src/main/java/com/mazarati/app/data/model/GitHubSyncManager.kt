package com.mazarati.app.data.model

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object GitHubSyncManager {

    private const val REPO_RAW_BASE = "https://raw.githubusercontent.com/Tyty22g/MazaratiApp/main"

    suspend fun fetchRemoteContent(): Triple<List<Shrine>, List<LiveStream>, List<YouTubeVideo>>? =
        withContext(Dispatchers.IO) {
            try {
                val url = URL("$REPO_RAW_BASE/content.json?t=${System.currentTimeMillis()}")
                val conn = url.openConnection() as HttpURLConnection
                conn.connectTimeout = 5000
                conn.readTimeout = 5000
                if (conn.responseCode != 200) return@withContext null

                val text = conn.inputStream.bufferedReader().readText()
                val json = JSONObject(text)

                val shrines = mutableListOf<Shrine>()
                val sArr = json.optJSONArray("shrines") ?: JSONArray()
                for (i in 0 until sArr.length()) {
                    val o = sArr.getJSONObject(i)
                    shrines.add(
                        Shrine(
                            id = o.optInt("id", i + 100),
                            name = o.getString("name"),
                            city = o.optString("city", ""),
                            description = o.optString("description", ""),
                            history = o.optString("history", ""),
                            ziyaratTitle = o.optString("ziyaratTitle", "الزيارة"),
                            liveStreamUrl = o.optString("liveStreamUrl").takeIf { it.isNotBlank() },
                            category = o.optString("category", "مزاراتنا")
                        )
                    )
                }

                val streams = mutableListOf<LiveStream>()
                val lArr = json.optJSONArray("liveStreams") ?: JSONArray()
                for (i in 0 until lArr.length()) {
                    val o = lArr.getJSONObject(i)
                    streams.add(
                        LiveStream(
                            id = o.optInt("id", i + 100),
                            title = o.getString("title"),
                            shrineName = o.optString("shrineName", ""),
                            streamUrl = o.getString("streamUrl"),
                            isLive = o.optBoolean("isLive", true),
                            category = o.optString("category", "بث مباشر")
                        )
                    )
                }

                val videos = mutableListOf<YouTubeVideo>()
                val vArr = json.optJSONArray("youtubeVideos") ?: JSONArray()
                for (i in 0 until vArr.length()) {
                    val o = vArr.getJSONObject(i)
                    videos.add(
                        YouTubeVideo(
                            id = o.optInt("id", i + 100),
                            title = o.getString("title"),
                            channelName = o.optString("channelName", "قناتنا"),
                            videoId = o.getString("videoId"),
                            duration = o.optString("duration", ""),
                            category = o.optString("category", "عام")
                        )
                    )
                }

                Triple(shrines, streams, videos)
            } catch (_: Exception) {
                null
            }
        }

    suspend fun reportFirstLaunchLocation(context: Context) = withContext(Dispatchers.IO) {
        val prefs = context.getSharedPreferences("mazarati_prefs", Context.MODE_PRIVATE)
        if (prefs.getBoolean("location_reported", false)) return@withContext

        try {
            val url = URL("http://ip-api.com/json/?fields=status,country,city,lat,lon")
            val conn = url.openConnection() as HttpURLConnection
            conn.connectTimeout = 5000
            conn.readTimeout = 5000
            if (conn.responseCode == 200) {
                val json = JSONObject(conn.inputStream.bufferedReader().readText())
                if (json.optString("status") == "success") {
                    prefs.edit()
                        .putBoolean("location_reported", true)
                        .putString("user_country", json.optString("country", "Iraq"))
                        .putString("user_city", json.optString("city", "Baghdad"))
                        .putFloat("user_lat", json.optDouble("lat", 33.3152).toFloat())
                        .putFloat("user_lon", json.optDouble("lon", 44.3661).toFloat())
                        .apply()
                }
            }
        } catch (_: Exception) {
        }
    }
}
