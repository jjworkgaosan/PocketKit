package com.pocketkit.app.tools.info

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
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

private fun toHalfWidth(text: String): String = buildString {
    text.forEach { c ->
        append(
            when (c) {
                '\u3000' -> ' '
                in '\uFF01'..'\uFF5E' -> (c.code - 0xFEE0).toChar()
                else -> c
            }
        )
    }
}

private fun toFullWidth(text: String): String = buildString {
    text.forEach { c ->
        append(
            when (c) {
                ' ' -> '\u3000'
                in '!'..'~' -> (c.code + 0xFEE0).toChar()
                else -> c
            }
        )
    }
}

@Composable
fun FormatScreen(onBack: () -> Unit) {
    var text by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }

    ToolScreen("文字排版", onBack) {
        SectionCard(title = "输入文本") {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("文本") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 5,
                maxLines = 10,
                shape = RoundedCornerShape(12.dp)
            )
        }
        SectionCard(title = "操作") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { result = toHalfWidth(text) }, modifier = Modifier.weight(1f)) {
                    Text("全角 → 半角")
                }
                Button(onClick = { result = toFullWidth(text) }, modifier = Modifier.weight(1f)) {
                    Text("半角 → 全角")
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { result = text.lines().joinToString("\n") { it.trim() } },
                    modifier = Modifier.weight(1f)
                ) { Text("清理行首行尾空格") }
                Button(
                    onClick = { result = text.replace(Regex("[ \\t]+"), " ") },
                    modifier = Modifier.weight(1f)
                ) { Text("合并连续空格") }
            }
        }
        SectionCard(title = "输出") {
            Text(result.ifEmpty { "结果将显示在这里" })
            CopyButton(result)
        }
    }
}
