package com.pocketkit.app.tools.daily

import android.graphics.Bitmap
import android.graphics.Color
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.oned.Code128Writer
import com.google.zxing.oned.EAN13Writer
import com.pocketkit.app.ui.components.SectionCard
import com.pocketkit.app.ui.components.ToolScreen

@Composable
fun BarcodeScreen(onBack: () -> Unit) {
    var format by remember { mutableStateOf("Code128") }
    var text by remember { mutableStateOf("690123456789") }

    val bitmap = remember(format, text) {
        try {
            val writer = if (format == "Code128") Code128Writer() else EAN13Writer()
            val barcodeFormat = if (format == "Code128") BarcodeFormat.CODE_128 else BarcodeFormat.EAN_13
            val hints = mapOf(EncodeHintType.MARGIN to 2)
            val matrix = writer.encode(text, barcodeFormat, 800, 300, hints)
            val bmp = Bitmap.createBitmap(800, 300, Bitmap.Config.ARGB_8888)
            for (x in 0 until 800) for (y in 0 until 300) {
                bmp.setPixel(x, y, if (matrix[x, y]) Color.BLACK else Color.WHITE)
            }
            bmp
        } catch (e: Exception) {
            null
        }
    }

    ToolScreen("条形码生成", onBack, subtitle = "ZXING · LOCAL ENCODING") {
        SectionCard(title = "格式") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = format == "Code128", onClick = { format = "Code128" }, label = { Text("Code128") })
                FilterChip(selected = format == "EAN-13", onClick = { format = "EAN-13" }, label = { Text("EAN-13") })
            }
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text(if (format == "Code128") "任意内容" else "12-13 位数字") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }
        SectionCard(title = "结果") {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (bitmap != null) {
                    Image(
                        bitmap.asImageBitmap(),
                        contentDescription = "条形码",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(6.dp))
                    )
                } else {
                    Text(
                        "无法编码，请检查输入内容（EAN-13 需 12-13 位数字）",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}
