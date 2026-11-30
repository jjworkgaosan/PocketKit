package com.pocketkit.app.tools.daily

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pocketkit.app.ui.components.CopyButton
import com.pocketkit.app.ui.components.SectionCard
import com.pocketkit.app.ui.components.ToolScreen
import java.security.SecureRandom

private val secureRandom = SecureRandom()

private val DICE_FACES = arrayOf("⚀", "⚁", "⚂", "⚃", "⚄", "⚅")

@Composable
fun RandomScreen(onBack: () -> Unit) {
    var minText by remember { mutableStateOf("1") }
    var maxText by remember { mutableStateOf("100") }
    var countText by remember { mutableStateOf("5") }
    var allowDuplicate by remember { mutableStateOf(true) }
    var results by remember { mutableStateOf(listOf<Int>()) }

    var dice by remember { mutableIntStateOf(4) }
    var diceHistory by remember { mutableStateOf(listOf<Int>()) }
    var drawText by remember { mutableStateOf("张三\n李四\n王五\n赵六") }
    var picked by remember { mutableStateOf<String?>(null) }

    ToolScreen("随机数与骰子", onBack) {
        SectionCard(title = "随机数生成") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = minText, onValueChange = { minText = it.filter { c -> c.isDigit() || c == '-' } },
                    label = { Text("最小值") }, modifier = Modifier.weight(1f), singleLine = true
                )
                OutlinedTextField(
                    value = maxText, onValueChange = { maxText = it.filter { c -> c.isDigit() || c == '-' } },
                    label = { Text("最大值") }, modifier = Modifier.weight(1f), singleLine = true
                )
                OutlinedTextField(
                    value = countText, onValueChange = { countText = it.filter { c -> c.isDigit() } },
                    label = { Text("个数") }, modifier = Modifier.weight(1f), singleLine = true
                )
            }
            Button(
                onClick = {
                    val min = minText.toIntOrNull() ?: 1
                    val max = maxText.toIntOrNull() ?: 100
                    val count = (countText.toIntOrNull() ?: 5).coerceIn(1, 200)
                    if (min > max) { results = emptyList(); return@Button }
                    val range = if (allowDuplicate) {
                        (1..count).map { min + secureRandom.nextInt(max - min + 1) }
                    } else {
                        (min..max).toList().shuffled(secureRandom).take(count)
                    }
                    results = range
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("生成") }
            Text(
                results.joinToString(", "),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            OutlinedButton(onClick = { allowDuplicate = !allowDuplicate }) {
                Text(if (allowDuplicate) "允许重复" else "不重复")
            }
            CopyButton(results.joinToString(", "))
        }

        SectionCard(title = "掷骰子") {
            Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
                Text(DICE_FACES[dice], style = MaterialTheme.typography.displayLarge)
                Button(onClick = {
                    val value = secureRandom.nextInt(6)
                    dice = value
                    diceHistory = (diceHistory + (value + 1)).takeLast(12)
                }) { Text("掷一次") }
                Text("最近：${diceHistory.joinToString(" ")}", style = MaterialTheme.typography.labelSmall)
            }
        }

        SectionCard(title = "随机抽签") {
            OutlinedTextField(
                value = drawText, onValueChange = { drawText = it },
                label = { Text("每行一个选项") }, modifier = Modifier.fillMaxWidth(), minLines = 3
            )
            Button(onClick = {
                val candidates = drawText.lines().map { it.trim() }.filter { it.isNotEmpty() }
                picked = if (candidates.isEmpty()) null else candidates[secureRandom.nextInt(candidates.size)]
            }, modifier = Modifier.fillMaxWidth()) { Text("抽取") }
            if (picked != null) {
                Text("抽中：$picked", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
        }
    }
}
