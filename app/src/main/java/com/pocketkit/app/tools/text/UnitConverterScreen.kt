package com.pocketkit.app.tools.text

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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

private data class UnitDef(
    val name: String,
    val toBase: (Double) -> Double,
    val fromBase: (Double) -> Double
)

private fun linear(factor: Double) = UnitDef("", { it * factor }, { it / factor })

private val CATEGORIES = mapOf(
    "长度" to listOf(
        UnitDef("米", { it }, { it }),
        UnitDef("千米", { it * 1000 }, { it / 1000 }),
        UnitDef("厘米", { it / 100 }, { it * 100 }),
        UnitDef("毫米", { it / 1000 }, { it * 1000 }),
        UnitDef("英寸", { it * 0.0254 }, { it / 0.0254 }),
        UnitDef("英尺", { it * 0.3048 }, { it / 0.3048 })
    ),
    "重量" to listOf(
        UnitDef("千克", { it }, { it }),
        UnitDef("克", { it / 1000 }, { it * 1000 }),
        UnitDef("吨", { it * 1000 }, { it / 1000 }),
        UnitDef("磅", { it * 0.45359237 }, { it / 0.45359237 }),
        UnitDef("盎司", { it * 0.028349523 }, { it / 0.028349523 })
    ),
    "温度" to listOf(
        UnitDef("摄氏度", { it }, { it }),
        UnitDef("华氏度", { (it - 32) * 5.0 / 9.0 }, { it * 9.0 / 5.0 + 32 }),
        UnitDef("开尔文", { it - 273.15 }, { it + 273.15 })
    ),
    "数据" to listOf(
        UnitDef("字节 B", { it }, { it }),
        UnitDef("KB", { it * 1024 }, { it / 1024 }),
        UnitDef("MB", { it * 1024 * 1024 }, { it / (1024 * 1024) }),
        UnitDef("GB", { it * 1024 * 1024 * 1024 }, { it / (1024 * 1024 * 1024) }),
        UnitDef("TB", { it * 1024L * 1024 * 1024 * 1024 }, { it / (1024L * 1024 * 1024 * 1024) })
    ),
    "速度" to listOf(
        UnitDef("m/s", { it }, { it }),
        UnitDef("km/h", { it / 3.6 }, { it * 3.6 }),
        UnitDef("mph", { it * 0.44704 }, { it / 0.44704 }),
        UnitDef("节", { it * 0.514444 }, { it / 0.514444 })
    ),
    "面积" to listOf(
        UnitDef("平方米", { it }, { it }),
        UnitDef("平方千米", { it * 1_000_000 }, { it / 1_000_000 }),
        UnitDef("平方英尺", { it * 0.09290304 }, { it / 0.09290304 }),
        UnitDef("亩", { it * 666.6666667 }, { it / 666.6666667 })
    ),
    "时间" to listOf(
        UnitDef("秒", { it }, { it }),
        UnitDef("分钟", { it * 60 }, { it / 60 }),
        UnitDef("小时", { it * 3600 }, { it / 3600 }),
        UnitDef("天", { it * 86400 }, { it / 86400 })
    )
)

@Composable
private fun UnitPicker(label: String, units: List<UnitDef>, value: UnitDef, onChange: (UnitDef) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        Button(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
            Text("$label：${value.name}")
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.fillMaxWidth()
        ) {
            units.forEach { unit ->
                DropdownMenuItem(
                    text = { Text(unit.name) },
                    onClick = { onChange(unit); expanded = false }
                )
            }
        }
    }
}

@Composable
fun UnitConverterScreen(onBack: () -> Unit) {
    var category by remember { mutableStateOf("长度") }
    val units = CATEGORIES.getValue(category)
    var fromUnit by remember(units) { mutableStateOf(units[0]) }
    var toUnit by remember(units) { mutableStateOf(units[1]) }
    var input by remember { mutableStateOf("1") }

    val value = input.toDoubleOrNull() ?: 0.0
    val result = toUnit.fromBase(fromUnit.toBase(value))

    ToolScreen("单位换算", onBack) {
        SectionCard(title = "选择类别") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CATEGORIES.keys.forEach { key ->
                    FilterChip(
                        selected = category == key,
                        onClick = { category = key; fromUnit = CATEGORIES.getValue(key)[0]; toUnit = CATEGORIES.getValue(key)[1] },
                        label = { Text(key) }
                    )
                }
            }
        }
        SectionCard(title = "换算") {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                label = { Text("输入数值") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            UnitPicker("从", units, fromUnit) { fromUnit = it }
            UnitPicker("到", units, toUnit) { toUnit = it }
            Text(
                String.format(Locale.US, "%.8g", result),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold
            )
            CopyButton(String.format(Locale.US, "%.8g", result))
        }
    }
}
