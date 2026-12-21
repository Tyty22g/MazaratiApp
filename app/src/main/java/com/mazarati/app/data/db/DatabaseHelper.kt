package com.mazarati.app.data.db

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import com.mazarati.app.data.model.Ayah
import com.mazarati.app.data.model.DuaScript
import com.mazarati.app.data.model.Surah
import java.io.File
import java.io.FileOutputStream

class DatabaseHelper(private val context: Context) {

    private fun ensureDatabaseCopied(dbName: String): File {
        val dbFile = context.getDatabasePath(dbName)
        if (!dbFile.exists()) {
            dbFile.parentFile?.mkdirs()
            context.assets.open(dbName).use { input ->
                FileOutputStream(dbFile).use { output ->
                    input.copyTo(output)
                }
            }
        }
        return dbFile
    }

    private fun openReadOnly(dbName: String): SQLiteDatabase {
        val file = ensureDatabaseCopied(dbName)
        return SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READONLY)
    }

    fun getAllSurahs(): List<Surah> {
        val list = mutableListOf<Surah>()
        val db = openReadOnly("quran_db.db")
        db.use {
            val cursor = it.rawQuery(
                "SELECT id, name, name_en, total_ayahs, juz, surah_page_number FROM surah ORDER BY id ASC",
                null
            )
            cursor.use { c ->
                while (c.moveToNext()) {
                    list.add(
                        Surah(
                            id = c.getInt(0),
                            name = c.getString(1) ?: "",
                            nameEn = c.getString(2) ?: "",
                            totalAyahs = c.getInt(3),
                            juz = c.getInt(4),
                            pageNumber = c.getInt(5)
                        )
                    )
                }
            }
        }
        return list
    }

    fun getAyahsForSurah(surahId: Int): List<Ayah> {
        val list = mutableListOf<Ayah>()
        val db = openReadOnly("quran_db.db")
        db.use {
            val cursor = it.rawQuery(
                "SELECT id, sid, anum, ar_text, ayah_page_number, ayah_juz_number FROM ayah WHERE sid = ? ORDER BY anum ASC",
                arrayOf(surahId.toString())
            )
            cursor.use { c ->
                while (c.moveToNext()) {
                    list.add(
                        Ayah(
                            id = c.getInt(0),
                            surahId = c.getInt(1),
                            numberInSurah = c.getInt(2),
                            text = c.getString(3) ?: "",
                            pageNumber = c.getInt(4),
                            juzNumber = c.getInt(5)
                        )
                    )
                }
            }
        }
        return list
    }

    fun getAllScripts(): List<DuaScript> {
        val list = mutableListOf<DuaScript>()
        val db = openReadOnly("database.db")
        db.use {
            val cursor = it.rawQuery(
                "SELECT id, title, content, type, youtube_url FROM scripts ORDER BY sort ASC, id ASC",
                null
            )
            cursor.use { c ->
                while (c.moveToNext()) {
                    val title = c.getString(1) ?: continue
                    val content = c.getString(2) ?: ""
                    val type = c.getString(3) ?: "dua"
                    val yt = c.getString(4)
                    if (title.isNotBlank() && content.isNotBlank()) {
                        list.add(
                            DuaScript(
                                id = c.getInt(0),
                                title = title,
                                content = content,
                                type = type,
                                youtubeUrl = yt
                            )
                        )
                    }
                }
            }

            // Also load Ramadan deeds grouped by day from deeds_content_list
            val deedsCursor = it.rawQuery(
                "SELECT id, title, text, month, day FROM deeds_content_list WHERE text IS NOT NULL AND text != '' ORDER BY month ASC, day ASC, id ASC",
                null
            )
            deedsCursor.use { c ->
                while (c.moveToNext()) {
                    val id = 10000 + c.getInt(0)
                    val title = c.getString(1) ?: ""
                    val text = c.getString(2) ?: ""
                    val day = c.getInt(4)
                    val displayTitle = if (day == 0) {
                        if (title.isNotBlank()) "أعمال عامة: $title" else "من الأعمال العامة لشهر رمضان"
                    } else {
                        if (title.isNotBlank()) "اليوم $day: $title" else "أعمال اليوم $day من شهر رمضان"
                    }
                    list.add(
                        DuaScript(
                            id = id,
                            title = displayTitle,
                            content = text,
                            type = "ramadan_day_$day"
                        )
                    )
                }
            }
        }
        return list
    }

    fun getTodayEvent(): String? {
        val db = openReadOnly("database.db")
        db.use {
            val cursor = it.rawQuery(
                "SELECT event FROM calendar_events WHERE event IS NOT NULL AND event != '' ORDER BY RANDOM() LIMIT 1",
                null
            )
            cursor.use { c ->
                if (c.moveToFirst()) return c.getString(0)
            }
        }
        return null
    }
}
