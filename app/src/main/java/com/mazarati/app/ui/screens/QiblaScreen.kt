package com.mazarati.app.ui.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mazarati.app.data.model.CityLocation
import com.mazarati.app.ui.theme.EmeraldPrimary
import com.mazarati.app.ui.theme.GoldAccent
import kotlin.math.*

@Composable
fun QiblaScreen(selectedCity: CityLocation) {
    val context = LocalContext.current
    var azimuth by remember { mutableStateOf(0f) }

    val qiblaBearing = remember(selectedCity) {
        calculateQiblaBearing(selectedCity.latitude, selectedCity.longitude)
    }

    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val rotationSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val listener = object : SensorEventListener {
            private val rotationMatrix = FloatArray(9)
            private val orientation = FloatArray(3)
            override fun onSensorChanged(event: SensorEvent) {
                if (event.sensor.type == Sensor.TYPE_ROTATION_VECTOR) {
                    SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                    SensorManager.getOrientation(rotationMatrix, orientation)
                    val deg = Math.toDegrees(orientation[0].toDouble()).toFloat()
                    azimuth = (deg + 360f) % 360f
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        rotationSensor?.let {
            sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI)
        }
        onDispose { sensorManager.unregisterListener(listener) }
    }

    val dialRotation by animateFloatAsState(targetValue = -azimuth, label = "dial")
    val qiblaRotation by animateFloatAsState(targetValue = qiblaBearing - azimuth, label = "qibla")
    val isAligned = abs(((qiblaBearing - azimuth + 540) % 360) - 180) < 6

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text(
            text = "اتجاه القبلة الشريفة",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.LocationOn, null, tint = EmeraldPrimary)
                Spacer(Modifier.width(8.dp))
                Text("${selectedCity.nameAr} • زاوية القبلة ${qiblaBearing.toInt()}°", fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(Modifier.height(10.dp))

        Box(
            modifier = Modifier.size(270.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .rotate(dialRotation)
            ) {
                val radius = size.minDimension / 2f - 10f
                drawCircle(
                    color = if (isAligned) EmeraldPrimary else GoldAccent.copy(alpha = 0.6f),
                    radius = radius,
                    style = Stroke(width = 6f)
                )
                drawLine(
                    color = Color.Gray.copy(alpha = 0.4f),
                    start = Offset(center.x, center.y - radius),
                    end = Offset(center.x, center.y + radius),
                    strokeWidth = 2f
                )
                drawLine(
                    color = Color.Gray.copy(alpha = 0.4f),
                    start = Offset(center.x - radius, center.y),
                    end = Offset(center.x + radius, center.y),
                    strokeWidth = 2f
                )
            }

            Box(
                modifier = Modifier
                    .size(210.dp)
                    .rotate(qiblaRotation),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (isAligned) EmeraldPrimary else GoldAccent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Explore,
                            contentDescription = "القبلة",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "الكعبة",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isAligned) EmeraldPrimary else GoldAccent
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (isAligned) EmeraldPrimary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface
        ) {
            Text(
                text = if (isAligned) "أنت متجه نحو القبلة تماماً" else "قم بتدوير الهاتف حتى يتطابق مؤشر الكعبة للأعلى",
                color = if (isAligned) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            )
        }
    }
}

private fun calculateQiblaBearing(lat: Double, lon: Double): Float {
    val kaabaLat = Math.toRadians(21.4225)
    val kaabaLon = Math.toRadians(39.8262)
    val userLat = Math.toRadians(lat)
    val userLon = Math.toRadians(lon)
    val dLon = kaabaLon - userLon
    val y = sin(dLon) * cos(kaabaLat)
    val x = cos(userLat) * sin(kaabaLat) - sin(userLat) * cos(kaabaLat) * cos(dLon)
    return ((Math.toDegrees(atan2(y, x)) + 360.0) % 360.0).toFloat()
}
