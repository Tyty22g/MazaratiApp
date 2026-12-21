package com.mazarati.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mazarati.app.data.db.DatabaseHelper
import com.mazarati.app.data.model.DuaScript
import com.mazarati.app.ui.theme.EmeraldDeep
import com.mazarati.app.ui.theme.EmeraldPrimary
import com.mazarati.app.ui.theme.GoldAccent

@Composable
fun DuasScreen(
    dbHelper: DatabaseHelper,
    initialCategory: String = "الأدعية"
) {
    val scripts = remember { dbHelper.getAllScripts() }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(initialCategory) }
    var selectedScript by remember { mutableStateOf<DuaScript?>(null) }
    var fontSize by remember { mutableStateOf(20f) }

    val categories = listOf(
        "الأدعية",
        "الزيارات",
        "المناجاة",
        "تعقيبات الصلاة",
        "أعمال الأيام",
        "أعمال رمضان",
        "أعمال رجب",
        "أعمال شعبان",
        "ذي القعدة والحجة",
        "محرم وصفر",
        "الصلوات المستحبة"
    )

    if (selectedScript != null) {
        BackHandler { selectedScript = null }
        val script = selectedScript!!
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            Surface(color = EmeraldDeep, shadowElevation = 4.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = { selectedScript = null }) {
                        Icon(
                            imageVector = Icons.Rounded.ArrowForward,
                            contentDescription = "رجوع",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                    Text(
                        text = script.title,
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        maxLines = 1,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center
                    )
                    Row {
                        IconButton(onClick = { if (fontSize > 15f) fontSize -= 2f }) {
                            Icon(Icons.Rounded.TextDecrease, contentDescription = null, tint = GoldAccent)
                        }
                        IconButton(onClick = { if (fontSize < 32f) fontSize += 2f }) {
                            Icon(Icons.Rounded.TextIncrease, contentDescription = null, tint = GoldAccent)
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp)
            ) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Text(
                        text = script.content.replace("\\n", "\n"),
                        fontSize = fontSize.sp,
                        lineHeight = (fontSize * 1.75f).sp,
                        textAlign = TextAlign.Right,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    )
                }
            }
        }
    } else {
        val filtered = remember(searchQuery, selectedCategory, scripts) {
            scripts.filter { item ->
                val matchesCat = when (selectedCategory) {
                    "الأدعية" -> item.type == "dua"
                    "الزيارات" -> item.type == "zyarat"
                    "المناجاة" -> item.type == "monajat"
                    "تعقيبات الصلاة" -> item.type == "taqeebat"
                    "الصلوات المستحبة" -> item.type == "sallats"
                    "أعمال الأيام" -> item.type.startsWith("days") || item.type == "weekly_night_dua"
                    "أعمال رمضان" -> item.type.startsWith("ramadan_day_")
                    "أعمال رجب" -> item.type == "rajab"
                    "أعمال شعبان" -> item.type == "shaban"
                    "ذي القعدة والحجة" -> item.type == "dhulqadah" || item.type == "dhualhijjah"
                    "محرم وصفر" -> item.type == "muharram" || item.type == "safar" || item.type == "rabiulawal" || item.type == "shawwal"
                    else -> true
                }
                val matchesQuery = searchQuery.isBlank() ||
                    item.title.contains(searchQuery, ignoreCase = true) ||
                    item.content.contains(searchQuery, ignoreCase = true)
                matchesCat && matchesQuery
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("ابحث في $selectedCategory...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat, fontSize = 12.sp) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filtered, key = { it.id }) { item ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedScript = item },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoStories,
                                    contentDescription = null,
                                    tint = EmeraldPrimary,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = item.title,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.ChevronLeft,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
