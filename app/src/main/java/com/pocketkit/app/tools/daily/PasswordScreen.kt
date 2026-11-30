package com.pocketkit.app.tools.daily

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pocketkit.app.ui.components.CopyButton
import com.pocketkit.app.ui.components.SectionCard
import com.pocketkit.app.ui.components.ToolScreen
import java.security.SecureRandom
import kotlin.math.log2

private const val LOWER = "abcdefghijkmnopqrstuvwxyz"
private const val UPPER = "ABCDEFGHJKLMNPQRSTUVWXYZ"
private const val DIGITS = "23456789"
private const val SYMBOLS = "!@#$%^&*()-_=+[]{}:,.?"

@Composable
fun PasswordScreen(onBack: () -> Unit) {
    var length by remember { mutableFloatStateOf(16f) }
    var useLower by remember { mutableStateOf(true) }
    var useUpper by remember { mutableStateOf(true) }
    var useDigits by remember { mutableStateOf(true) }
    var useSymbols by remember { mutableStateOf(true) }
    var password by remember { mutableStateOf("") }

    val pool = buildString {
        if (useLower) append(LOWER)
        if (useUpper) append(UPPER)
        if (useDigits) append(DIGITS)
        if (useSymbols) append(SYMBOLS)
    }

    fun generate() {
        if (pool.isEmpty()) return
        val secureRandom = SecureRandom()
        password = (1..length.toInt()).map { pool[secureRandom.nextInt(pool.length)] }.joinToString("")
    }

    val entropy = if (pool.isEmpty()) 0.0 else length * log2(pool.length.toDouble())
    val strength = when {
        entropy >= 100 -> "很强"
        entropy >= 70 -> "强"
        entropy >= 45 -> "中等"
        entropy > 0 -> "较弱"
        else -> "不可生成"
    }

    ToolScreen("密码生成器", onBack) {
        SectionCard(title = "使用 SecureRandom 在本机生成") {
            Text("长度：${length.toInt()} 位", fontWeight = FontWeight.SemiBold)
            Slider(
                value = length,
                onValueChange = { length = it },
                valueRange = 6f..64f,
                steps = 57
            )
            listOf(
                "小写字母" to useLower,
                "大写字母" to useUpper,
                "数字" to useDigits,
                "特殊符号" to useSymbols
            ).forEachIndexed { index, pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Checkbox(
                        checked = pair.second,
                        onCheckedChange = {
                            when (index) {
                                0 -> useLower = it
                                1 -> useUpper = it
                                2 -> useDigits = it
                                3 -> useSymbols = it
                            }
                        }
                    )
                    Text(pair.first)
                }
            }
            Button(onClick = { generate() }, modifier = Modifier.fillMaxWidth()) { Text("生成密码") }

            if (password.isNotEmpty()) {
                Text(password, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("估算强度：$strength（约 ${entropy.toInt()} bit）", style = MaterialTheme.typography.labelSmall)
                CopyButton(password)
            }
        }
        SectionCard {
            Text(
                "生成的密码不会保存在设备、云端或剪贴板历史之外；复制后请及时清理剪贴板。",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
