package com.pocketkit.app.tools.text

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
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
fun TextToolsScreen(onBack: () -> Unit) {
    var text by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }

    val characters = text.length
    val withoutSpaces = text.count { !it.isWhitespace() }
    val words = text.split(Regex("\\s+")).filter { it.isNotEmpty() }.size
    val lines = text.lines().size

    ToolScreen("文本工具箱", onBack) {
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
            Text(
                "字符 $characters · 非空白 $withoutSpaces · 词 $words · 行 $lines",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        SectionCard(title = "执行操作") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { result = text.uppercase() }, modifier = Modifier.weight(1f)) { Text("全大写") }
                Button(onClick = { result = text.lowercase() }, modifier = Modifier.weight(1f)) { Text("全小写") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        result = text.split(Regex("\\s+")).joinToString(" ") { word ->
                            word.replaceFirstChar { it.uppercaseChar() }
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("首字母大写") }
                Button(onClick = { result = text.reversed() }, modifier = Modifier.weight(1f)) { Text("反转") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { result = text.lines().distinct().joinToString("\n") },
                    modifier = Modifier.weight(1f)
                ) { Text("行去重") }
                Button(
                    onClick = { result = text.lines().filter { it.isNotBlank() }.joinToString("\n") },
                    modifier = Modifier.weight(1f)
                ) { Text("去空行") }
            }
        }
        SectionCard(title = "输出") {
            Text(
                result.ifEmpty { "结果将显示在这里" },
                style = MaterialTheme.typography.bodyMedium,
                color = if (result.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary
            )
            CopyButton(result)
        }
    }
}
