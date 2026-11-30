package com.pocketkit.app.tools.measure

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaRecorder
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.core.content.ContextCompat
import com.pocketkit.app.ui.components.SectionCard
import com.pocketkit.app.ui.components.ToolScreen
import com.pocketkit.app.ui.components.showToast
import kotlinx.coroutines.delay
import kotlin.math.log10
import kotlin.math.roundToInt

@Composable
fun SoundMeterScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var running by remember { mutableStateOf(false) }
    var amplitude by remember { mutableFloatStateOf(0f) }
    var recorder by remember { mutableStateOf<MediaRecorder?>(null) }

    fun stop() {
        try {
            recorder?.stop()
        } catch (_: Exception) { }
        try {
            recorder?.release()
        } catch (_: Exception) { }
        recorder = null
        running = false
        amplitude = 0f
    }

    DisposableEffect(Unit) { onDispose { stop() } }

    LaunchedEffect(running) {
        if (running) {
            while (running) {
                delay(180)
                val level = try {
                    recorder?.maxAmplitude?.toFloat() ?: 0f
                } catch (_: Exception) { 0f }
                amplitude = if (level <= 0f) 0f else (20 * log10(level.toDouble())).toFloat().coerceIn(0f, 120f)
            }
        }
    }

    val permission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) showToast(context, "需要麦克风权限才能测量声级")
    }

    fun start() {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED
        ) {
            permission.launch(Manifest.permission.RECORD_AUDIO)
            return
        }
        try {
            val r = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            r.setAudioSource(MediaRecorder.AudioSource.MIC)
            r.setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP)
            r.setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)
            r.setOutputFile("/dev/null")
            r.prepare()
            r.start()
            recorder = r
            running = true
        } catch (e: Exception) {
            showToast(context, "无法启动麦克风：${e.message ?: "未知错误"}")
        }
    }

    ToolScreen("分贝计", onBack, subtitle = "SOUND LEVEL · MICROPHONE") {
        SectionCard(title = "实时声级估算") {
            Text(
                "%d dB".format(amplitude.roundToInt()),
                style = MaterialTheme.typography.displayMedium.copy(fontFamily = FontFamily.Monospace),
                fontWeight = FontWeight.Bold
            )
            LinearProgressIndicator(
                progress = { (amplitude / 120f).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { if (running) stop() else start() }, modifier = Modifier.weight(1f)) {
                    Text(if (running) "停止" else "开始测量")
                }
                OutlinedButton(onClick = { amplitude = 0f }) { Text("归零") }
            }
        }
        SectionCard(title = "说明") {
            Text(
                "该数值基于麦克风采样幅度的对数换算，仅作相对参考，不是专业声级计校准结果。音频数据不会保存或上传。",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
