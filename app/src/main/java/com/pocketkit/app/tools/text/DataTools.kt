package com.pocketkit.app.tools.text

import android.util.Base64
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pocketkit.app.ui.components.CopyButton
import com.pocketkit.app.ui.components.ResultLine
import com.pocketkit.app.ui.components.SectionCard
import com.pocketkit.app.ui.components.ToolScreen
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

@Composable
fun JsonScreen(onBack: () -> Unit) {
    var input by remember { mutableStateOf("{\"name\":\"PocketKit\",\"offline\":true}") }
    var output by remember { mutableStateOf("") }
    ToolScreen("JSON 格式化", onBack, subtitle = "ORG.JSON · LOCAL") {
        SectionCard(title = "输入 JSON") {
            OutlinedTextField(value = input, onValueChange = { input = it }, modifier = Modifier.fillMaxWidth(), minLines = 5, shape = RoundedCornerShape(6.dp))
            Row {
                Button(onClick = {
                    output = try { JSONObject(input).toString(2) } catch (e: Exception) { "解析失败：${e.message}" }
                }) { Text("美化") }
                Button(onClick = {
                    output = try { JSONObject(input).toString() } catch (e: Exception) { "解析失败：${e.message}" }
                }) { Text("压缩") }
            }
        }
        SectionCard(title = "输出") {
            Text(output.ifEmpty { "结果将显示在这里" }, style = MaterialTheme.typography.bodySmall.copy(fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace))
            CopyButton(output)
        }
    }
}

@Composable
fun RegexScreen(onBack: () -> Unit) {
    var pattern by remember { mutableStateOf("[A-Za-z]+") }
    var text by remember { mutableStateOf("PocketKit 2026 offline") }
    val result = remember(pattern, text) {
        try {
            val regex = Regex(pattern)
            val matches = regex.findAll(text).toList()
            if (matches.isEmpty()) "无匹配" else matches.joinToString("\n") { m ->
                "「${m.value}」 位置 ${m.range.first}-${m.range.last}" +
                    if (m.groupValues.size > 1) "  组: ${m.groupValues.drop(1).joinToString("|")}" else ""
            }
        } catch (e: Exception) { "表达式错误：${e.message}" }
    }
    ToolScreen("正则测试", onBack, subtitle = "KOTLIN REGEX") {
        SectionCard(title = "表达式") {
            OutlinedTextField(value = pattern, onValueChange = { pattern = it }, label = { Text("正则") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(value = text, onValueChange = { text = it }, label = { Text("测试文本") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
        }
        SectionCard(title = "匹配结果") {
            Text(result, style = MaterialTheme.typography.bodySmall)
            CopyButton(result)
        }
    }
}

private fun aesKey(password: String) = MessageDigest.getInstance("SHA-256").digest(password.toByteArray(Charsets.UTF_8))

private fun aesEncrypt(text: String, password: String): String = try {
    val cipher = Cipher.getInstance("AES/GCM/NoPadding")
    val iv = ByteArray(12).also { SecureRandom().nextBytes(it) }
    cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(aesKey(password), "AES"), GCMParameterSpec(128, iv))
    val encrypted = cipher.doFinal(text.toByteArray(Charsets.UTF_8))
    Base64.encodeToString(iv + encrypted, Base64.NO_WRAP)
} catch (e: Exception) { "加密失败：${e.message}" }

private fun aesEncryptRaw(data: ByteArray, password: String): String = try {
    val cipher = Cipher.getInstance("AES/GCM/NoPadding")
    val iv = ByteArray(12).also { SecureRandom().nextBytes(it) }
    cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(aesKey(password), "AES"), GCMParameterSpec(128, iv))
    Base64.encodeToString(iv + cipher.doFinal(data), Base64.NO_WRAP)
} catch (e: Exception) { "加密失败：${e.message}" }

private fun aesDecrypt(text: String, password: String): String = try {
    val all = Base64.decode(text, Base64.NO_WRAP)
    val cipher = Cipher.getInstance("AES/GCM/NoPadding")
    cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(aesKey(password), "AES"), GCMParameterSpec(128, all.copyOfRange(0, 12)))
    String(cipher.doFinal(all.copyOfRange(12, all.size)), Charsets.UTF_8)
} catch (e: Exception) { "解密失败：密码错误或数据损坏" }

@Composable
fun AesScreen(onBack: () -> Unit) {
    var text by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("pocketkit") }
    var output by remember { mutableStateOf("") }
    var encrypt by remember { mutableStateOf(true) }
    ToolScreen("AES 加解密", onBack, subtitle = "AES-GCM · 256 BIT") {
        SectionCard(title = "参数") {
            OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("口令") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(value = text, onValueChange = { text = it }, label = { Text(if (encrypt) "明文" else "Base64 密文") }, modifier = Modifier.fillMaxWidth(), minLines = 4)
            Row {
                Button(onClick = { encrypt = true }) { Text("加密") }
                Button(onClick = { encrypt = false }) { Text("解密") }
            }
            Button(onClick = {
                output = if (encrypt) aesEncryptRaw(text.toByteArray(Charsets.UTF_8), password) else aesDecrypt(text, password)
            }, modifier = Modifier.fillMaxWidth()) { Text("执行") }
        }
        SectionCard(title = "输出") {
            Text(output, style = MaterialTheme.typography.bodySmall)
            CopyButton(output)
        }
    }
}

