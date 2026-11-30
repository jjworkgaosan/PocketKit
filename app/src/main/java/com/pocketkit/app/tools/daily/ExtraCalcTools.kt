package com.pocketkit.app.tools.daily

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pocketkit.app.ui.components.SectionCard
import com.pocketkit.app.ui.components.ToolScreen
import kotlinx.coroutines.delay

@Composable
fun ExtraCalcToolScreen(mode: String, onBack: () -> Unit) {
    when (mode) {
        "bmi" -> BmiTool(onBack)
        "tip" -> TipTool(onBack)
        "fuel" -> FuelTool(onBack)
        "pomodoro" -> PomodoroTool(onBack)
    }
}

@Composable
private fun BmiTool(onBack: () -> Unit) {
    var height by remember { mutableStateOf("170") }
    var weight by remember { mutableStateOf("65") }
    ToolScreen("BMI 计算", onBack) {
        SectionCard(title = "输入") {
            OutlinedTextField(value = height, onValueChange = { height = it }, label = { Text("身高 (cm)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = weight, onValueChange = { weight = it }, label = { Text("体重 (kg)") }, modifier = Modifier.fillMaxWidth())
        }
        SectionCard(title = "结果") {
            val h = height.toDoubleOrNull(); val w = weight.toDoubleOrNull()
            if (h != null && w != null && h > 0) {
                val bmi = w / ((h / 100) * (h / 100))
                val label = when {
                    bmi < 18.5 -> "偏瘦"
                    bmi < 24 -> "正常"
                    bmi < 28 -> "偏胖"
                    else -> "肥胖"
                }
                Text("BMI：${"%.1f".format(bmi)}", style = MaterialTheme.typography.headlineMedium)
                Text("参考：${label}（中国成人标准）", style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else Text("请输入有效数值", color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
private fun TipTool(onBack: () -> Unit) {
    var amount by remember { mutableStateOf("200") }
    var rate by remember { mutableStateOf("15") }
    var people by remember { mutableStateOf("2") }
    ToolScreen("小费计算", onBack) {
        SectionCard(title = "输入") {
            OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("消费金额") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = rate, onValueChange = { rate = it }, label = { Text("小费比例 (%)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = people, onValueChange = { people = it }, label = { Text("人数") }, modifier = Modifier.fillMaxWidth())
        }
        SectionCard(title = "结果") {
            val a = amount.toDoubleOrNull(); val r = rate.toDoubleOrNull(); val p = people.toIntOrNull()
            if (a != null && r != null && p != null && p > 0) {
                val tip = a * r / 100
                Text("小费：¥${"%.2f".format(tip)}", style = MaterialTheme.typography.bodyLarge)
                Text("总额：¥${"%.2f".format(a + tip)}", style = MaterialTheme.typography.bodyLarge)
                Text("人均：¥${"%.2f".format((a + tip) / p)}", style = MaterialTheme.typography.bodyLarge)
            } else Text("请输入有效数值", color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
private fun FuelTool(onBack: () -> Unit) {
    var distance by remember { mutableStateOf("500") }
    var liters by remember { mutableStateOf("35") }
    var price by remember { mutableStateOf("7.5") }
    ToolScreen("油耗计算", onBack) {
        SectionCard(title = "输入") {
            OutlinedTextField(value = distance, onValueChange = { distance = it }, label = { Text("行驶里程 (km)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = liters, onValueChange = { liters = it }, label = { Text("加油量 (L)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("油价 (元/L)") }, modifier = Modifier.fillMaxWidth())
        }
        SectionCard(title = "结果") {
            val d = distance.toDoubleOrNull(); val l = liters.toDoubleOrNull(); val pr = price.toDoubleOrNull()
            if (d != null && l != null && pr != null && d > 0) {
                val per100 = l / d * 100
                Text("百公里油耗：${"%.2f".format(per100)} L", style = MaterialTheme.typography.bodyLarge)
                Text("每公里成本：¥${"%.2f".format(per100 / 100 * pr)}", style = MaterialTheme.typography.bodyLarge)
                Text("本次油费：¥${"%.2f".format(l * pr)}", style = MaterialTheme.typography.bodyLarge)
            } else Text("请输入有效数值", color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
private fun PomodoroTool(onBack: () -> Unit) {
    var totalSeconds by remember { mutableIntStateOf(25 * 60) }
    var remaining by remember { mutableLongStateOf(25 * 60L) }
    var running by remember { mutableStateOf(false) }
    var sessions by remember { mutableIntStateOf(0) }

    LaunchedEffect(running, remaining) {
        if (running && remaining > 0) {
            delay(1000)
            remaining -= 1
        } else if (running && remaining == 0L) {
            running = false
            sessions++
        }
    }

    ToolScreen("番茄钟", onBack) {
        SectionCard(title = "专注计时") {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                val m = remaining / 60; val s = remaining % 60
                Text("%02d:%02d".format(m, s), style = MaterialTheme.typography.displayLarge)
                CircularProgressIndicator(
                    progress = { (remaining.toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f) },
                    modifier = Modifier.padding(vertical = 16.dp).size(64.dp)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(onClick = { running = !running }) {
                        Text(if (running) "暂停" else "开始")
                    }
                    OutlinedButton(onClick = { running = false; remaining = totalSeconds.toLong() }) {
                        Text("重置")
                    }
                }
                Text("已完成专注：${sessions} 次", style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 12.dp))
            }
        }
    }
}
