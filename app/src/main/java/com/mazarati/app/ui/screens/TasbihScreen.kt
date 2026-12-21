package com.mazarati.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mazarati.app.ui.theme.EmeraldDeep
import com.mazarati.app.ui.theme.EmeraldPrimary
import com.mazarati.app.ui.theme.GoldAccent

@Composable
fun TasbihScreen() {
    val haptic = LocalHapticFeedback.current
    val presets = listOf(
        "تسبيحة الزهراء (ع)" to listOf("الله أكبر" to 34, "الحمد لله" to 33, "سبحان الله" to 33),
        "استغفر الله" to listOf("أستغفر الله ربي وأتوب إليه" to 100),
        "الصلوات" to listOf("اللهم صل على محمد وآل محمد" to 100)
    )

    var selectedPreset by remember { mutableStateOf(0) }
    var stageIndex by remember { mutableStateOf(0) }
    var count by remember { mutableStateOf(0) }

    val stages = presets[selectedPreset].second
    val currentStage = stages[stageIndex.coerceIn(0, stages.lastIndex)]
    val target = currentStage.second

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text("المسبحة الإلكترونية", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            presets.forEachIndexed { idx, (name, _) ->
                FilterChip(
                    selected = selectedPreset == idx,
                    onClick = {
                        selectedPreset = idx
                        stageIndex = 0
                        count = 0
                    },
                    label = { Text(name, fontSize = 12.sp) }
                )
            }
        }

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = currentStage.first,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = GoldAccent
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "$count / $target",
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.weight(1f))

        Box(
            modifier = Modifier
                .size(220.dp)
                .clip(CircleShape)
                .background(EmeraldDeep)
                .clickable {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    if (count + 1 >= target) {
                        if (stageIndex + 1 < stages.size) {
                            stageIndex += 1
                            count = 0
                        } else {
                            stageIndex = 0
                            count = 0
                        }
                    } else {
                        count += 1
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$count",
                    fontSize = 54.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "اضغط للتسبيح",
                    fontSize = 14.sp,
                    color = GoldAccent
                )
            }
        }

        Spacer(Modifier.weight(1f))

        OutlinedButton(
            onClick = {
                stageIndex = 0
                count = 0
            },
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(Icons.Rounded.Refresh, null, tint = EmeraldPrimary)
            Spacer(Modifier.width(8.dp))
            Text("تصفير العداد")
        }
    }
}
