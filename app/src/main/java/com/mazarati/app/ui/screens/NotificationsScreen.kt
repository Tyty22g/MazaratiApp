package com.mazarati.app.ui.screens

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mazarati.app.data.model.CityLocation
import com.mazarati.app.notifications.NotificationHelper
import com.mazarati.app.notifications.PrayerAlarmReceiver
import com.mazarati.app.ui.theme.EmeraldPrimary

@Composable
fun NotificationsScreen(
    selectedCity: CityLocation,
    isDarkTheme: Boolean,
    onToggleDarkTheme: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("mazarati_prefs", Context.MODE_PRIVATE) }
    var prayerEnabled by remember { mutableStateOf(prefs.getBoolean("prayer_notifications", true)) }
    var adhanSoundEnabled by remember { mutableStateOf(prefs.getBoolean("adhan_sound_enabled", true)) }
    var adhanVoice by remember { mutableStateOf(prefs.getInt("adhan_voice_index", 0)) }
    var liveEnabled by remember { mutableStateOf(prefs.getBoolean("live_notifications", true)) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "الإعدادات والأذان",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        // Theme Setting
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Rounded.DarkMode, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("الوضع الليلي", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("تغيير مظهر التطبيق", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Switch(
                    checked = isDarkTheme,
                    onCheckedChange = onToggleDarkTheme
                )
            }
        }

        // Prayer Notifications
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("تنبيهات مواقيت الصلاة", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("إشعار عند حلول وقت كل صلاة (${selectedCity.nameAr})", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Switch(
                    checked = prayerEnabled,
                    onCheckedChange = { checked ->
                        prayerEnabled = checked
                        prefs.edit().putBoolean("prayer_notifications", checked).apply()
                        if (checked) {
                            NotificationHelper.scheduleDailyPrayerAlarms(context, selectedCity)
                        }
                    }
                )
            }
        }

        // Adhan Sound Toggle & Voice Selector
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("صوت الأذان", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text("تشغيل الأذان تلقائياً عند دخول الوقت", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Switch(
                        checked = adhanSoundEnabled,
                        onCheckedChange = { checked ->
                            adhanSoundEnabled = checked
                            prefs.edit().putBoolean("adhan_sound_enabled", checked).apply()
                        }
                    )
                }

                if (adhanSoundEnabled) {
                    HorizontalDivider()
                    Text("اختيار صوت المؤذن (من حقيبة المؤمن)", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    PrayerAlarmReceiver.azanNames.forEachIndexed { idx, label ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    adhanVoice = idx
                                    prefs.edit().putInt("adhan_voice_index", idx).apply()
                                }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = adhanVoice == idx,
                                onClick = {
                                    adhanVoice = idx
                                    prefs.edit().putInt("adhan_voice_index", idx).apply()
                                }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(label, fontSize = 14.sp)
                        }
                    }
                }
            }
        }

        // Live Notifications
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Rounded.LiveTv, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("تنبيهات البث المباشر", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("إشعار عند بدء بث مباشر أو فيديو جديد", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Switch(
                    checked = liveEnabled,
                    onCheckedChange = { checked ->
                        liveEnabled = checked
                        prefs.edit().putBoolean("live_notifications", checked).apply()
                    }
                )
            }
        }

        Button(
            onClick = {
                val intent = android.content.Intent(context, PrayerAlarmReceiver::class.java).apply {
                    putExtra("prayer_name", "الأذان التجريبي")
                    putExtra("city_name", selectedCity.nameAr)
                    putExtra("notif_id", 999)
                }
                context.sendBroadcast(intent)
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("تجربة إرسال إشعار وصوت الأذان الآن")
        }
    }
}
