package com.example.util

import kotlin.math.*

class MathEvaluator {
    fun evaluate(expression: String): String {
        if (expression.isEmpty()) return ""
        return try {
            val processed = preprocess(expression)
            val result = MathParser(processed).parse()
            if (result.isNaN()) {
                "Error"
            } else {
                formatResult(result)
            }
        } catch (e: ArithmeticException) {
            "Divide by 0"
        } catch (e: Exception) {
            "Syntax Error"
        }
    }

    fun evaluateWithX(expression: String, xValue: Double): Double {
        if (expression.isEmpty()) return 0.0
        return try {
            // Replace "x" variables safely, with parental wrappers
            val exprWithX = expression.replace("x", "($xValue)")
            val processed = preprocess(exprWithX)
            val result = MathParser(processed).parse()
            if (result.isNaN()) 0.0 else result
        } catch (e: Exception) {
            Double.NaN
        }
    }

    private fun preprocess(expr: String): String {
        return expr
            .replace("×", "*")
            .replace("÷", "/")
            .replace("π", "3.141592653589793")
            .replace("e", "2.718281828459")
            .replace("√", "sqrt")
            // Handle scientific notation
            .replace(" ", "")
    }

    private fun formatResult(value: Double): String {
        // If it's an integer value, return without decimal
        return if (value == value.toLong().toDouble()) {
            value.toLong().toString()
        } else {
            // Rounded to 8 decimal places for accuracy without trailing noise
            val rounded = (value * 1e8).roundToLong() / 1e8
            if (abs(rounded) < 1e-6 || abs(rounded) > 1e12) {
                // Return scientific or direct
                String.format("%.6g", value)
            } else {
                rounded.toString()
            }
        }
    }
}

class MathParser(private val str: String) {
    private var pos = -1
    private var ch = 0

    private fun nextChar() {
        pos++
        ch = if (pos < str.length) str[pos].code else -1
    }

    private fun eat(charToEat: Int): Boolean {
        while (ch == ' '.code) nextChar()
        if (ch == charToEat) {
            nextChar()
            return true
        }
        return false
    }

    fun parse(): Double {
        nextChar()
        val x = parseExpression()
        if (pos < str.length) throw RuntimeException("Unexpected: " + ch.toChar())
        return x
    }

    private fun parseExpression(): Double {
        var x = parseTerm()
        while (true) {
            if (eat('+'.code)) x += parseTerm() // addition
            else if (eat('-'.code)) x -= parseTerm() // subtraction
            else break
        }
        return x
    }

    private fun parseTerm(): Double {
        var x = parseFactor()
        while (true) {
            if (eat('*'.code)) x *= parseFactor() // multiplication
            else if (eat('/'.code)) {
                val divisor = parseFactor()
                if (divisor == 0.0) throw ArithmeticException("Division by zero")
                x /= divisor // division
            } else if (eat('%'.code)) {
                // percentage helper or modulo
                val operand = parseFactor()
                if (operand == 0.0) {
                    x /= 100.0 // plain percent e.g. 50% = 0.5
                } else {
                    x %= operand
                }
            } else break
        }
        return x
    }

    private fun parseFactor(): Double {
        if (eat('+'.code)) return +parseFactor() // unary plus
        if (eat('-'.code)) return -parseFactor() // unary minus

        var x: Double
        val startPos = this.pos
        if (eat('('.code)) { // parentheses
            x = parseExpression()
            if (!eat(')'.code)) throw RuntimeException("Missing ')'")
        } else if (ch >= '0'.code && ch <= '9'.code || ch == '.'.code) { // numbers
            while (ch >= '0'.code && ch <= '9'.code || ch == '.'.code) nextChar()
            x = str.substring(startPos, this.pos).toDouble()
        } else if (ch >= 'a'.code && ch <= 'z'.code) { // functions
            while (ch >= 'a'.code && ch <= 'z'.code) nextChar()
            val func = str.substring(startPos, this.pos)
            if (eat('('.code)) {
                x = parseExpression()
                if (!eat(')'.code)) throw RuntimeException("Missing ')' for $func")
            } else {
                x = parseFactor()
            }
            x = when (func) {
                "sqrt" -> {
                    if (x < 0.0) throw IllegalArgumentException("Root of negative number")
                    sqrt(x)
                }
                "sin" -> sin(x) // Default: Radians
                "cos" -> cos(x)
                "tan" -> tan(x)
                "asin" -> asin(x)
                "acos" -> acos(x)
                "atan" -> atan(x)
                "log" -> log10(x)
                "ln" -> ln(x)
                else -> throw RuntimeException("Unknown function: $func")
            }
        } else {
            throw RuntimeException("Unexpected: " + ch.toChar())
        }

        if (eat('^'.code)) x = x.pow(parseFactor()) // exponentiation
        
        // Handle n! (factorial)
        if (eat('!'.code)) {
            val roundedVal = x.roundToInt()
            if (roundedVal in 0..100) {
                x = run {
                    var fact = 1.0
                    for (i in 1..roundedVal) fact *= i
                    fact
                }
            } else {
                throw ArithmeticException("Factorial limit exceeded")
            }
        }

        return x
    }
}
