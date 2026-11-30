package com.pocketkit.app.tools.daily

/**
 * A tiny, dependency-free arithmetic expression evaluator.
 * Supports + - * / % ( ) decimals and unary minus. No eval(), no network, no reflection.
 */
internal class ExpressionParser(private val input: String) {
    private var pos = 0

    fun evaluate(): Double {
        val value = expression()
        skipWhitespace()
        if (pos != input.length) throw IllegalArgumentException("存在无法识别的字符")
        return value
    }

    private fun expression(): Double {
        var value = term()
        while (true) {
            skipWhitespace()
            when (peek()) {
                '+' -> { pos++; value += term() }
                '-' -> { pos++; value -= term() }
                else -> return value
            }
        }
    }

    private fun term(): Double {
        var value = factor()
        while (true) {
            skipWhitespace()
            when (peek()) {
                '*' -> { pos++; value *= factor() }
                '/' -> {
                    pos++
                    val divisor = factor()
                    if (divisor == 0.0) throw IllegalArgumentException("除数不能为 0")
                    value /= divisor
                }
                '%' -> {
                    pos++
                    val divisor = factor()
                    if (divisor == 0.0) throw IllegalArgumentException("除数不能为 0")
                    value %= divisor
                }
                else -> return value
            }
        }
    }

    private fun factor(): Double {
        skipWhitespace()
        return when (peek()) {
            '+' -> { pos++; factor() }
            '-' -> { pos++; -factor() }
            '(' -> {
                pos++
                val value = expression()
                skipWhitespace()
                if (peek() != ')') throw IllegalArgumentException("括号不匹配")
                pos++
                value
            }
            else -> number()
        }
    }

    private fun number(): Double {
        val start = pos
        var hasDot = false
        while (pos < input.length) {
            val c = input[pos]
            if (c.isDigit()) { pos++; continue }
            if (c == '.' && !hasDot) { hasDot = true; pos++; continue }
            break
        }
        if (start == pos || (pos == start + 1 && input[start] == '.')) {
            throw IllegalArgumentException("数字格式不正确")
        }
        return input.substring(start, pos).toDouble()
    }

    private fun peek(): Char = if (pos < input.length) input[pos] else '\u0000'

    private fun skipWhitespace() {
        while (pos < input.length && input[pos].isWhitespace()) pos++
    }
}
