package com.mazarati.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mazarati.app.data.model.CityLocation
import com.mazarati.app.prayer.PrayerTimeCalculator
import com.mazarati.app.ui.theme.EmeraldDeep
import com.mazarati.app.ui.theme.EmeraldPrimary
import com.mazarati.app.ui.theme.EmeraldSecondary
import com.mazarati.app.ui.theme.GoldAccent
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun HomeScreen(
    selectedCity: CityLocation,
    todayEvent: String?,
    showPrayerDetailInitially: Boolean = false,
    onCitySelected: (CityLocation) -> Unit,
    onNavigate: (String) -> Unit
) {
    var showPrayerDetail by remember(showPrayerDetailInitially) { mutableStateOf(showPrayerDetailInitially) }
    var dayOffset by remember { mutableStateOf(0) }
    val prayerTimes = remember(selectedCity, dayOffset) {
        PrayerTimeCalculator.calculateForDayOffset(selectedCity, dayOffset)
    }
    val nextPrayer = remember(prayerTimes) { PrayerTimeCalculator.getNextPrayer(prayerTimes) }
    var showCityDialog by remember { mutableStateOf(false) }

    if (showPrayerDetail) {
        BackHandler { showPrayerDetail = false }
        val cal = remember(dayOffset) { Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, dayOffset) } }
        val dateStr = remember(dayOffset) { SimpleDateFormat("EEEE، d MMMM yyyy", Locale("ar")).format(cal.time) }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { showPrayerDetail = false }) {
                        Icon(Icons.Rounded.ArrowForward, contentDescription = "رجوع")
                    }
                    Text("مواقيت الصلاة", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                }
            }

            // City Bar
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showCityDialog = true },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.LocationOn, null, tint = EmeraldPrimary)
                            Spacer(Modifier.width(10.dp))
                            Text(selectedCity.nameAr, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                        Icon(Icons.Rounded.EditLocationAlt, null, tint = EmeraldPrimary)
                    }
                }
            }

            // Day Navigator
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { dayOffset -= 1 }) {
                        Icon(Icons.Rounded.ChevronRight, contentDescription = "السابق")
                    }
                    Text(dateStr, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    IconButton(onClick = { dayOffset += 1 }) {
                        Icon(Icons.Rounded.ChevronLeft, contentDescription = "التالي")
                    }
                }
            }

            // Full Prayer Times Table (matching screenshot 1)
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        PrayerRowItem("صلاة الفجر", prayerTimes.fajr, Icons.Rounded.WbTwilight, true)
                        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                        PrayerRowItem("الشروق", prayerTimes.sunrise, Icons.Rounded.WbSunny, false)
                        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                        PrayerRowItem("صلاة الظهر", prayerTimes.dhuhr, Icons.Rounded.LightMode, true)
                        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                        PrayerRowItem("صلاة العصر", prayerTimes.asr, Icons.Rounded.BrightnessHigh, true)
                        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                        PrayerRowItem("الغروب", prayerTimes.sunset, Icons.Rounded.WbTwilight, false)
                        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                        PrayerRowItem("صلاة المغرب", prayerTimes.maghrib, Icons.Rounded.NightsStay, true)
                        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                        PrayerRowItem("صلاة العشاء", prayerTimes.isha, Icons.Rounded.Bedtime, true)
                        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                        PrayerRowItem("منتصف الليل", prayerTimes.midnight, Icons.Rounded.AutoAwesome, false)
                    }
                }
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Card (matching screenshot 2)
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showPrayerDetail = true },
                    shape = RoundedCornerShape(22.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.verticalGradient(listOf(EmeraldDeep, EmeraldSecondary)))
                            .padding(20.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color.White.copy(alpha = 0.14f))
                                        .clickable { showCityDialog = true }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Icon(Icons.Rounded.LocationOn, null, tint = GoldAccent, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(selectedCity.nameAr, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Icon(Icons.Rounded.ArrowDropDown, null, tint = Color.White)
                                }

                                TextButton(onClick = { showPrayerDetail = true }) {
                                    Text("كل المواقيت", color = GoldAccent, fontWeight = FontWeight.Bold)
                                }
                            }

                            Spacer(Modifier.height(14.dp))
                            Text(
                                text = "${nextPrayer.first} في ${selectedCity.nameAr}",
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 15.sp
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = nextPrayer.second,
                                color = Color.White,
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                MiniPrayerChip("الفجر", prayerTimes.fajr)
                                MiniPrayerChip("الظهر", prayerTimes.dhuhr)
                                MiniPrayerChip("العصر", prayerTimes.asr)
                                MiniPrayerChip("المغرب", prayerTimes.maghrib)
                            }
                        }
                    }
                }
            }

            // Quick Strip (matching screenshot 2)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickPill("القرآن الكريم", Icons.Rounded.MenuBook) { onNavigate("quran") }
                    QuickPill("المسبحة", Icons.Rounded.TouchApp) { onNavigate("tasbih") }
                    QuickPill("القبلة", Icons.Rounded.Explore) { onNavigate("qibla") }
                    QuickPill("الأدعية", Icons.Rounded.AutoStories) { onNavigate("duas") }
                    QuickPill("مزاراتنا", Icons.Rounded.Mosque) { onNavigate("shrines") }
                    QuickPill("البث المباشر", Icons.Rounded.LiveTv) { onNavigate("media") }
                }
            }

            // Event of the Day (from database.db calendar_events)
            if (!todayEvent.isNullOrBlank()) {
                item {
                    Text("الأنشطة والأحداث", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Spacer(Modifier.height(8.dp))
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(EmeraldPrimary.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Event, null, tint = EmeraldPrimary)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("حدث في مثل هذا اليوم", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Spacer(Modifier.height(4.dp))
                                Text(todayEvent, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            // Main Cards
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        HomeFeatureCard("مزاراتنا", "العتبات والمراقد", Icons.Rounded.Mosque, Modifier.weight(1f)) { onNavigate("shrines") }
                        HomeFeatureCard("البثوث والميديا", "بث مباشر ويوتيوب", Icons.Rounded.LiveTv, Modifier.weight(1f)) { onNavigate("media") }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        HomeFeatureCard("العبادات والأعمال", "أدعية وزيارات مقسمة", Icons.Rounded.AutoStories, Modifier.weight(1f)) { onNavigate("sections") }
                        HomeFeatureCard("الإعدادات والأذان", "الثيم وصوت المؤذن", Icons.Rounded.Settings, Modifier.weight(1f)) { onNavigate("notifications") }
                    }
                }
            }
        }
    }

    if (showCityDialog) {
        AlertDialog(
            onDismissRequest = { showCityDialog = false },
            title = { Text("اختر المحافظة أو المدينة", fontWeight = FontWeight.Bold) },
            text = {
                LazyColumn(modifier = Modifier.heightIn(max = 400.dp)) {
                    items(PrayerTimeCalculator.defaultCities.size) { index ->
                        val city = PrayerTimeCalculator.defaultCities[index]
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onCitySelected(city)
                                    showCityDialog = false
                                }
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.LocationCity, null, tint = EmeraldPrimary, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = city.nameAr,
                                fontWeight = if (city.nameAr == selectedCity.nameAr) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCityDialog = false }) { Text("إغلاق") }
            }
        )
    }
}

@Composable
private fun PrayerRowItem(name: String, time: String, icon: ImageVector, hasBell: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(12.dp))
            Text(name, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(time, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            if (hasBell) {
                Spacer(Modifier.width(10.dp))
                Icon(Icons.Rounded.NotificationsActive, null, tint = EmeraldPrimary, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun MiniPrayerChip(name: String, time: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White.copy(alpha = 0.1f))
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(name, color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
        Text(time, color = GoldAccent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
    }
}

@Composable
private fun QuickPill(title: String, icon: ImageVector, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        }
    }
}

@Composable
private fun HomeFeatureCard(title: String, sub: String, icon: ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(icon, null, tint = EmeraldPrimary, modifier = Modifier.size(28.dp))
            Spacer(Modifier.height(10.dp))
            Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(sub, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
