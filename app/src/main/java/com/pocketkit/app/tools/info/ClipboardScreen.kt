package com.pocketkit.app.tools.info

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.pocketkit.app.ui.components.CopyButton
import com.pocketkit.app.ui.components.SectionCard
import com.pocketkit.app.ui.components.ToolScreen

@Composable
fun ClipboardScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember {
        context.getSharedPreferences("pocketkit_scratch", android.content.Context.MODE_PRIVATE)
    }
    var text by remember { mutableStateOf(prefs.getString("scratch", "") ?: "") }

    ToolScreen("剪贴板暂存", onBack) {
        SectionCard(title = "离线文本暂存区") {
            OutlinedTextField(
                value = text,
                onValueChange = {
                    text = it
                    prefs.edit().putString("scratch", it).apply()
                },
                label = { Text("临时文本") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 8,
                maxLines = 16,
                shape = RoundedCornerShape(12.dp)
            )
            Text(
                "${text.length} 个字符 · 仅保存在本机应用私有目录",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            CopyButton(text)
            OutlinedButton(
                onClick = {
                    text = ""
                    prefs.edit().remove("scratch").apply()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("清空")
            }
        }
    }
}
