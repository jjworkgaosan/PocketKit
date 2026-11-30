package com.pocketkit.app.tools.measure

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pocketkit.app.ui.components.SectionCard
import com.pocketkit.app.ui.components.ToolScreen
import kotlin.math.floor

private val DP_PER_CM: Float = 160f / 2.54f

@Composable
fun RulerScreen(onBack: () -> Unit) {
    ToolScreen("屏幕尺子", onBack) {
        SectionCard(title = "将屏幕边缘对齐物体起点") {
            Text(
                "提示：1 cm ≈ ${DP_PER_CM.toInt()} dp。不同机型的实际物理尺寸可能有偏差，" +
                    "请用已知长度的物体校准后使用。",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val widthDp: Dp = maxWidth
                val totalCm = widthDp.value / DP_PER_CM
                Box(modifier = Modifier.fillMaxWidth().height(150.dp)) {
                    Canvas(modifier = Modifier.fillMaxWidth().height(120.dp)) {
                        val cmPx = DP_PER_CM * density
                        val baseline = size.height * 0.95f
                        drawLine(
                            color = Color(0xFF8FA1BB),
                            start = Offset(0f, baseline),
                            end = Offset(size.width, baseline),
                            strokeWidth = 2f
                        )
                        val mmCount = floor((totalCm * 10).toDouble()).toInt()
                        for (i in 0..mmCount) {
                            val x = i * cmPx / 10f
                            if (x > size.width) break
                            val isCm = i % 10 == 0
                            val isHalf = i % 5 == 0
                            val length = when {
                                isCm -> size.height * 0.6f
                                isHalf -> size.height * 0.35f
                                else -> size.height * 0.18f
                            }
                            drawLine(
                                color = if (isCm) Color(0xFF415F91) else Color(0xFF9FB0C8),
                                start = Offset(x, baseline - length),
                                end = Offset(x, baseline),
                                strokeWidth = if (isCm) 3f else 1.5f
                            )
                        }
                    }
                    for (i in 0..floor(totalCm.toDouble()).toInt().coerceAtMost(30)) {
                        Text(
                            "$i",
                            modifier = Modifier.offset(x = (i * DP_PER_CM + 2).dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF415F91)
                        )
                    }
                }
                Text(
                    "可测量长度约 ${totalCm.toString().take(4)} cm",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
