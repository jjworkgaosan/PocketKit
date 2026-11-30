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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pocketkit.app.ui.components.SectionCard
import com.pocketkit.app.ui.components.ToolScreen
import kotlin.math.roundToInt

private val DIRECTIONS = arrayOf("北", "东北", "东", "东南", "南", "西南", "西", "西北")

@Composable
fun CompassScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val sensorManager = remember {
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    }
    var azimuth by remember { mutableFloatStateOf(0f) }
    var available by remember { mutableStateOf(true) }

    DisposableEffect(Unit) {
        val magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
        val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        if (magnetometer == null || accelerometer == null) {
            available = false
            onDispose { }
        } else {
            val gravity = FloatArray(3)
            val geomagnetic = FloatArray(3)
            val rotation = FloatArray(9)
            val inclination = FloatArray(3)
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    when (event.sensor.type) {
                        Sensor.TYPE_ACCELEROMETER -> System.arraycopy(event.values, 0, gravity, 0, 3)
                        Sensor.TYPE_MAGNETIC_FIELD -> System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                    }
                    if (SensorManager.getRotationMatrix(rotation, inclination, gravity, geomagnetic)) {
                        val values = SensorManager.getOrientation(rotation, FloatArray(3))
                        var degree = Math.toDegrees(values[0].toDouble()).toFloat()
                        if (degree < 0) degree += 360f
                        azimuth = degree
                    }
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }
            sensorManager.registerListener(listener, magnetometer, SensorManager.SENSOR_DELAY_UI)
            sensorManager.registerListener(listener, accelerometer, SensorManager.SENSOR_DELAY_UI)
            onDispose { sensorManager.unregisterListener(listener) }
        }
    }

    val degree = (azimuth.roundToInt() % 360 + 360) % 360
    val direction = DIRECTIONS[((degree + 22.5) / 45).toInt() % 8]

    ToolScreen("指南针", onBack) {
        SectionCard(title = "校准：以 8 字型缓慢移动设备") {
            if (!available) {
                Text("此设备缺少磁力计或加速度计。", color = MaterialTheme.colorScheme.error)
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Canvas(modifier = Modifier.size(250.dp)) {
                        val r = size.minDimension / 2f
                        drawCircle(color = Color(0xFFE8EDF5), radius = r)
                        drawCircle(color = Color(0xFFFFFFFF), radius = r * 0.82f)
                        val labels = arrayOf("N", "E", "S", "W")
                        for (i in 0 until 24) {
                            val angle = Math.toRadians(i * 15.0).toFloat()
                            val isMajor = i % 6 == 0
                            val inner = if (isMajor) r * 0.68f else r * 0.74f
                            val outer = r * 0.8f
                            drawLine(
                                color = if (isMajor) Color(0xFF415F91) else Color(0xFFB7C4D8),
                                start = Offset(center.x + inner * kotlin.math.sin(angle), center.y - inner * kotlin.math.cos(angle)),
                                end = Offset(center.x + outer * kotlin.math.sin(angle), center.y - outer * kotlin.math.cos(angle)),
                                strokeWidth = if (isMajor) 4f else 2f
                            )
                        }
                        for (i in 0 until 4) {
                            val angle = Math.toRadians(i * 90.0).toFloat()
                            val x = center.x + r * 0.55f * kotlin.math.sin(angle)
                            val y = center.y - r * 0.55f * kotlin.math.cos(angle)
                            drawCircle(
                                color = if (i == 0) Color(0xFFC0392B) else Color(0xFF6B7C96),
                                radius = 16f,
                                center = Offset(x, y)
                            )
                        }
                        val needleAngle = Math.toRadians(-azimuth.toDouble()).toFloat()
                        drawLine(
                            color = Color(0xFFC0392B),
                            start = center,
                            end = Offset(
                                center.x + r * 0.56f * kotlin.math.sin(needleAngle),
                                center.y - r * 0.56f * kotlin.math.cos(needleAngle)
                            ),
                            strokeWidth = 10f
                        )
                        drawCircle(color = Color(0xFF415F91), radius = 12f)
                    }
                    Text("$degree°  $direction", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text("方位角 $degree°", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}
