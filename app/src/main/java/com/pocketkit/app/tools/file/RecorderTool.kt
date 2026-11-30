package com.pocketkit.app.tools.file

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.pocketkit.app.ui.components.SectionCard
import com.pocketkit.app.ui.components.ToolScreen
import com.pocketkit.app.ui.components.showToast
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun RecorderTool(onBack: () -> Unit) {
    val context = LocalContext.current
    var hasPermission by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED)
    }
    var isRecording by remember { mutableStateOf(false) }
    var recorder by remember { mutableStateOf<MediaRecorder?>(null) }
    val files = remember { mutableStateListOf<File>() }
    var player by remember { mutableStateOf<MediaPlayer?>(null) }
    var playing by remember { mutableStateOf<String?>(null) }

    fun refreshFiles() {
        val dir = File(context.filesDir, "recordings")
        if (!dir.exists()) dir.mkdirs()
        files.clear()
        files.addAll(dir.listFiles().orEmpty().filter { it.extension == "m4a" || it.extension == "3gp" }.sortedByDescending { it.lastModified() })
    }

    remember { refreshFiles() }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasPermission = granted
    }

    ToolScreen("录音机", onBack) {
        if (!hasPermission) {
            SectionCard(title = "需要麦克风权限") {
                Text("录音保存在应用私有目录，不会离开本机。", style = MaterialTheme.typography.bodyMedium)
                Button(onClick = { permissionLauncher.launch(Manifest.permission.RECORD_AUDIO) }) { Text("授予麦克风权限") }
            }
        } else {
            SectionCard(title = "录音") {
                val statusText = if (isRecording) "● 正在录音…" else "准备就绪"
                val statusColor = if (isRecording) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                Text(statusText,
                    style = MaterialTheme.typography.titleMedium,
                    color = statusColor)
                Row(horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)) {
                    Button(onClick = {
                        try {
                            val dir = File(context.filesDir, "recordings").apply { mkdirs() }
                            val file = File(dir, "REC_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(java.util.Date())}.m4a")
                            val rec = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) MediaRecorder(context)
                                      else MediaRecorder()
                            rec.apply {
                                setAudioSource(MediaRecorder.AudioSource.MIC)
                                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                                setOutputFile(file.absolutePath)
                                prepare(); start()
                            }
                            recorder = rec
                            isRecording = true
                        } catch (e: Exception) {
                            showToast(context, "录音启动失败：${e.message}")
                        }
                    }, enabled = !isRecording) { Text("开始录音") }
                    OutlinedButton(onClick = {
                        try {
                            recorder?.stop(); recorder?.release()
                        } catch (e: Exception) { }
                        recorder = null
                        isRecording = false
                        refreshFiles()
                        showToast(context, "录音已保存")
                    }, enabled = isRecording) { Text("停止并保存") }
                }
            }
            SectionCard(title = "我的录音 · ${files.size}") {
                if (files.isEmpty()) {
                    Text("暂无录音", style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    LazyColumn {
                        items(files, key = { it.absolutePath }) { file ->
                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(file.name, style = MaterialTheme.typography.bodyMedium)
                                    Text("${file.length() / 1024} KB", style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = {
                                    player?.stop(); player?.release()
                                    player = MediaPlayer().apply {
                                        setDataSource(file.absolutePath)
                                        prepare(); start()
                                        setOnCompletionListener { playing = null }
                                    }
                                    playing = file.absolutePath
                                }) {
                                    Icon(Icons.Filled.PlayArrow, contentDescription = "播放")
                                }
                                IconButton(onClick = {
                                    file.delete(); refreshFiles(); showToast(context, "已删除")
                                }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "删除")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
