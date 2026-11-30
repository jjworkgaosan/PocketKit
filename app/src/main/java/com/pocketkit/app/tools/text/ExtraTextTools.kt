package com.pocketkit.app.tools.text

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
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
import com.pocketkit.app.ui.components.CopyButton
import com.pocketkit.app.ui.components.SectionCard
import com.pocketkit.app.ui.components.ToolScreen
import java.util.Locale

@Composable
fun ExtraTextToolScreen(mode: String, onBack: () -> Unit) {
    when (mode) {
        "markdown" -> MarkdownPreview(onBack)
        "lorem" -> LoremTool(onBack)
        "slugify" -> SlugifyTool(onBack)
        "caseconvert" -> CaseConvertTool(onBack)
        "numwords" -> NumWordsTool(onBack)
        "phonetic" -> PhoneticTool(onBack)
        "percent" -> PercentTool(onBack)
        "filesize" -> FileSizeTool(onBack)
    }
}

@Composable
private fun MarkdownPreview(onBack: () -> Unit) {
    var src by remember { mutableStateOf("# 标题\n\n**粗体** 和 *斜体*\n\n- 项目一\n- 项目二\n\n[链接](https://example.com)") }
    ToolScreen("Markdown 预览", onBack) {
        SectionCard(title = "源码") {
            OutlinedTextField(value = src, onValueChange = { src = it }, modifier = Modifier.fillMaxWidth(), minLines = 5)
        }
        SectionCard(title = "预览（纯文本渲染）") {
            src.lines().forEach { line ->
                val styled = when {
                    line.startsWith("# ") -> line.removePrefix("# ")
                    line.startsWith("## ") -> line.removePrefix("## ")
                    line.startsWith("- ") -> "• " + line.removePrefix("- ")
                    else -> line
                }
                Text(styled, style = if (line.startsWith("#")) MaterialTheme.typography.titleLarge
                                     else MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun LoremTool(onBack: () -> Unit) {
    var count by remember { mutableIntStateOf(3) }
    var result by remember { mutableStateOf("") }
    val words = listOf("lorem","ipsum","dolor","sit","amet","consectetur","adipiscing","elit","sed","do","eiusmod","tempor","incididunt","labore","magna","aliqua")
    ToolScreen("占位文本生成", onBack) {
        SectionCard(title = "生成参数") {
            Row {
                Button(onClick = { count = (count - 1).coerceAtLeast(1) }) { Text("−") }
                Text("  段落数 $count  ", style = MaterialTheme.typography.bodyLarge)
                Button(onClick = { count = (count + 1).coerceAtMost(20) }) { Text("+") }
            }
            Button(onClick = {
                result = (1..count).joinToString("\n\n") { p ->
                    (1..40).map { words[(p * 7 + it) % words.size] }.joinToString(" ") + "."
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("生成") }
        }
        SectionCard(title = "结果") {
            Text(result, style = MaterialTheme.typography.bodyMedium)
            CopyButton(result)
        }
    }
}

@Composable
private fun SlugifyTool(onBack: () -> Unit) {
    var input by remember { mutableStateOf("Hello World! 你好 测试 --- Foo_Bar") }
    ToolScreen("Slug 生成", onBack) {
        SectionCard(title = "输入标题") {
            OutlinedTextField(value = input, onValueChange = { input = it }, modifier = Modifier.fillMaxWidth(), minLines = 3)
        }
        SectionCard(title = "结果") {
            val slug = input.trim().lowercase(Locale.getDefault())
                .replace(Regex("[^a-z0-9\\u4e00-\\u9fa5]+"), "-")
                .trim('-')
            Text(slug, style = MaterialTheme.typography.bodyLarge)
            CopyButton(slug)
        }
    }
}

@Composable
private fun CaseConvertTool(onBack: () -> Unit) {
    var input by remember { mutableStateOf("hello world example") }
    ToolScreen("命名法转换", onBack) {
        SectionCard(title = "输入") {
            OutlinedTextField(value = input, onValueChange = { input = it }, modifier = Modifier.fillMaxWidth())
        }
        SectionCard(title = "结果") {
            val words = input.trim().split(Regex("[\\s_\\-]+")).filter { it.isNotEmpty() }
            val camel = words.mapIndexed { i, w -> if (i == 0) w else w.replaceFirstChar { it.uppercase() } }.joinToString("")
            val pascal = words.map { it.replaceFirstChar { c -> c.uppercase() } }.joinToString("")
            val snake = words.joinToString("_") { it.lowercase() }
            val kebab = words.joinToString("-") { it.lowercase() }
            listOf("camelCase" to camel, "PascalCase" to pascal, "snake_case" to snake, "kebab-case" to kebab).forEach {
                Column {
                    Text(it.first, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Text(it.second, style = MaterialTheme.typography.bodyLarge)
                }
            }
            CopyButton(listOf(camel, pascal, snake, kebab).joinToString("\n"))
        }
    }
}

@Composable
private fun NumWordsTool(onBack: () -> Unit) {
    var input by remember { mutableStateOf("12345.67") }
    ToolScreen("数字转中文", onBack) {
        SectionCard(title = "输入数字") {
            OutlinedTextField(value = input, onValueChange = { input = it }, modifier = Modifier.fillMaxWidth())
        }
        SectionCard(title = "结果") {
            val result = try { numberToChinese(input.toDouble()) } catch (e: Exception) { "请输入有效数字" }
            Text(result, style = MaterialTheme.typography.titleMedium)
            CopyButton(result)
        }
    }
}

private fun numberToChinese(value: Double): String {
    val digits = arrayOf("零","壹","贰","叁","肆","伍","陆","柒","捌","玖")
    val units = arrayOf("","拾","佰","仟")
    val bigUnits = arrayOf("","万","亿","兆")
    val neg = value < 0
    var intPart = kotlin.math.abs(value).toLong()
    if (intPart == 0L && value != 0.0) return (if (neg) "负" else "") + "零元" + decimalChinese(kotlin.math.abs(value))
    val groups = mutableListOf<Long>()
    while (intPart > 0) { groups.add(intPart % 10000); intPart /= 10000 }
    val sb = StringBuilder()
    for (i in groups.indices.reversed()) {
        val g = groups[i]
        var gStr = ""
        var zero = false
        for (j in 3 downTo 0) {
            val d = (g / pow10(j) % 10).toInt()
            if (d == 0) { if (gStr.isNotEmpty()) zero = true }
            else {
                if (zero) { gStr += "零"; zero = false }
                gStr += digits[d] + units[j]
            }
        }
        if (gStr.isNotEmpty()) sb.append(gStr).append(bigUnits[i])
    }
    return (if (neg) "负" else "") + sb.toString() + "元" + decimalChinese(kotlin.math.abs(value))
}

private fun pow10(n: Int): Long { var r = 1L; repeat(n) { r *= 10 }; return r }

private fun decimalChinese(value: Double): String {
    val dec = ((value - value.toLong()) * 100 + 0.5).toInt()
    val jiao = dec / 10; val fen = dec % 10
    val digits = arrayOf("零","壹","贰","叁","肆","伍","陆","柒","捌","玖")
    return when {
        jiao == 0 && fen == 0 -> "整"
        jiao == 0 -> "零${digits[fen]}分"
        fen == 0 -> "${digits[jiao]}角整"
        else -> "${digits[jiao]}角${digits[fen]}分"
    }
}

@Composable
private fun PhoneticTool(onBack: () -> Unit) {
    var input by remember { mutableStateOf("中文拼音测试") }
    // 小字典：常见字 -> 拼音，其余原样保留。完全离线。
    val dict = mapOf(
        '中' to "zhōng", '文' to "wén", '拼' to "pīn", '音' to "yīn",
        '测' to "cè", '试' to "shì", '你' to "nǐ", '好' to "hǎo",
        '世' to "shì", '界' to "jiè", '工' to "gōng", '具' to "jù",
        '手' to "shǒu", '机' to "jī", '使' to "shǐ", '用' to "yòng"
    )
    ToolScreen("汉字转拼音", onBack) {
        SectionCard(title = "输入中文") {
            OutlinedTextField(value = input, onValueChange = { input = it }, modifier = Modifier.fillMaxWidth(), minLines = 3)
        }
        SectionCard(title = "结果（内置常用字表）") {
            val result = input.map { dict[it] ?: it.toString() }.joinToString(" ")
            Text(result, style = MaterialTheme.typography.bodyLarge)
            CopyButton(result)
        }
    }
}

@Composable
private fun PercentTool(onBack: () -> Unit) {
    var a by remember { mutableStateOf("200") }
    var b by remember { mutableStateOf("250") }
    ToolScreen("百分比计算", onBack) {
        SectionCard(title = "数值") {
            OutlinedTextField(value = a, onValueChange = { a = it }, label = { Text("基准值 A") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = b, onValueChange = { b = it }, label = { Text("比较值 B") }, modifier = Modifier.fillMaxWidth())
        }
        SectionCard(title = "结果") {
            val va = a.toDoubleOrNull(); val vb = b.toDoubleOrNull()
            if (va != null && vb != null && va != 0.0) {
                Text("B 占 A 的：${"%.2f".format(vb / va * 100)}%", style = MaterialTheme.typography.bodyLarge)
                Text("B 比 A 增长：${"%.2f".format((vb - va) / va * 100)}%", style = MaterialTheme.typography.bodyLarge)
                Text("A 比 B 减少：${"%.2f".format((vb - va) / vb * 100)}%", style = MaterialTheme.typography.bodyLarge)
            } else Text("请输入有效数值", color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
private fun FileSizeTool(onBack: () -> Unit) {
    var input by remember { mutableStateOf("1048576") }
    ToolScreen("文件大小", onBack) {
        SectionCard(title = "字节数") {
            OutlinedTextField(value = input, onValueChange = { input = it }, label = { Text("bytes") }, modifier = Modifier.fillMaxWidth())
        }
        SectionCard(title = "换算结果") {
            val bytes = input.toDoubleOrNull()
            if (bytes != null) {
                Text("B     : ${"%.0f".format(bytes)}", style = MaterialTheme.typography.bodyMedium)
                Text("KB    : ${"%.2f".format(bytes / 1024)}", style = MaterialTheme.typography.bodyMedium)
                Text("MB    : ${"%.2f".format(bytes / 1024 / 1024)}", style = MaterialTheme.typography.bodyMedium)
                Text("GB    : ${"%.3f".format(bytes / 1024 / 1024 / 1024)}", style = MaterialTheme.typography.bodyMedium)
                Text("TB    : ${"%.4f".format(bytes / 1024.0 / 1024 / 1024 / 1024)}", style = MaterialTheme.typography.bodyMedium)
            } else Text("请输入有效数字", color = MaterialTheme.colorScheme.error)
        }
    }
}