private val ID_WEIGHTS = intArrayOf(7, 9, 10, 5, 8, 4, 2, 1, 6, 3, 7, 9, 10, 5, 8, 4, 2)
private val ID_CODES = charArrayOf('1', '0', 'X', '9', '8', '7', '6', '5', '4', '3', '2')

private fun checkIdCard(id: String): String {
    if (id.length != 18) return "长度必须为 18 位"
    if (!id.substring(0, 17).all { it.isDigit() }) return "前 17 位必须为数字"
    var sum = 0
    for (i in 0 until 17) sum += (id[i] - '0') * ID_WEIGHTS[i]
    val expected = ID_CODES[sum % 11]
    val actual = id[17].uppercaseChar()
    return if (expected == actual) "校验通过" else "校验码错误，应为 $expected"
}

private fun checkLuhn(number: String): String {
    val digits = number.filter { it.isDigit() }
    if (digits.length < 12 || digits.length > 19) return "卡号长度无效"
    var sum = 0
    var double = false
    for (c in digits.reversed()) {
        var d = c - '0'
        if (double) { d *= 2; if (d > 9) d -= 9 }
        sum += d
        double = !double
    }
    return if (sum % 10 == 0) "Luhn 校验通过" else "Luhn 校验失败"
}

@Composable
fun CheckScreen(mode: String, onBack: () -> Unit) {
    var input by remember { mutableStateOf("") }
    val result = remember(input, mode) {
        if (input.isBlank()) "" else if (mode == "idcard") checkIdCard(input.trim()) else checkLuhn(input.trim())
    }
    ToolScreen(
        if (mode == "idcard") "身份证校验" else "银行卡校验",
        onBack,
        subtitle = if (mode == "idcard") "GB 11643 CHECKSUM" else "LUHN ALGORITHM"
    ) {
        SectionCard(title = "输入号码") {
            OutlinedTextField(value = input, onValueChange = { input = it }, label = { Text("号码") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        }
        SectionCard(title = "校验结果") {
            Text(
                result.ifEmpty { "请输入号码" },
                style = MaterialTheme.typography.titleMedium,
                color = if (result == "校验通过" || result == "Luhn 校验通过") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
        }
        SectionCard {
            Text("全部校验在本机完成，号码不会被保存或发送。", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private data class IpInfo(val network: String, val broadcast: String, val first: String, val last: String, val count: Long)

private fun calcIp(ip: String): IpInfo? {
    return try {
    val parts = ip.split("/")
    val address = parts[0].split(".").map { it.toInt() }
    if (address.size != 4 || address.any { it !in 0..255 }) return null
    val prefix = parts.getOrElse(1) { "24" }.toInt()
    if (prefix !in 0..32) return null
    val bits = (address[0] shl 24) or (address[1] shl 16) or (address[2] shl 8) or address[3]
    val mask = if (prefix == 0) 0 else (-1 shl (32 - prefix))
    val net = bits and mask
    val broadcast = net or mask.inv()
    fun format(value: Int) = listOf(value ushr 24, (value ushr 16) and 255, (value ushr 8) and 255, value and 255).joinToString(".")
    IpInfo(
        format(net), format(broadcast),
        if (prefix == 31 || prefix == 32) format(net) else format(net + 1),
        if (prefix == 31 || prefix == 32) format(broadcast) else format(broadcast - 1),
        if (prefix == 32) 1 else (1L shl (32 - prefix)) - 2
    )
    } catch (e: Exception) { null }
}

@Composable
fun IpCalcScreen(onBack: () -> Unit) {
    var input by remember { mutableStateOf("192.168.1.10/24") }
    val info = remember(input) { calcIp(input.trim()) }
    ToolScreen("IP 子网计算", onBack, subtitle = "CIDR · IPv4") {
        SectionCard(title = "输入 CIDR") {
            OutlinedTextField(value = input, onValueChange = { input = it }, label = { Text("例如 192.168.1.10/24") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        }
        SectionCard(title = "结果") {
            if (info != null) {
                ResultLine("网络地址", info.network)
                ResultLine("广播地址", info.broadcast)
                ResultLine("可用范围", "${info.first} - ${info.last}")
                ResultLine("可用主机数", info.count.toString())
                CopyButton("网络 ${info.network} / 广播 ${info.broadcast} / 可用 ${info.first}-${info.last}")
            } else {
                Text("请输入合法的 IPv4 CIDR 地址", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
fun CsvScreen(onBack: () -> Unit) {
    var input by remember { mutableStateOf("名称,数量,备注\nPocketKit,70,离线工具箱\nTermux,1,终端") }
    val rows = remember(input) { input.lines().filter { it.isNotBlank() }.map { line -> line.split(",") } }
    ToolScreen("CSV 预览", onBack, subtitle = "COMMA SEPARATED VALUES") {
        SectionCard(title = "CSV 文本") {
            OutlinedTextField(value = input, onValueChange = { input = it }, modifier = Modifier.fillMaxWidth(), minLines = 4)
        }
        SectionCard(title = "表格预览") {
            rows.forEach { row ->
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    row.forEach { cell -> Text(cell, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall) }
                }
            }
        }
    }
}
