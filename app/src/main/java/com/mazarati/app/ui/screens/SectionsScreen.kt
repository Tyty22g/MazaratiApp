package com.mazarati.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SectionsScreen(
    onOpenQuran: () -> Unit,
    onOpenDuasCategory: (String) -> Unit,
    onOpenShrines: () -> Unit,
    onOpenMedia: () -> Unit,
    onOpenPrayerTimes: () -> Unit,
    onOpenQibla: () -> Unit,
    onOpenTasbih: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        SectionGroupTitle("العبادات")
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            SectionCircleItem("القرآن الكريم", Icons.Rounded.MenuBook, Color(0xFFD2EBD9), Color(0xFF1F6E43), Modifier.weight(1f), onOpenQuran)
            SectionCircleItem("الأدعية", Icons.Rounded.AutoStories, Color(0xFFEBDCD0), Color(0xFF6B4C35), Modifier.weight(1f)) { onOpenDuasCategory("الأدعية") }
            SectionCircleItem("الزيارات", Icons.Rounded.Mosque, Color(0xFFEAEAD0), Color(0xFF6E6B2F), Modifier.weight(1f)) { onOpenDuasCategory("الزيارات") }
            SectionCircleItem("الأذكار", Icons.Rounded.AutoAwesome, Color(0xFFEED9DF), Color(0xFF7D3B50), Modifier.weight(1f)) { onOpenDuasCategory("المناجاة") }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            SectionCircleItem("أعمال رمضان", Icons.Rounded.NightsStay, Color(0xFFE4D8EC), Color(0xFF5D3A7A), Modifier.weight(1f)) { onOpenDuasCategory("أعمال رمضان") }
            SectionCircleItem("أعمال الأيام", Icons.Rounded.CalendarMonth, Color(0xFFD6E0EC), Color(0xFF2D4C6E), Modifier.weight(1f)) { onOpenDuasCategory("أعمال الأيام") }
            SectionCircleItem("أعمال رجب", Icons.Rounded.DateRange, Color(0xFFD4E5EE), Color(0xFF2C5B73), Modifier.weight(1f)) { onOpenDuasCategory("أعمال رجب") }
            SectionCircleItem("التعقيبات", Icons.Rounded.Favorite, Color(0xFFE2ECD2), Color(0xFF47692D), Modifier.weight(1f)) { onOpenDuasCategory("تعقيبات الصلاة") }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

        SectionGroupTitle("الخدمات والمناسبات")
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            SectionCircleItem("أوقات الصلاة", Icons.Rounded.Schedule, Color(0xFFEAEAD0), Color(0xFF5C5926), Modifier.weight(1f), onOpenPrayerTimes)
            SectionCircleItem("اتجاه القبلة", Icons.Rounded.Explore, Color(0xFFE4D8EC), Color(0xFF5D3A7A), Modifier.weight(1f), onOpenQibla)
            SectionCircleItem("المسبحة", Icons.Rounded.TouchApp, Color(0xFFD2EBD9), Color(0xFF1F6E43), Modifier.weight(1f), onOpenTasbih)
            SectionCircleItem("أعمال شعبان", Icons.Rounded.Star, Color(0xFFEADCD2), Color(0xFF6B4C35), Modifier.weight(1f)) { onOpenDuasCategory("أعمال شعبان") }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            SectionCircleItem("الحجة والقعدة", Icons.Rounded.LocationCity, Color(0xFFD2EBD9), Color(0xFF1F6E43), Modifier.weight(1f)) { onOpenDuasCategory("ذي القعدة والحجة") }
            SectionCircleItem("محرم وصفر", Icons.Rounded.MenuBook, Color(0xFFEED9DF), Color(0xFF7D3B50), Modifier.weight(1f)) { onOpenDuasCategory("محرم وصفر") }
            Spacer(Modifier.weight(2f))
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

        SectionGroupTitle("مزاراتنا والبثوث")
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            SectionCircleItem("مزاراتنا", Icons.Rounded.Mosque, Color(0xFFD2EBD9), Color(0xFF1F6E43), Modifier.weight(1f), onOpenShrines)
            SectionCircleItem("البث المباشر", Icons.Rounded.LiveTv, Color(0xFFF2D7D5), Color(0xFF922B21), Modifier.weight(1f), onOpenMedia)
            SectionCircleItem("يوتيوب", Icons.Rounded.PlayCircle, Color(0xFFEBDCD0), Color(0xFF6B4C35), Modifier.weight(1f), onOpenMedia)
            SectionCircleItem("مواقعنا", Icons.Rounded.Language, Color(0xFFD4E5EE), Color(0xFF2C5B73), Modifier.weight(1f), onOpenMedia)
        }
    }
}

@Composable
private fun SectionGroupTitle(title: String) {
    Text(
        text = title,
        fontWeight = FontWeight.Bold,
        fontSize = 17.sp,
        color = MaterialTheme.colorScheme.onBackground
    )
}

@Composable
private fun SectionCircleItem(
    title: String,
    icon: ImageVector,
    bgColor: Color,
    iconColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(bgColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconColor,
                modifier = Modifier.size(26.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = title,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            maxLines = 2,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}
