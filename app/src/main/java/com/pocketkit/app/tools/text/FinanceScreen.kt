package com.pocketkit.app.tools.text

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
import kotlin.math.pow

@Composable
fun FinanceScreen(onBack: () -> Unit) {
    var principalText by remember { mutableStateOf("10000") }
    var rateText by remember { mutableStateOf("3.5") }
    var yearsText by remember { mutableStateOf("5") }
    var compound by remember { mutableStateOf(true) }

    val principal = principalText.toDoubleOrNull() ?: 0.0
    val rate = (rateText.toDoubleOrNull() ?: 0.0) / 100.0
    val years = (yearsText.toIntOrNull() ?: 0).coerceAtLeast(0)
    val total = if (compound) principal * (1 + rate).pow(years) else principal * (1 + rate * years)
    val interest = total - principal
    val money = { value: Double -> String.format(Locale.US, "¥%.2f", value) }

    ToolScreen("利息计算", onBack) {
        SectionCard(title = "输入参数") {
            OutlinedTextField(
                value = principalText, onValueChange = { principalText = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text("本金") }, modifier = Modifier.fillMaxWidth(), singleLine = true
            )
            OutlinedTextField(
                value = rateText, onValueChange = { rateText = it.filter { c -> c.isDigit() || c == '.' || c == '-' } },
                label = { Text("年利率 %") }, modifier = Modifier.fillMaxWidth(), singleLine = true
            )
            OutlinedTextField(
                value = yearsText, onValueChange = { yearsText = it.filter { c -> c.isDigit() } },
                label = { Text("年数") }, modifier = Modifier.fillMaxWidth(), singleLine = true
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = compound,
                    onClick = { compound = true },
                    label = { Text("复利") }
                )
                FilterChip(
                    selected = !compound,
                    onClick = { compound = false },
                    label = { Text("单利") }
                )
            }
        }
        SectionCard(title = "计算结果") {
            Text("本息合计：${money(total)}", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
            Text("利息：${money(interest)}", style = MaterialTheme.typography.bodyLarge)
            Text(
                "仅为本地数学计算，不构成任何投资建议。",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            CopyButton("本息合计 ${money(total)}，利息 ${money(interest)}")
        }
    }
}
