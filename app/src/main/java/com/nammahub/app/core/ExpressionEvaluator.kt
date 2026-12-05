package com.nammahub.app.core

import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.round
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

/**
 * Small, safe recursive-descent expression evaluator used by the basic and scientific calculators.
 * No android.* dependency, so it is covered by JVM unit tests.
 */
class ExpressionEvaluator(private val degrees: Boolean = true) {

    fun evaluate(expression: String): Double {
        val parser = Parser(expression, degrees)
        val result = parser.parseExpression()
        parser.skipSpaces()
        if (!parser.atEnd()) throw IllegalArgumentException("Unexpected input")
        if (result.isNaN() || result.isInfinite()) throw ArithmeticException("Undefined result")
        return result
    }

    private class Parser(private val text: String, private val degrees: Boolean) {
        private var pos = 0

        fun atEnd(): Boolean = pos >= text.length

        fun skipSpaces() {
            while (pos < text.length && text[pos].isWhitespace()) pos++
        }

        fun parseExpression(): Double {
            var value = parseTerm()
            while (true) {
                skipSpaces()
                val c = peek()
                value = when (c) {
                    '+' -> { pos++; value + parseTerm() }
                    '-' -> { pos++; value - parseTerm() }
                    else -> return value
                }
            }
        }

        private fun parseTerm(): Double {
            var value = parseFactor()
            while (true) {
                skipSpaces()
                value = when (peek()) {
                    '*' -> { pos++; value * parseFactor() }
                    '/' -> {
                        pos++
                        val divisor = parseFactor()
                        if (divisor == 0.0) throw ArithmeticException("Division by zero")
                        value / divisor
                    }
                    '%' -> {
                        pos++
                        val divisor = parseFactor()
                        if (divisor == 0.0) throw ArithmeticException("Division by zero")
                        value % divisor
                    }
                    else -> return value
                }
            }
        }

        private fun parseFactor(): Double {
            var value = parseUnary()
            skipSpaces()
            while (peek() == '!') {
                pos++
                value = factorial(value)
            }
            return value
        }

        private fun parseUnary(): Double {
            skipSpaces()
            if (peek() == '-') { pos++; return -parseUnary() }
            if (peek() == '+') { pos++; return parseUnary() }
            return parsePower()
        }

        private fun parsePower(): Double {
            val base = parsePrimary()
            skipSpaces()
            if (peek() == '^') {
                pos++
                return Math.pow(base, parseUnary())
            }
            return base
        }

        private fun parsePrimary(): Double {
            skipSpaces()
            if (atEnd()) throw IllegalArgumentException("Incomplete expression")
            val c = peek()
            if (c == '(') {
                pos++
                val value = parseExpression()
                skipSpaces()
                expect(')')
                return value
            }
            if (c.isDigit() || c == '.') return parseNumber()
            if (c.isLetter()) return parseIdentifier()
            throw IllegalArgumentException("Unexpected character: $c")
        }

        private fun parseNumber(): Double {
            val start = pos
            var dots = 0
            while (!atEnd()) {
                val c = text[pos]
                if (c.isDigit()) { pos++; continue }
                if (c == '.' && dots == 0) { dots++; pos++; continue }
                break
            }
            val raw = text.substring(start, pos)
            if (raw == ".") throw IllegalArgumentException("Invalid number")
            return raw.toDouble()
        }

        private fun parseIdentifier(): Double {
            val start = pos
            while (!atEnd() && (text[pos].isLetterOrDigit() || text[pos] == '_')) pos++
            val name = text.substring(start, pos).lowercase()
            skipSpaces()
            if (name == "pi") return Math.PI
            if (name == "e") return Math.E
            if (peek() == '(') {
                pos++
                val argument = parseExpression()
                skipSpaces()
                expect(')')
                return applyFunction(name, argument)
            }
            throw IllegalArgumentException("Unknown name: $name")
        }

        private fun applyFunction(name: String, value: Double): Double {
            val angle = if (degrees) Math.toRadians(value) else value
            return when (name) {
                "sqrt" -> { if (value < 0) throw ArithmeticException("Invalid input"); sqrt(value) }
                "sin" -> sin(angle)
                "cos" -> cos(angle)
                "tan" -> tan(angle)
                "log" -> log10(value)
                "ln" -> ln(value)
                "abs" -> abs(value)
                "round" -> round(value)
                "floor" -> floor(value)
                "ceil" -> kotlin.math.ceil(value)
                else -> throw IllegalArgumentException("Unknown function: $name")
            }
        }

        private fun factorial(value: Double): Double {
            if (value < 0 || value > 170 || value != floor(value)) throw ArithmeticException("Invalid factorial")
            var result = 1.0
            var n = value.toInt()
            while (n > 1) { result *= n; n-- }
            return result
        }

        private fun expect(expected: Char) {
            skipSpaces()
            if (peek() != expected) throw IllegalArgumentException("Expected $expected")
            pos++
        }

        private fun peek(): Char = if (atEnd()) '\u0000' else text[pos]
    }
}

/** Rounds to [decimals] places for display without binary noise. */
fun roundTo(value: Double, decimals: Int = 2): Double =
    BigDecimal(value).setScale(decimals, RoundingMode.HALF_UP).toDouble()

fun percentOf(percent: Double, value: Double): Double = value * percent / 100.0
fun percentChange(from: Double, to: Double): Double =
    if (from == 0.0) Double.NaN else (to - from) / from * 100.0
