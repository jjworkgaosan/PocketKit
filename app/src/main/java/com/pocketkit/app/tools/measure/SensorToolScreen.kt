package com.pocketkit.app.tools.measure

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.pocketkit.app.ui.components.ResultLine
import com.pocketkit.app.ui.components.SectionCard
import com.pocketkit.app.ui.components.ToolScreen
import java.util.Locale
import kotlin.math.roundToInt

private data class SensorConfig(
    val type: Int,
    val labels: List<String>,
    val unit: String,
    val max: Float,
    val subtitle: String
)

private val CONFIGS = mapOf(
    "accel" to SensorConfig(Sensor.TYPE_ACCELEROMETER, listOf("X", "Y", "Z"), "m/s²", 20f, "ACCELEROMETER · 3-AXIS"),
    "magneto" to SensorConfig(Sensor.TYPE_MAGNETIC_FIELD, listOf("X", "Y", "Z"), "µT", 200f, "MAGNETOMETER · 3-AXIS"),
    "barometer" to SensorConfig(Sensor.TYPE_PRESSURE, listOf("气压"), "hPa", 1100f, "BAROMETER"),
    "lightmeter" to SensorConfig(Sensor.TYPE_LIGHT, listOf("照度"), "lux", 10000f, "AMBIENT LIGHT"),
    "proximity" to SensorConfig(Sensor.TYPE_PROXIMITY, listOf("距离"), "cm", 10f, "PROXIMITY"),
    "thermometer" to SensorConfig(Sensor.TYPE_AMBIENT_TEMPERATURE, listOf("温度"), "°C", 60f, "AMBIENT TEMPERATURE"),
    "hygrometer" to SensorConfig(Sensor.TYPE_RELATIVE_HUMIDITY, listOf("湿度"), "%", 100f, "RELATIVE HUMIDITY"),
    "stepcounter" to SensorConfig(Sensor.TYPE_STEP_COUNTER, listOf("累计步数"), "步", 100000f, "STEP COUNTER"),
    "heartrate" to SensorConfig(Sensor.TYPE_HEART_RATE, listOf("心率"), "bpm", 200f, "HEART RATE")
)

@Composable
fun SensorToolScreen(toolId: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val config = CONFIGS.getValue(toolId)
    val manager = remember { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }
    var values by remember { mutableStateOf(FloatArray(3)) }
    var available by remember { mutableStateOf(true) }

    DisposableEffect(toolId) {
        val sensor = manager.getDefaultSensor(config.type)
        if (sensor == null) {
            available = false
            onDispose { }
        } else {
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    values = event.values.copyOf()
                }
                override fun onAccuracyChanged(s: Sensor?, accuracy: Int) = Unit
            }
            manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
            onDispose { manager.unregisterListener(listener) }
        }
    }

    ToolScreen(
        title = when (toolId) {
            "accel" -> "加速度计"; "magneto" -> "磁力计"; "barometer" -> "气压计"
            "lightmeter" -> "光照计"; "proximity" -> "距离传感器"; "thermometer" -> "环境温度"
            "hygrometer" -> "湿度计"; "stepcounter" -> "计步器"; else -> "心率计"
        },
        onBack = onBack,
        subtitle = config.subtitle
    ) {
        if (!available) {
            SectionCard(title = "传感器不可用") {
                Text("此设备没有提供该类型的传感器。", color = MaterialTheme.colorScheme.error)
            }
        } else {
            SectionCard(title = "实时读数") {
                config.labels.forEachIndexed { index, label ->
                    val value = values.getOrElse(index) { 0f }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text(label, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                String.format(Locale.US, "%.2f %s", value, config.unit),
                                modifier = Modifier.weight(1.4f),
                                style = MaterialTheme.typography.titleLarge.copy(fontFamily = FontFamily.Monospace),
                                fontWeight = FontWeight.Bold
                            )
                        }
                        LinearProgressIndicator(
                            progress = { (kotlin.math.abs(value) / config.max).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
            SectionCard(title = "说明") {
                Text(
                    "读数直接来自系统传感器，以 UI 频率刷新。不同机型的精度与量程存在差异。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
