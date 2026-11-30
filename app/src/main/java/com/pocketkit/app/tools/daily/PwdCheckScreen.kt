package com.pocketkit.app.tools.daily

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.pocketkit.app.ui.components.ResultLine
import com.pocketkit.app.ui.components.SectionCard
import com.pocketkit.app.ui.components.ToolScreen
import kotlin.math.log2

@Composable
fun PwdCheckScreen(onBack: () -> Unit) {
    var password by remember { mutableStateOf("") }
    val length = password.length
    val pool = buildSet {
        if (password.any { it.isLowerCase() }) add(26)
        if (password.any { it.isUpperCase() }) add(26)
        if (password.any { it.isDigit() }) add(10)
        if (password.any { !it.isLetterOrDigit() }) add(32)
    }.sum()
    val entropy = if (pool == 0 || length == 0) 0.0 else length * log2(pool.toDouble())
    val strength = when {
        entropy >= 100 -> "很强"
        entropy >= 70 -> "强"
        entropy >= 45 -> "中等"
        entropy > 0 -> "较弱"
        else -> "空"
    }
    ToolScreen("密码强度检测", onBack, subtitle = "ENTROPY ESTIMATION") {
        SectionCard(title = "输入密码") {
            OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("密码") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        }
        SectionCard(title = "评估结果") {
            Text(strength, style = MaterialTheme.typography.titleLarge)
            LinearProgressIndicator(
                progress = { (entropy / 120.0).coerceIn(0.0, 1.0).toFloat() },
                modifier = Modifier.fillMaxWidth()
            )
            ResultLine("字符数", "$length")
            ResultLine("字符池", "$pool")
            ResultLine("估算熵", "%.1f bit".format(entropy))
        }
        SectionCard {
            Text("评估在本机完成，密码不会被保存或发送。", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
