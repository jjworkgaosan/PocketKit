package com.pocketkit.app.tools.info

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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.pocketkit.app.ui.components.CopyButton
import com.pocketkit.app.ui.components.SectionCard
import com.pocketkit.app.ui.components.ToolScreen
import com.pocketkit.app.ui.components.showToast

@Composable
fun NotesScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("pocketkit_notes", android.content.Context.MODE_PRIVATE) }
    var title by remember { mutableStateOf(prefs.getString("title", "") ?: "") }
    var body by remember { mutableStateOf(prefs.getString("body", "") ?: "") }

    fun save() {
        prefs.edit().putString("title", title).putString("body", body).apply()
        showToast(context, "已保存到本机")
    }

    ToolScreen("离线便签", onBack, subtitle = "PRIVATE LOCAL STORAGE") {
        SectionCard(title = "便签内容") {
            OutlinedTextField(
                value = title, onValueChange = { title = it },
                label = { Text("标题") }, modifier = Modifier.fillMaxWidth(), singleLine = true,
                shape = RoundedCornerShape(6.dp)
            )
            OutlinedTextField(
                value = body, onValueChange = { body = it },
                label = { Text("正文") }, modifier = Modifier.fillMaxWidth(), minLines = 10,
                shape = RoundedCornerShape(6.dp)
            )
            Button(onClick = { save() }, modifier = Modifier.fillMaxWidth()) { Text("保存") }
        }
        SectionCard(title = "导出") {
            CopyButton("$title\n\n$body")
            Text(
                "内容仅保存在应用私有存储中，卸载应用将被清除。",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
