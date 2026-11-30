package com.pocketkit.app.tools.daily

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pocketkit.app.ui.components.CopyButton
import com.pocketkit.app.ui.components.SectionCard
import com.pocketkit.app.ui.components.ToolScreen
import java.util.Locale
import kotlin.math.ceil

@Composable
fun BillSplitterScreen(onBack: () -> Unit) {
    var totalText by remember { mutableStateOf("268.00") }
    var peopleText by remember { mutableStateOf("4") }
    var tip by remember { mutableStateOf(0) }
    var roundUp by remember { mutableStateOf(false) }

    val total = totalText.toDoubleOrNull() ?: 0.0
    val people = (peopleText.toIntOrNull() ?: 1).coerceAtLeast(1)
    val withTip = total * (1 + tip / 100.0)
    val raw = withTip / people
    val perPerson = if (roundUp) ceil(raw * 100) / 100.0 else raw
    val money = { value: Double -> String.format(Locale.US, "¥%.2f", value) }

    ToolScreen("分账计算器", onBack) {
        SectionCard(title = "AA 制 · 小费 · 均摊") {
            OutlinedTextField(
                value = totalText,
                onValueChange = { totalText = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text("总金额") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = peopleText,
                onValueChange = { peopleText = it.filter { c -> c.isDigit() } },
                label = { Text("人数") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Text("小费比例：$tip%")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(0, 5, 10, 15, 20).forEach { value ->
                    FilterChip(
                        selected = tip == value,
                        onClick = { tip = value },
                        label = { Text("$value%") }
                    )
                }
            }
            FilterChip(
                selected = roundUp,
                onClick = { roundUp = !roundUp },
                label = { Text("向上取整到分") }
            )
        }

        SectionCard(title = "计算结果") {
            Text("含小费总额：${money(withTip)}", style = MaterialTheme.typography.bodyLarge)
            Text("人均：${money(perPerson)}", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
            Button(onClick = { peopleText = (people + 1).toString() }, modifier = Modifier.fillMaxWidth()) {
                Text("增加一人")
            }
            CopyButton("人均 ${money(perPerson)}，共 $people 人，总额 ${money(withTip)}")
        }
    }
}
