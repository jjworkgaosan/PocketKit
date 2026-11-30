package com.pocketkit.app.tools.text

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
import com.pocketkit.app.ui.components.CopyButton
import com.pocketkit.app.ui.components.ResultLine
import com.pocketkit.app.ui.components.SectionCard
import com.pocketkit.app.ui.components.ToolScreen
import java.math.BigInteger
import java.util.Locale
import kotlin.math.pow

private fun gcd(a: Long, b: Long): Long = if (b == 0L) a else gcd(b, a % b)
private fun lcm(a: Long, b: Long): Long = if (a == 0L || b == 0L) 0 else a / gcd(a, b) * b

@Composable
fun MathToolScreen(mode: String, onBack: () -> Unit) {
    when (mode) {
        "gcd" -> GcdTool(onBack)
        "prime" -> PrimeTool(onBack)
        "fraction" -> FractionTool(onBack)
        "permcomb" -> PermCombTool(onBack)
        "discount" -> DiscountTool(onBack)
        else -> LoanTool(onBack)
    }
}

@Composable
private fun NumField(label: String, value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value, onValueChange = onChange,
        label = { Text(label) }, modifier = Modifier.fillMaxWidth(), singleLine = true
    )
}

@Composable
private fun GcdTool(onBack: () -> Unit) {
    var a by remember { mutableStateOf("48") }
    var b by remember { mutableStateOf("18") }
    val x = a.toLongOrNull() ?: 0
    val y = b.toLongOrNull() ?: 0
    ToolScreen("GCD / LCM", onBack, subtitle = "EUCLIDEAN ALGORITHM") {
        SectionCard(title = "输入两个整数") {
            NumField("数字 A", a) { a = it.filter { c -> c.isDigit() } }
            NumField("数字 B", b) { b = it.filter { c -> c.isDigit() } }
        }
        SectionCard(title = "结果") {
            ResultLine("最大公约数 GCD", gcd(x, y).toString())
            ResultLine("最小公倍数 LCM", lcm(x, y).toString())
            CopyButton("GCD=${gcd(x, y)}, LCM=${lcm(x, y)}")
        }
    }
}

@Composable
private fun PrimeTool(onBack: () -> Unit) {
    var input by remember { mutableStateOf("97") }
    val n = input.toLongOrNull() ?: 0
    val result = remember(n) {
        if (n < 2) "请输入大于 1 的整数"
        else {
            var prime = true
            val factors = mutableListOf<Long>()
            var d = 2L
            var temp = n
            while (d * d <= temp) {
                while (temp % d == 0L) { factors.add(d); temp /= d }
                d++
            }
            if (temp > 1) factors.add(temp)
            prime = factors.size == 1 && factors[0] == n
            if (prime) "$n 是质数" else "$n 是合数，质因数：${factors.joinToString(" × ")}"
        }
    }
    ToolScreen("质数检测", onBack, subtitle = "PRIME & FACTORIZATION") {
        SectionCard(title = "输入整数") {
            NumField("数字", input) { input = it.filter { c -> c.isDigit() } }
        }
        SectionCard(title = "结果") {
            Text(result, style = MaterialTheme.typography.titleMedium)
            CopyButton(result)
        }
    }
}

private data class Fraction(val n: Long, val d: Long) {
    fun reduce(): Fraction {
        if (d == 0L) return this
        val g = gcd(kotlin.math.abs(n), kotlin.math.abs(d))
        var nn = n / g
        var dd = d / g
        if (dd < 0) { nn = -nn; dd = -dd }
        return Fraction(nn, dd)
    }
    override fun toString() = if (d == 1L) "$n" else "$n/$d"
}

