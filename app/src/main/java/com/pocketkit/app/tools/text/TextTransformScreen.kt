package com.pocketkit.app.tools.text

import android.text.Html
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
import com.pocketkit.app.ui.components.SectionCard
import com.pocketkit.app.ui.components.ToolScreen
import java.net.URLDecoder
import java.net.URLEncoder

private val MORSE = mapOf(
    'A' to ".-", 'B' to "-...", 'C' to "-.-.", 'D' to "-..", 'E' to ".", 'F' to "..-.",
    'G' to "--.", 'H' to "....", 'I' to "..", 'J' to ".---", 'K' to "-.-", 'L' to ".-..",
    'M' to "--", 'N' to "-.", 'O' to "---", 'P' to ".--.", 'Q' to "--.-", 'R' to ".-.",
    'S' to "...", 'T' to "-", 'U' to "..-", 'V' to "...-", 'W' to ".--", 'X' to "-..-",
    'Y' to "-.--", 'Z' to "--..", '0' to "-----", '1' to ".----", '2' to "..---",
    '3' to "...--", '4' to "....-", '5' to ".....", '6' to "-....", '7' to "--...",
    '8' to "---..", '9' to "----.", '.' to ".-.-.-", ',' to "--..--", '?' to "..--.."
)
private val MORSE_REVERSE = MORSE.entries.associate { (k, v) -> v to k }

private fun toMorse(text: String) = text.uppercase().map { c ->
    if (c == ' ') "/" else MORSE[c] ?: ""
}.filter { it.isNotEmpty() }.joinToString(" ")

private fun fromMorse(text: String) = text.trim().split(Regex("\\s+")).map { code ->
    if (code == "/") " " else MORSE_REVERSE[code]?.toString() ?: "?"
}.joinToString("")

private fun escapeUnicode(text: String) = buildString {
    text.forEach { c ->
        if (c.code > 127) append("\\u%04x".format(c.code)) else append(c)
    }
}

private fun unescapeUnicode(text: String): String {
    val regex = Regex("\\\\u([0-9a-fA-F]{4})")
    return regex.replace(text) { match -> match.groupValues[1].toInt(16).toChar().toString() }
}

@Composable
fun TextTransformScreen(mode: String, onBack: () -> Unit) {
    var input by remember { mutableStateOf("") }
    var output by remember { mutableStateOf("") }

    val (title, subtitle, encodeLabel, decodeLabel) = when (mode) {
        "morse" -> Quad("摩斯电码", "MORSE CODE", "转摩斯", "转文本")
        "urlencode" -> Quad("URL 编解码", "PERCENT ENCODING", "编码", "解码")
        "htmlentity" -> Quad("HTML 实体", "HTML ENTITIES", "转义", "反转义")
        else -> Quad("Unicode 转义", "UNICODE ESCAPE", "转义", "反转义")
    }

    fun encode() {
        output = when (mode) {
            "morse" -> toMorse(input)
            "urlencode" -> URLEncoder.encode(input, "UTF-8")
            "htmlentity" -> buildString {
                input.forEach { c ->
                    append(when (c) {
                        '<' -> "&lt;"
                        '>' -> "&gt;"
                        '&' -> "&amp;"
                        '"' -> "&quot;"
                        '\'' -> "&#39;"
                        else -> c.toString()
                    })
                }
            }
            else -> escapeUnicode(input)
        }
    }

    fun decode() {
        output = when (mode) {
            "morse" -> fromMorse(input)
            "urlencode" -> try { URLDecoder.decode(input, "UTF-8") } catch (e: Exception) { "解码失败" }
            "htmlentity" -> Html.fromHtml(input, Html.FROM_HTML_MODE_LEGACY).toString()
            else -> unescapeUnicode(input)
        }
    }

    ToolScreen(title, onBack, subtitle = subtitle) {
        SectionCard(title = "输入") {
            OutlinedTextField(
                value = input, onValueChange = { input = it },
                modifier = Modifier.fillMaxWidth(), minLines = 4, maxLines = 8,
                shape = RoundedCornerShape(6.dp)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { encode() }, modifier = Modifier.weight(1f)) { Text(encodeLabel) }
                Button(onClick = { decode() }, modifier = Modifier.weight(1f)) { Text(decodeLabel) }
            }
        }
        SectionCard(title = "输出") {
            Text(
                output.ifEmpty { "结果将显示在这里" },
                style = MaterialTheme.typography.bodyMedium,
                color = if (output.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary
            )
            CopyButton(output)
        }
    }
}

private data class Quad(val a: String, val b: String, val c: String, val d: String)
