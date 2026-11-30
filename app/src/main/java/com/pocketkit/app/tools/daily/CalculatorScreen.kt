package com.pocketkit.app.tools.daily

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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

@Composable
fun CalculatorScreen(onBack: () -> Unit) {
    var expression by remember { mutableStateOf("(12 + 8) * 3 / 4") }
    var result by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    fun calculate() {
        try {
            val value = ExpressionParser(expression).evaluate()
            result = if (value == value.toLong().toDouble() && !value.isInfinite()) {
                value.toLong().toString()
            } else {
                String.format(Locale.US, "%.10f", value).trimEnd('0').trimEnd('.')
            }
            error = null
        } catch (e: Exception) {
            result = null
            error = e.message ?: "计算失败"
        }
    }

    ToolScreen("计算器", onBack) {
        SectionCard(title = "表达式计算 · 不会上传任何输入") {
            OutlinedTextField(
                value = expression,
                onValueChange = { expression = it },
                label = { Text("表达式") },
                placeholder = { Text("例如 (12 + 8) * 3 / 4") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("12+8*3", "(1+2)*3", "100/7", "7%3", "1+2+3+4").forEach { sample ->
                    FilterChip(
                        selected = false,
                        onClick = { expression = sample },
                        label = { Text(sample) }
                    )
                }
            }
            Button(onClick = { calculate() }, modifier = Modifier.fillMaxWidth()) {
                Text("计算")
            }
            if (error != null) {
                Text("错误：${error}", color = MaterialTheme.colorScheme.error)
            }
            if (result != null) {
                Text("结果", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(result!!, style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
                CopyButton(result!!)
            }
        }
        SectionCard(title = "支持") {
            Text("四则运算、括号、小数、正负号与取余（%）。解析在本机完成，不使用脚本引擎。")
        }
    }
}
