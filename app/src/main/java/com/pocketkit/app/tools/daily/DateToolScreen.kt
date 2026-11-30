package com.pocketkit.app.tools.daily

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import com.pocketkit.app.ui.components.CopyButton
import com.pocketkit.app.ui.components.ResultLine
import com.pocketkit.app.ui.components.SectionCard
import com.pocketkit.app.ui.components.ToolScreen
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val DATE_FORMAT = SimpleDateFormat("yyyy-MM-dd", Locale.CHINA)

private fun parseDate(text: String): Date? = try {
    DATE_FORMAT.parse(text)
} catch (e: Exception) {
    null
}

private fun daysBetween(a: Date, b: Date): Long {
    val ca = Calendar.getInstance().apply { time = a }
    val cb = Calendar.getInstance().apply { time = b }
    ca.set(Calendar.HOUR_OF_DAY, 12); ca.set(Calendar.MINUTE, 0); ca.set(Calendar.SECOND, 0)
    cb.set(Calendar.HOUR_OF_DAY, 12); cb.set(Calendar.MINUTE, 0); cb.set(Calendar.SECOND, 0)
    return Math.round((cb.timeInMillis - ca.timeInMillis) / 86_400_000.0)
}

@Composable
fun DateToolScreen(mode: String, onBack: () -> Unit) {
    when (mode) {
        "datediff" -> DateDiffTool(onBack)
        "age" -> AgeTool(onBack)
        "daysuntil" -> DaysUntilTool(onBack)
        "timestamp" -> TimestampTool(onBack)
        else -> WorldClockTool(onBack)
    }
}

@Composable
private fun DateField(label: String, value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        placeholder = { Text("yyyy-MM-dd") },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true
    )
}

@Composable
private fun DateDiffTool(onBack: () -> Unit) {
    var a by remember { mutableStateOf("2026-01-01") }
    var b by remember { mutableStateOf("2026-11-30") }
    val da = parseDate(a)
    val db = parseDate(b)
    val result = if (da != null && db != null) daysBetween(da, db) else null
    ToolScreen("日期间隔", onBack, subtitle = "DATE DIFFERENCE") {
        SectionCard(title = "输入日期") {
            DateField("起始日期", a) { a = it }
            DateField("结束日期", b) { b = it }
        }
        SectionCard(title = "结果") {
            Text(
                if (result != null) "$result 天" else "日期格式不正确",
                style = MaterialTheme.typography.displaySmall.copy(fontFamily = FontFamily.Monospace),
                color = if (result != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
            )
            if (result != null) CopyButton("$result 天")
        }
    }
}

@Composable
private fun AgeTool(onBack: () -> Unit) {
    var birth by remember { mutableStateOf("1995-06-15") }
    val date = parseDate(birth)
    val result = remember(date) {
        if (date == null) null else {
            val start = Calendar.getInstance().apply { time = date }
            val now = Calendar.getInstance()
            var years = now.get(Calendar.YEAR) - start.get(Calendar.YEAR)
            var months = now.get(Calendar.MONTH) - start.get(Calendar.MONTH)
            var days = now.get(Calendar.DAY_OF_MONTH) - start.get(Calendar.DAY_OF_MONTH)
            if (days < 0) { months--; days += start.getActualMaximum(Calendar.DAY_OF_MONTH) }
            if (months < 0) { years--; months += 12 }
            Triple(years, months, days)
        }
    }
    ToolScreen("年龄计算", onBack, subtitle = "AGE CALCULATOR") {
        SectionCard(title = "出生日期") {
            DateField("生日", birth) { birth = it }
        }
        SectionCard(title = "当前年龄") {
            if (result != null) {
                Text("${result.first} 岁 ${result.second} 个月 ${result.third} 天", style = MaterialTheme.typography.titleLarge)
                ResultLine("已出生天数", "${daysBetween(date!!, Date())} 天")
                CopyButton("${result.first} 岁 ${result.second} 个月 ${result.third} 天")
            } else {
                Text("日期格式不正确", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun DaysUntilTool(onBack: () -> Unit) {
    var target by remember { mutableStateOf("2027-01-01") }
    val date = parseDate(target)
    val days = if (date != null) daysBetween(Date(), date) else null
    ToolScreen("倒数日", onBack, subtitle = "COUNTDOWN DAYS") {
        SectionCard(title = "目标日期") {
            DateField("日期", target) { target = it }
        }
        SectionCard(title = "剩余") {
            Text(
                if (days != null) "$days 天" else "日期格式不正确",
                style = MaterialTheme.typography.displayMedium.copy(fontFamily = FontFamily.Monospace)
            )
            if (days != null) CopyButton("距离 $target 还有 $days 天")
        }
    }
}

@Composable
private fun TimestampTool(onBack: () -> Unit) {
    var seconds by remember { mutableStateOf((System.currentTimeMillis() / 1000).toString()) }
    var dateText by remember { mutableStateOf("") }
    val result = remember(seconds) {
        try {
            val millis = seconds.toLong() * 1000
            SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA).apply {
                timeZone = TimeZone.getDefault()
            }.format(Date(millis))
        } catch (e: Exception) { "无效时间戳" }
    }
    ToolScreen("时间戳转换", onBack, subtitle = "UNIX TIMESTAMP") {
        SectionCard(title = "秒级时间戳 → 本地时间") {
            OutlinedTextField(value = seconds, onValueChange = { seconds = it.filter { c -> c.isDigit() || c == '-' } }, label = { Text("时间戳") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Text(result, style = MaterialTheme.typography.titleMedium.copy(fontFamily = FontFamily.Monospace))
            CopyButton(result)
        }
        SectionCard(title = "日期 → 时间戳") {
            DateField("日期", dateText) { dateText = it }
            val parsed = parseDate(dateText)
            Button(onClick = { if (parsed != null) seconds = (parsed.time / 1000).toString() }, modifier = Modifier.fillMaxWidth()) { Text("转换") }
        }
    }
}

private val ZONES = listOf(
    "Asia/Shanghai" to "北京", "Asia/Tokyo" to "东京", "Europe/London" to "伦敦",
    "America/New_York" to "纽约", "America/Los_Angeles" to "洛杉矶", "UTC" to "UTC"
)

@Composable
private fun WorldClockTool(onBack: () -> Unit) {
    ToolScreen("世界时钟", onBack, subtitle = "LOCAL TIME · NO NETWORK") {
        SectionCard(title = "各时区当前时间") {
            ZONES.forEach { (zone, label) ->
                val format = SimpleDateFormat("yyyy-MM-dd  HH:mm:ss", Locale.CHINA)
                format.timeZone = TimeZone.getTimeZone(zone)
                ResultLine(label, format.format(Date()))
            }
        }
    }
}
