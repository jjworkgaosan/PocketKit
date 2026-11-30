package com.pocketkit.app.tools.text

import android.util.Base64
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pocketkit.app.ui.components.CopyButton
import com.pocketkit.app.ui.components.SectionCard
import com.pocketkit.app.ui.components.ToolScreen

@Composable
fun Base64Screen(onBack: () -> Unit) {
    var input by remember { mutableStateOf("") }
    var encode by remember { mutableStateOf(true) }
    val result = remember(input, encode) {
        if (input.isEmpty()) "" else try {
            if (encode) {
                Base64.encodeToString(input.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
            } else {
                String(Base64.decode(input, Base64.NO_WRAP), Charsets.UTF_8)
            }
        } catch (e: Exception) {
            "解码失败：${e.message ?: "格式不正确"}"
        }
    }

    ToolScreen("Base64 编解码", onBack) {
        SectionCard(title = "选择方向") {
            Row {
                FilterChip(
                    selected = encode,
                    onClick = { encode = true },
                    label = { Text("编码 → Base64") }
                )
                FilterChip(
                    selected = !encode,
                    onClick = { encode = false },
                    label = { Text("解码 ← Base64") }
                )
            }
        }
        SectionCard(title = if (encode) "原文" else "Base64 文本") {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                label = { Text(if (encode) "输入文本" else "输入 Base64") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 5,
                maxLines = 10,
                shape = RoundedCornerShape(12.dp)
            )
        }
        SectionCard(title = "结果") {
            Text(
                result.ifEmpty { "结果将显示在这里" },
                style = MaterialTheme.typography.bodyMedium,
                color = if (result.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary
            )
            CopyButton(result)
        }
    }
}
