package com.mazarati.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mazarati.app.data.model.CityLocation
import com.mazarati.app.prayer.PrayerTimeCalculator
import com.mazarati.app.ui.theme.EmeraldPrimary
import com.mazarati.app.ui.theme.EmeraldSecondary
import com.mazarati.app.ui.theme.GoldAccent
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun HomeScreen(
    selectedCity: CityLocation,
    onCitySelected: (CityLocation) -> Unit,
    onNavigate: (String) -> Unit
) {
    var selectedDayTab by remember { mutableStateOf(0) } // 0=اليوم, 1=غداً, 2=الأسبوع
    val prayerTimes = remember(selectedCity, selectedDayTab) {
        PrayerTimeCalculator.calculateForDayOffset(selectedCity, if (selectedDayTab == 1) 1 else 0)
    }
    var showCityDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Prayer Times Hero Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(EmeraldPrimary, EmeraldSecondary)
                            )
                        )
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
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = GoldAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = selectedCity.nameAr,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Icon(
                                    imageVector = Icons.Rounded.ArrowDropDown,
                                    contentDescription = null,
                                    tint = Color.White
                                )
                            }

                            IconButton(onClick = { onNavigate("notifications") }) {
                                Icon(
                                    imageVector = Icons.Rounded.Settings,
                                    contentDescription = "الإعدادات",
                                    tint = GoldAccent
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Day selector: اليوم / غداً / الأسبوع
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("اليوم", "غداً", "هذا الأسبوع").forEachIndexed { idx, label ->
                                val active = selectedDayTab == idx
                                Surface(
                                    color = if (active) GoldAccent else Color.White.copy(alpha = 0.12f),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.clickable { selectedDayTab = idx }
                                ) {
                                    Text(
                                        text = label,
                                        color = if (active) EmeraldPrimary else Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        if (selectedDayTab < 2) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    PrayerTimeItem("الفجر", prayerTimes.fajr)
                                    PrayerTimeItem("الشروق", prayerTimes.sunrise)
                                    PrayerTimeItem("الظهر", prayerTimes.dhuhr)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    PrayerTimeItem("العصر", prayerTimes.asr)
                                    PrayerTimeItem("المغرب", prayerTimes.maghrib)
                                    PrayerTimeItem("العشاء", prayerTimes.isha)
                                }
                            }
                        } else {
                            // 7-day weekly schedule
                            val dayFormat = remember { SimpleDateFormat("EEEE dd/MM", Locale("ar")) }
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                for (offset in 0..6) {
                                    val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, offset) }
                                    val res = PrayerTimeCalculator.calculate(selectedCity, cal)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color.White.copy(alpha = 0.08f))
                                            .padding(horizontal = 10.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = dayFormat.format(cal.time),
                                            color = GoldAccent,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "فجر ${res.fajr} | ظهر ${res.dhuhr} | مغرب ${res.maghrib}",
                                            color = Color.White,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Section Title
        item {
            Text(
                text = "الأقسام الرئيسية",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // Quick Access Grid (2 columns x 3 rows)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickActionCard(
                        title = "القرآن الكريم",
                        subtitle = "114 سورة كاملة",
                        icon = Icons.Rounded.MenuBook,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate("quran") }
                    )
                    QuickActionCard(
                        title = "الأدعية والزيارات",
                        subtitle = "مكتبة مقسمة",
                        icon = Icons.Rounded.AutoStories,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate("duas") }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickActionCard(
                        title = "مزاراتنا",
                        subtitle = "العتبات والمراقد",
                        icon = Icons.Rounded.Mosque,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate("shrines") }
                    )
                    QuickActionCard(
                        title = "البث المباشر",
                        subtitle = "بثوث العتبات",
                        icon = Icons.Rounded.LiveTv,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate("media") }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickActionCard(
                        title = "فيديوهات يوتيوب",
                        subtitle = "أحدث الإصدارات",
                        icon = Icons.Rounded.PlayCircle,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate("media") }
                    )
                    QuickActionCard(
                        title = "الإعدادات والأذان",
                        subtitle = "الثيم والصوت",
                        icon = Icons.Rounded.Tune,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate("notifications") }
                    )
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
                            Icon(
                                imageVector = Icons.Rounded.LocationCity,
                                contentDescription = null,
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = city.nameAr,
                                fontWeight = if (city.nameAr == selectedCity.nameAr) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCityDialog = false }) {
                    Text("إغلاق")
                }
            }
        )
    }
}

@Composable
private fun PrayerTimeItem(name: String, time: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(
            text = name,
            color = Color.White.copy(alpha = 0.85f),
            fontSize = 12.sp
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = time,
            color = GoldAccent,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )
    }
}

@Composable
private fun QuickActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(EmeraldPrimary.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = EmeraldPrimary,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}
