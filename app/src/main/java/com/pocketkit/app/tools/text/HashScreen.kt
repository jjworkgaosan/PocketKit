package com.pocketkit.app.tools.text

import androidx.compose.foundation.layout.Arrangement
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
import java.security.MessageDigest

private val ALGORITHMS = listOf("MD5", "SHA-1", "SHA-256", "SHA-512")

private fun digest(text: String, algorithm: String): String {
    val bytes = MessageDigest.getInstance(algorithm).digest(text.toByteArray(Charsets.UTF_8))
    return bytes.joinToString("") { "%02x".format(it) }
}

@Composable
fun HashScreen(onBack: () -> Unit) {
    var text by remember { mutableStateOf("") }
    var algorithm by remember { mutableStateOf("SHA-256") }
    val result = remember(text, algorithm) {
        if (text.isEmpty()) "" else try {
            digest(text, algorithm)
        } catch (e: Exception) {
            "计算失败：${e.message}"
        }
    }

    ToolScreen("哈希计算", onBack) {
        SectionCard(title = "文本摘要 · 完全本地") {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("输入文本") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 4,
                maxLines = 8,
                shape = RoundedCornerShape(12.dp)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ALGORITHMS.forEach { algo ->
                    FilterChip(
                        selected = algorithm == algo,
                        onClick = { algorithm = algo },
                        label = { Text(algo) }
                    )
                }
            }
            Text(
                result.ifEmpty { "结果将显示在这里" },
                style = MaterialTheme.typography.bodyMedium,
                color = if (result.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary
            )
            CopyButton(result)
        }
        SectionCard {
            Text(
                "MD5 与 SHA-1 仅用于校验文件完整性，不应用于密码存储。",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