@Composable
private fun FractionTool(onBack: () -> Unit) {
    var a by remember { mutableStateOf("1/2") }
    var b by remember { mutableStateOf("1/3") }
    fun parse(text: String): Fraction? {
        val parts = text.split("/")
        return try {
            val n = parts[0].toLong()
            val d = parts.getOrElse(1) { "1" }.toLong()
            if (d == 0L) null else Fraction(n, d).reduce()
        } catch (e: Exception) { null }
    }
    val fa = parse(a)
    val fb = parse(b)
    ToolScreen("分数计算", onBack, subtitle = "FRACTION ARITHMETIC") {
        SectionCard(title = "输入分数（如 3/4）") {
            NumField("分数 A", a) { a = it }
            NumField("分数 B", b) { b = it }
        }
        SectionCard(title = "结果") {
            if (fa != null && fb != null) {
                ResultLine("A + B", Fraction(fa.n * fb.d + fb.n * fa.d, fa.d * fb.d).reduce().toString())
                ResultLine("A - B", Fraction(fa.n * fb.d - fb.n * fa.d, fa.d * fb.d).reduce().toString())
                ResultLine("A × B", Fraction(fa.n * fb.n, fa.d * fb.d).reduce().toString())
                ResultLine("A ÷ B", Fraction(fa.n * fb.d, fa.d * fb.n).reduce().toString())
            } else {
                Text("分数格式不正确", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

private fun factorial(n: Int): BigInteger {
    var result = BigInteger.ONE
    for (i in 2..n) result = result.multiply(BigInteger.valueOf(i.toLong()))
    return result
}

@Composable
private fun PermCombTool(onBack: () -> Unit) {
    var n by remember { mutableStateOf("10") }
    var m by remember { mutableStateOf("3") }
    val nn = n.toIntOrNull() ?: 0
    val mm = m.toIntOrNull() ?: 0
    val valid = nn >= mm && mm >= 0 && nn <= 1000
    ToolScreen("排列组合", onBack, subtitle = "PERMUTATION & COMBINATION") {
        SectionCard(title = "参数") {
            NumField("总元素 n", n) { n = it.filter { c -> c.isDigit() } }
            NumField("选取 m", m) { m = it.filter { c -> c.isDigit() } }
        }
        SectionCard(title = "结果") {
            if (valid) {
                ResultLine("P(n,m) 排列", factorial(nn).divide(factorial(nn - mm)).toString())
                ResultLine("C(n,m) 组合", factorial(nn).divide(factorial(mm).multiply(factorial(nn - mm))).toString())
            } else {
                Text("需满足 0 ≤ m ≤ n 且 n ≤ 1000", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun DiscountTool(onBack: () -> Unit) {
    var price by remember { mutableStateOf("299") }
    var discount by remember { mutableStateOf("8.5") }
    val p = price.toDoubleOrNull() ?: 0.0
    val d = discount.toDoubleOrNull() ?: 10.0
    val final = p * d / 10.0
    ToolScreen("折扣计算", onBack, subtitle = "PRICE & DISCOUNT") {
        SectionCard(title = "输入") {
            NumField("原价", price) { price = it.filter { c -> c.isDigit() || c == '.' } }
            NumField("折扣（如 8.5 表示 85 折）", discount) { discount = it.filter { c -> c.isDigit() || c == '.' } }
        }
        SectionCard(title = "结果") {
            Text(String.format(Locale.CHINA, "折后 ¥%.2f", final), style = MaterialTheme.typography.titleLarge)
            ResultLine("节省", String.format(Locale.CHINA, "¥%.2f", p - final))
            CopyButton(String.format(Locale.CHINA, "折后 ¥%.2f，节省 ¥%.2f", final, p - final))
        }
    }
}

@Composable
private fun LoanTool(onBack: () -> Unit) {
    var principal by remember { mutableStateOf("1000000") }
    var rate by remember { mutableStateOf("3.5") }
    var years by remember { mutableStateOf("30") }
    var equalPrincipal by remember { mutableStateOf(false) }
    val p = principal.toDoubleOrNull() ?: 0.0
    val r = (rate.toDoubleOrNull() ?: 0.0) / 100.0 / 12
    val months = (years.toIntOrNull() ?: 0) * 12
    val monthly = if (r == 0.0 || months == 0) 0.0 else p * r * (1 + r).pow(months) / ((1 + r).pow(months) - 1)
    val total = monthly * months
    val firstMonth = if (equalPrincipal && months > 0) p / months + p * r else monthly
    ToolScreen("房贷计算", onBack, subtitle = "MORTGAGE REPAYMENT") {
        SectionCard(title = "贷款参数") {
            NumField("贷款本金（元）", principal) { principal = it.filter { c -> c.isDigit() || c == '.' } }
            NumField("年利率 %", rate) { rate = it.filter { c -> c.isDigit() || c == '.' } }
            NumField("年限", years) { years = it.filter { c -> c.isDigit() } }
            Row {
                FilterChip(selected = !equalPrincipal, onClick = { equalPrincipal = false }, label = { Text("等额本息") })
                FilterChip(selected = equalPrincipal, onClick = { equalPrincipal = true }, label = { Text("等额本金") })
            }
        }
        SectionCard(title = "测算结果") {
            ResultLine("首月月供", String.format(Locale.CHINA, "¥%.2f", if (equalPrincipal) firstMonth else monthly))
            ResultLine("还款总额", String.format(Locale.CHINA, "¥%.2f", if (equalPrincipal) p + p * r * (months + 1) / 2 else total))
            ResultLine("支付利息", String.format(Locale.CHINA, "¥%.2f", if (equalPrincipal) p * r * (months + 1) / 2 else total - p))
            Text("仅为数学测算，不含 Fees、保险与实际银行计息差异。", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
