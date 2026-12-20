package com.mazarati.app.data.model

data class Surah(
    val id: Int,
    val name: String,
    val nameEn: String,
    val totalAyahs: Int,
    val juz: Int,
    val pageNumber: Int
)

data class Ayah(
    val id: Int,
    val surahId: Int,
    val numberInSurah: Int,
    val text: String,
    val pageNumber: Int,
    val juzNumber: Int
)

data class DuaScript(
    val id: Int,
    val title: String,
    val content: String,
    val type: String,
    val youtubeUrl: String? = null
)

data class Shrine(
    val id: Int,
    val name: String,
    val city: String,
    val description: String,
    val history: String,
    val ziyaratTitle: String,
    val liveStreamUrl: String? = null,
    val category: String
)

data class LiveStream(
    val id: Int,
    val title: String,
    val shrineName: String,
    val streamUrl: String,
    val isLive: Boolean = true,
    val category: String
)

data class YouTubeVideo(
    val id: Int,
    val title: String,
    val channelName: String,
    val videoId: String,
    val duration: String,
    val category: String
)

data class CityLocation(
    val nameAr: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneOffset: Double = 3.0
)
