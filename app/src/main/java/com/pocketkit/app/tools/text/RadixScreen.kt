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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pocketkit.app.ui.components.CopyButton
import com.pocketkit.app.ui.components.SectionCard
import com.pocketkit.app.ui.components.ToolScreen
import java.math.BigInteger

private val RADIXES = listOf(2, 8, 10, 16)

private fun radixName(radix: Int) = when (radix) {
    2 -> "二进制"
    8 -> "八进制"
    10 -> "十进制"
    16 -> "十六进制"
    else -> "$radix 进制"
}

@Composable
fun RadixScreen(onBack: () -> Unit) {
    var fromRadix by remember { mutableIntStateOf(10) }
    var input by remember { mutableStateOf("255") }

    val number = remember(input, fromRadix) {
        try {
            if (input.isBlank()) null else BigInteger(input.trim(), fromRadix)
        } catch (e: Exception) {
            null
        }
    }

    ToolScreen("进制转换", onBack) {
        SectionCard(title = "选择输入进制") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RADIXES.forEach { radix ->
                    FilterChip(
                        selected = fromRadix == radix,
                        onClick = { fromRadix = radix },
                        label = { Text(radixName(radix)) }
                    )
                }
            }
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                label = { Text("输入 ${radixName(fromRadix)} 数字") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            if (number == null && input.isNotBlank()) {
                Text("输入不是合法的 ${radixName(fromRadix)} 数字", color = MaterialTheme.colorScheme.error)
            }
        }

        SectionCard(title = "转换结果") {
            RADIXES.filter { it != fromRadix }.forEach { radix ->
                val value = number?.toString(radix).orEmpty()
                Text("${radixName(radix)}：$value", style = MaterialTheme.typography.bodyLarge)
                CopyButton(value, label = "复制 ${radixName(radix)}")
            }
        }
    }
}
