package com.pocketkit.app.tools.text

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.pocketkit.app.ui.components.CopyButton
import com.pocketkit.app.ui.components.SectionCard
import com.pocketkit.app.ui.components.ToolScreen
import java.util.Locale

@Composable
fun ColorToolsScreen(onBack: () -> Unit) {
    var hex by remember { mutableStateOf("#415F91") }
    var red by remember { mutableFloatStateOf(65f) }
    var green by remember { mutableFloatStateOf(95f) }
    var blue by remember { mutableFloatStateOf(145f) }

    fun syncFromRgb() {
        hex = String.format(Locale.US, "#%02X%02X%02X", red.toInt(), green.toInt(), blue.toInt())
    }

    fun syncFromHex(value: String) {
        hex = value
        try {
            val color = android.graphics.Color.parseColor(value)
            red = android.graphics.Color.red(color).toFloat()
            green = android.graphics.Color.green(color).toFloat()
            blue = android.graphics.Color.blue(color).toFloat()
        } catch (e: Exception) {
            // Ignore incomplete input.
        }
    }

    val androidColor = try {
        android.graphics.Color.parseColor(hex)
    } catch (e: Exception) {
        android.graphics.Color.parseColor("#000000")
    }
    val hsv = FloatArray(3).also { android.graphics.Color.colorToHSV(androidColor, it) }
    val composeColor = androidx.compose.ui.graphics.Color(androidColor)

    ToolScreen("颜色工具", onBack) {
        SectionCard(title = "HEX / RGB / HSV 互转") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(composeColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    hex.uppercase(),
                    color = if ((red + green + blue) / 3f > 140f) androidx.compose.ui.graphics.Color.Black else androidx.compose.ui.graphics.Color.White,
                    style = MaterialTheme.typography.titleLarge
                )
            }
            OutlinedTextField(
                value = hex,
                onValueChange = { syncFromHex(it) },
                label = { Text("HEX 色值") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            ColorSlider("R", red) { red = it; syncFromRgb() }
            ColorSlider("G", green) { green = it; syncFromRgb() }
            ColorSlider("B", blue) { blue = it; syncFromRgb() }
            Text("RGB：(${red.toInt()}, ${green.toInt()}, ${blue.toInt()})")
            Text("HSV：(${hsv[0].toInt()}°, ${"%.2f".format(hsv[1])}, ${"%.2f".format(hsv[2])})")
            CopyButton("HEX $hex · RGB(${red.toInt()}, ${green.toInt()}, ${blue.toInt()})")
        }
    }
}

@Composable
private fun ColorSlider(label: String, value: Float, onChange: (Float) -> Unit) {
    Column {
        Text("$label  ${value.toInt()}", style = MaterialTheme.typography.labelMedium)
        Slider(value = value, onValueChange = onChange, valueRange = 0f..255f)
    }
}
