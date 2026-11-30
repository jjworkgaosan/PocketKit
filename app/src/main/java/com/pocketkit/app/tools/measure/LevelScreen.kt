package com.pocketkit.app.tools.measure

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pocketkit.app.ui.components.SectionCard
import com.pocketkit.app.ui.components.ToolScreen
import kotlin.math.atan2
import kotlin.math.sqrt

@Composable
fun LevelScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val sensorManager = remember {
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    }
    var tiltX by remember { mutableFloatStateOf(0f) }
    var tiltY by remember { mutableFloatStateOf(0f) }
    var available by remember { mutableStateOf(true) }

    DisposableEffect(Unit) {
        val sensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        if (sensor == null) {
            available = false
            onDispose { }
        } else {
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    val x = event.values[0]
                    val y = event.values[1]
                    val z = event.values[2]
                    tiltX = Math.toDegrees(atan2(x.toDouble(), sqrt((y * y + z * z).toDouble()))).toFloat()
                    tiltY = Math.toDegrees(atan2(y.toDouble(), sqrt((x * x + z * z).toDouble()))).toFloat()
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }
            sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
            onDispose { sensorManager.unregisterListener(listener) }
        }
    }

    ToolScreen("水平仪", onBack) {
        SectionCard(title = "将设备平放，观察气泡位置") {
            if (!available) {
                Text("此设备没有加速度计，无法使用水平仪。", color = MaterialTheme.colorScheme.error)
            } else {
                val level = kotlin.math.abs(tiltX) < 2f && kotlin.math.abs(tiltY) < 2f
                val bubbleColor = if (level) Color(0xFF2E7D5B) else MaterialTheme.colorScheme.primary
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Canvas(
                        modifier = Modifier
                            .size(230.dp)
                            .clip(CircleShape)
                    ) {
                        val radius = size.minDimension / 2f
                        drawCircle(color = Color(0xFFE8EDF5), radius = radius)
                        drawCircle(color = Color(0xFFFFFFFF), radius = radius * 0.72f)
                        drawCircle(color = Color(0xFFC9D4E4), radius = radius * 0.34f)
                        val offsetX = (tiltX * 3.2f).coerceIn(-radius * 0.6f, radius * 0.6f)
                        val offsetY = (tiltY * 3.2f).coerceIn(-radius * 0.6f, radius * 0.6f)
                        drawCircle(
                            color = bubbleColor,
                            radius = 20.dp.toPx(),
                            center = center + Offset(offsetX, offsetY)
                        )
                        drawLine(
                            color = Color(0xFF90A0B8),
                            start = Offset(center.x - radius * 0.8f, center.y),
                            end = Offset(center.x + radius * 0.8f, center.y),
                            strokeWidth = 2f
                        )
                        drawLine(
                            color = Color(0xFF90A0B8),
                            start = Offset(center.x, center.y - radius * 0.8f),
                            end = Offset(center.x, center.y + radius * 0.8f),
                            strokeWidth = 2f
                        )
                    }
                    Text(
                        text = if (level) "已水平 ✓" else "请调整设备使气泡居中",
                        color = if (level) Color(0xFF2E7D5B) else MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                        Text("X  %.1f°".format(tiltX), style = MaterialTheme.typography.bodyMedium)
                        Text("Y  %.1f°".format(tiltY), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}
