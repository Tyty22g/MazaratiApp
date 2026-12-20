package com.mazarati.app.ui.screens

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.mazarati.app.ui.theme.EmeraldPrimary

@Composable
fun NotificationsScreen(selectedCity: CityLocation) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("mazarati_prefs", Context.MODE_PRIVATE) }
    var prayerEnabled by remember { mutableStateOf(prefs.getBoolean("prayer_notifications", true)) }
    var liveEnabled by remember { mutableStateOf(prefs.getBoolean("live_notifications", true)) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "إعدادات الإشعارات والتنبيهات",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = EmeraldPrimary
        )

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
                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = EmeraldPrimary)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("تنبيهات مواقيت الصلاة", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("إشعار عند حلول وقت كل صلاة (${selectedCity.nameAr})", fontSize = 12.sp)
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
                    Icon(Icons.Rounded.LiveTv, contentDescription = null, tint = EmeraldPrimary)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("تنبيهات البث المباشر", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("إشعار عند بدء بث مباشر أو فيديو جديد", fontSize = 12.sp)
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
                NotificationHelper.showNotification(
                    context = context,
                    id = 999,
                    title = "تطبيق مزاراتنا",
                    body = "نظام الإشعارات يعمل بنجاح لمدينة ${selectedCity.nameAr}"
                )
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("تجربة إرسال إشعار الآن")
        }
    }
}
