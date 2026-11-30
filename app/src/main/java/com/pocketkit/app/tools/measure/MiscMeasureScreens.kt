package com.pocketkit.app.tools.measure

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.pocketkit.app.ui.components.SectionCard
import com.pocketkit.app.ui.components.ToolScreen

@Composable
fun VibrationScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val vibrator = remember { context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator }
    val patterns = listOf(
        "短震" to longArrayOf(0, 120),
        "双击" to longArrayOf(0, 90, 80, 90),
        "长震" to longArrayOf(0, 700),
        "SOS" to longArrayOf(0, 100, 80, 100, 80, 100, 200, 250, 200, 250, 200, 250, 400, 100, 80, 100, 80, 100, 80, 100)
    )

    fun play(pattern: LongArray) {
        val v = vibrator ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            v.vibrate(VibrationEffect.createWaveform(pattern, -1))
        } else {
            @Suppress("DEPRECATION")
            v.vibrate(pattern, -1)
        }
    }

    ToolScreen("振动测试", onBack, subtitle = "VIBRATOR PATTERNS") {
        SectionCard(title = "选择节奏") {
            patterns.forEach { (label, pattern) ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { play(pattern) }, modifier = Modifier.weight(1f)) { Text(label) }
                    OutlinedButton(onClick = { vibrator?.cancel() }) { Text("停止") }
                }
            }
        }
        SectionCard {
            Text(
                "若设备不支持振动或已关闭振动反馈，此工具可能无效果。",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private val TEST_COLORS = listOf(
    "白" to Color.White, "黑" to Color.Black, "红" to Color(0xFFFF0000),
    "绿" to Color(0xFF00FF00), "蓝" to Color(0xFF0000FF), "灰" to Color(0xFF808080)
)

@Composable
fun ScreenTestScreen(onBack: () -> Unit) {
    var color by remember { mutableStateOf(Color.Black) }
    ToolScreen("屏幕检测", onBack, subtitle = "DISPLAY · DEAD PIXEL CHECK") {
        SectionCard(title = "切换纯色") {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TEST_COLORS.forEach { (name, value) ->
                    Button(
                        onClick = { color = value },
                        modifier = Modifier.weight(1f)
                    ) { Text(name, style = MaterialTheme.typography.labelSmall) }
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(380.dp)
                .background(color)
                .clickable { color = if (color == Color.Black) Color.White else Color.Black },
            contentAlignment = Alignment.Center
        ) {
            Text(
                "点击切换黑白",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                color = if (color == Color.Black) Color(0xFF444444) else Color(0xFFBBBBBB)
            )
        }
    }
}
