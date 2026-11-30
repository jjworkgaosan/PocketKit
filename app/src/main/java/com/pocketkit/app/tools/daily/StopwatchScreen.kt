package com.pocketkit.app.tools.daily

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pocketkit.app.ui.components.SectionCard
import com.pocketkit.app.ui.components.ToolScreen
import com.pocketkit.app.ui.components.showToast
import kotlinx.coroutines.delay

private fun formatTime(ms: Long): String {
    val hours = ms / 3_600_000
    val minutes = (ms % 3_600_000) / 60_000
    val seconds = (ms % 60_000) / 1_000
    val millis = (ms % 1_000) / 10
    return "%02d:%02d:%02d.%02d".format(hours, minutes, seconds, millis)
}

@Composable
fun StopwatchScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var running by remember { mutableStateOf(false) }
    var elapsed by remember { mutableLongStateOf(0L) }
    var laps by remember { mutableStateOf(listOf<Long>()) }

    LaunchedEffect(running) {
        if (running) {
            var last = System.currentTimeMillis()
            while (running) {
                delay(33)
                val now = System.currentTimeMillis()
                elapsed += now - last
                last = now
            }
        }
    }

    var minutesInput by remember { mutableStateOf("1") }
    var remaining by remember { mutableLongStateOf(0L) }
    var countdownRunning by remember { mutableStateOf(false) }

    LaunchedEffect(countdownRunning) {
        if (countdownRunning) {
            while (remaining > 0 && countdownRunning) {
                delay(1000)
                remaining--
            }
            if (remaining == 0L) {
                countdownRunning = false
                showToast(context, "倒计时结束")
            }
        }
    }

    ToolScreen("秒表与计时", onBack) {
        SectionCard(title = "秒表") {
            Text(formatTime(elapsed), style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(onClick = { running = !running }, modifier = Modifier.weight(1f)) {
                    Text(if (running) "暂停" else "开始")
                }
                OutlinedButton(
                    onClick = { if (running) laps = laps + elapsed else { elapsed = 0; laps = emptyList() } },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (running) "计圈" else "重置")
                }
            }
            if (laps.isNotEmpty()) {
                LazyColumn(modifier = Modifier.fillMaxWidth().weight(1f, fill = false)) {
                    itemsIndexed(laps.reversed()) { index, lap ->
                        Text(
                            "第 ${laps.size - index} 圈   ${formatTime(lap)}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }

        SectionCard(title = "倒计时") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = minutesInput,
                    onValueChange = { minutesInput = it.filter { c -> c.isDigit() } },
                    label = { Text("分钟") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            val minutes = minutesInput.toLongOrNull() ?: 1
                            remaining = minutes * 60
                            countdownRunning = true
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("开始") }
                    OutlinedButton(
                        onClick = { countdownRunning = false; remaining = 0 },
                        modifier = Modifier.weight(1f)
                    ) { Text("清除") }
                }
                Text(
                    "剩余 ${remaining / 60} 分 ${remaining % 60} 秒",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
