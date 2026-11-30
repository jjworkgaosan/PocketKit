package com.pocketkit.app.tools.daily

import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pocketkit.app.ui.components.SectionCard
import com.pocketkit.app.ui.components.ToolScreen
import com.pocketkit.app.ui.components.showToast
import androidx.compose.ui.platform.LocalContext
import kotlin.math.PI
import kotlin.math.sin

private const val SAMPLE_RATE = 44100

private fun playPcm(data: ShortArray, loop: Boolean) {
    val track = AudioTrack(
        AudioManager.STREAM_MUSIC, SAMPLE_RATE,
        AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT,
        data.size * 2, if (loop) AudioTrack.MODE_STREAM else AudioTrack.MODE_STATIC
    )
    track.play()
    if (loop) {
        track.write(data, 0, data.size)
    } else {
        track.write(data, 0, data.size)
        Thread {
            Thread.sleep(data.size / SAMPLE_RATE * 1000L + 200)
            track.release()
        }.start()
        return
    }
}

@Composable
fun AudioToolScreen(mode: String, onBack: () -> Unit) {
    if (mode == "toner") ToneTool(onBack) else NoiseTool(onBack)
}

@Composable
private fun ToneTool(onBack: () -> Unit) {
    val context = LocalContext.current
    var frequency by remember { mutableFloatStateOf(440f) }
    ToolScreen("频率发声器", onBack, subtitle = "LOCAL PCM · SINE WAVE") {
        SectionCard(title = "音调") {
            Text("${frequency.toInt()} Hz")
            Slider(value = frequency, onValueChange = { frequency = it }, valueRange = 100f..2000f)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(261f, 440f, 880f, 1000f).forEach { hz ->
                    FilterChip(selected = frequency == hz, onClick = { frequency = hz }, label = { Text("${hz.toInt()}") })
                }
            }
            Button(onClick = {
                try {
                    val samples = ShortArray(SAMPLE_RATE) { i ->
                        (sin(2 * PI * frequency * i / SAMPLE_RATE) * 12000).toInt().toShort()
                    }
                    playPcm(samples, loop = false)
                } catch (e: Exception) {
                    showToast(context, "播放失败：${e.message ?: "未知错误"}")
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("播放 1 秒") }
        }
        SectionCard {
            Text(
                "声音由本机 PCM 合成，不加载任何音频文件。",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun NoiseTool(onBack: () -> Unit) {
    val context = LocalContext.current
    var kind by remember { mutableStateOf("白噪音") }
    var playing by remember { mutableStateOf(false) }
    var trackRef by remember { mutableStateOf<AudioTrack?>(null) }

    fun stop() {
        try { trackRef?.stop() } catch (_: Exception) { }
        try { trackRef?.release() } catch (_: Exception) { }
        trackRef = null
        playing = false
    }

    DisposableEffect(Unit) { onDispose { stop() } }

    ToolScreen("白噪音", onBack, subtitle = "GENERATED LOCALLY") {
        SectionCard(title = "噪声类型") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = kind == "白噪音", onClick = { kind = "白噪音"; stop() }, label = { Text("白噪音") })
                FilterChip(selected = kind == "粉噪音", onClick = { kind = "粉噪音"; stop() }, label = { Text("粉噪音") })
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    try {
                        val data = ShortArray(SAMPLE_RATE * 2) { i ->
                            val white = (Math.random() * 2 - 1).toFloat()
                            val value = if (kind == "白噪音") white else white * 0.35f + sin(i * 0.001).toFloat() * 0.2f
                            (value * 9000).toInt().toShort()
                        }
                        val track = AudioTrack(
                            AudioManager.STREAM_MUSIC, SAMPLE_RATE,
                            AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT,
                            data.size * 2, AudioTrack.MODE_STREAM
                        )
                        track.play()
                        track.write(data, 0, data.size)
                        trackRef = track
                        playing = true
                    } catch (e: Exception) {
                        showToast(context, "播放失败：${e.message ?: "未知错误"}")
                    }
                }, modifier = Modifier.weight(1f)) { Text("播放") }
                OutlinedButton(onClick = { stop() }, modifier = Modifier.weight(1f)) { Text("停止") }
            }
            Text(if (playing) "正在播放：$kind" else "已停止", style = MaterialTheme.typography.bodySmall)
        }
    }
}
