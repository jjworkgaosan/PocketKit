package com.pocketkit.app.tools.daily

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pocketkit.app.ui.components.CopyButton
import com.pocketkit.app.ui.components.SectionCard
import com.pocketkit.app.ui.components.ToolScreen
import java.security.SecureRandom
import java.util.UUID

private val secureRandom = SecureRandom()
private val DICE = arrayOf("⚀", "⚁", "⚂", "⚃", "⚄", "⚅")

@Composable
fun GeneratorToolScreen(mode: String, onBack: () -> Unit) {
    when (mode) {
        "uuid" -> UuidTool(onBack)
        "lottery" -> LotteryTool(onBack)
        "dice" -> DiceTool(onBack)
        else -> DrawTool(onBack)
    }
}

@Composable
private fun UuidTool(onBack: () -> Unit) {
    var count by remember { mutableFloatStateOf(5f) }
    var results by remember { mutableStateOf(listOf<String>()) }
    ToolScreen("UUID 生成", onBack, subtitle = "SECURE RANDOM · V4") {
        SectionCard(title = "生成参数") {
            Text("数量：${count.toInt()}")
            Slider(value = count, onValueChange = { count = it }, valueRange = 1f..50f)
            Button(onClick = {
                results = (1..count.toInt()).map { UUID.randomUUID().toString() }
            }, modifier = Modifier.fillMaxWidth()) { Text("生成") }
        }
        SectionCard(title = "结果") {
            results.forEach { Text(it, style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace)) }
            CopyButton(results.joinToString("\n"))
        }
    }
}

@Composable
private fun LotteryTool(onBack: () -> Unit) {
    var results by remember { mutableStateOf<List<String>>(emptyList()) }
    ToolScreen("彩票选号", onBack, subtitle = "RANDOM PICK · OFFLINE") {
        SectionCard(title = "双色球式选号：6 红 + 1 蓝") {
            Button(onClick = {
                val red = (1..33).toList().shuffled(secureRandom).take(6).sorted()
                val blue = 1 + secureRandom.nextInt(16)
                results = listOf(red.joinToString(" ") + "  +  $blue")
            }, modifier = Modifier.fillMaxWidth()) { Text("生成一注") }
            Button(onClick = {
                results = (1..5).map {
                    val red = (1..33).toList().shuffled(secureRandom).take(6).sorted()
                    val blue = 1 + secureRandom.nextInt(16)
                    red.joinToString(" ") + "  +  $blue"
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("生成五注") }
        }
        SectionCard(title = "结果") {
            results.forEachIndexed { index, line ->
                Text("${index + 1}.  $line", style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace))
            }
            CopyButton(results.joinToString("\n"))
        }
    }
}

@Composable
private fun DiceTool(onBack: () -> Unit) {
    var face by remember { mutableIntStateOf(3) }
    var history by remember { mutableStateOf(listOf<Int>()) }
    ToolScreen("骰子", onBack, subtitle = "1-6 DICE") {
        SectionCard(title = "投掷") {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text(DICE[face], style = MaterialTheme.typography.displayLarge)
                Text("点数 ${face + 1}", fontWeight = FontWeight.Bold)
                Button(onClick = {
                    face = secureRandom.nextInt(6)
                    history = (history + (face + 1)).takeLast(15)
                }) { Text("掷一次") }
                Text(
                    "最近：${history.joinToString(" ")}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun DrawTool(onBack: () -> Unit) {
    var text by remember { mutableStateOf("张三\n李四\n王五\n赵六\n钱七") }
    var picked by remember { mutableStateOf<String?>(null) }
    ToolScreen("抽签", onBack, subtitle = "RANDOM PICK") {
        SectionCard(title = "候选名单（每行一个）") {
            OutlinedTextField(value = text, onValueChange = { text = it }, modifier = Modifier.fillMaxWidth(), minLines = 5)
            Button(onClick = {
                val items = text.lines().map { it.trim() }.filter { it.isNotEmpty() }
                picked = if (items.isEmpty()) null else items[secureRandom.nextInt(items.size)]
            }, modifier = Modifier.fillMaxWidth()) { Text("抽取") }
            if (picked != null) {
                Text("抽中：$picked", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
        }
    }
}
