package com.example.domain

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.roundToLong
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

enum class CalculationError {
    DIVIDE_BY_ZERO,
    DOMAIN_ERROR,
    SYNTAX_ERROR,
    OVERFLOW
}

sealed interface EvaluationResult {
    data object Empty : EvaluationResult
    data class Success(val formatted: String, val numericValue: Double) : EvaluationResult
    data class Error(val error: CalculationError) : EvaluationResult
}

object CalculatorEngine {

    private val exactMathContext = MathContext(34, RoundingMode.HALF_UP)

    fun evaluate(
        rawExpression: String,
        isDegreeMode: Boolean = true,
        autoCloseParentheses: Boolean = false
    ): EvaluationResult {
        val trimmed = rawExpression.trim()
        if (trimmed.isEmpty()) return EvaluationResult.Empty

        val prepared = if (autoCloseParentheses) {
            autoBalanceParentheses(trimmed)
        } else {
            trimmed
        }

        val tokens = try {
            tokenize(prepared)
        } catch (_: SyntaxException) {
            return EvaluationResult.Error(CalculationError.SYNTAX_ERROR)
        }

        if (tokens.isEmpty()) return EvaluationResult.Empty

        val withImplicitMul = insertImplicitMultiplication(tokens)

        // Use exact BigDecimal arithmetic when expression only uses basic arithmetic
        if (canEvaluateExact(withImplicitMul)) {
            return evaluateExact(withImplicitMul)
        }

        return evaluateScientific(withImplicitMul, isDegreeMode)
    }

    private fun autoBalanceParentheses(expr: String): String {
        val openCount = expr.count { it == '(' }
        val closeCount = expr.count { it == ')' }
        return if (openCount > closeCount) {
            expr + ")".repeat(openCount - closeCount)
        } else {
            expr
        }
    }

    private sealed interface Token {
        data class Number(val text: String) : Token
        data class Constant(val symbol: String) : Token
        data class Function(val name: String) : Token
        data class Operator(val symbol: Char) : Token
        data object LeftParen : Token
        data object RightParen : Token
        data object Percent : Token
        data object Factorial : Token
    }

    private class SyntaxException : Exception()
    private class MathDomainException(val error: CalculationError) : Exception()

    private fun tokenize(input: String): List<Token> {
        val tokens = mutableListOf<Token>()
        var i = 0
        while (i < input.length) {
            val ch = input[i]
            when {
                ch.isWhitespace() -> i++
                ch.isDigit() || ch == '.' -> {
                    val start = i
                    var dotCount = 0
                    while (i < input.length && (input[i].isDigit() || input[i] == '.')) {
                        if (input[i] == '.') dotCount++
                        if (dotCount > 1) throw SyntaxException()
                        i++
                    }
                    val numStr = input.substring(start, i)
                    if (numStr == ".") throw SyntaxException()
                    // Handle scientific notation like 1.5E-4 or 1.2E+8 when re-using formatted results
                    if (i < input.length && (input[i] == 'E' || input[i] == 'e')) {
                        // Distinguish Euler's constant 'e' vs scientific notation exponent '1E5'
                        val nextIdx = i + 1
                        if (nextIdx < input.length && (input[nextIdx].isDigit() || input[nextIdx] == '+' || input[nextIdx] == '-')) {
                            val expStart = i
                            i++ // consume E/e
                            if (i < input.length && (input[i] == '+' || input[i] == '-')) i++
                            if (i >= input.length || !input[i].isDigit()) {
                                // Not an exponent, rewind
                                i = expStart
                            } else {
                                while (i < input.length && input[i].isDigit()) i++
                                tokens.add(Token.Number(input.substring(start, i)))
                                continue
                            }
                        }
                    }
                    tokens.add(Token.Number(numStr))
                }
                ch == 'π' -> {
                    tokens.add(Token.Constant("π"))
                    i++
                }
                ch == 'e' -> {
                    tokens.add(Token.Constant("e"))
                    i++
                }
                ch == '√' -> {
                    tokens.add(Token.Function("sqrt"))
                    i++
                }
                ch.isLetter() -> {
                    val start = i
                    while (i < input.length && (input[i].isLetter() || input[i].isDigit() || input[i] == '⁻' || input[i] == '¹')) {
                        i++
                    }
                    val word = input.substring(start, i)
                    when (word) {
                        "sin", "cos", "tan", "asin", "acos", "atan", "ln", "log", "sqrt" -> {
                            tokens.add(Token.Function(word))
                        }
                        "sin⁻¹" -> tokens.add(Token.Function("asin"))
                        "cos⁻¹" -> tokens.add(Token.Function("acos"))
                        "tan⁻¹" -> tokens.add(Token.Function("atan"))
                        else -> throw SyntaxException()
                    }
                }
                ch == '(' -> {
                    tokens.add(Token.LeftParen)
                    i++
                }
                ch == ')' -> {
                    tokens.add(Token.RightParen)
                    i++
                }
                ch == '%' -> {
                    tokens.add(Token.Percent)
                    i++
                }
                ch == '!' -> {
                    tokens.add(Token.Factorial)
                    i++
                }
                ch == '+' -> {
                    tokens.add(Token.Operator('+'))
                    i++
                }
                ch == '-' || ch == '−' -> {
                    tokens.add(Token.Operator('-'))
                    i++
                }
                ch == '*' || ch == '×' -> {
                    tokens.add(Token.Operator('*'))
                    i++
                }
                ch == '/' || ch == '÷' -> {
                    tokens.add(Token.Operator('/'))
                    i++
                }
                ch == '^' -> {
                    tokens.add(Token.Operator('^'))
                    i++
                }
                else -> throw SyntaxException()
            }
        }
        return tokens
    }

    private fun insertImplicitMultiplication(tokens: List<Token>): List<Token> {
        if (tokens.isEmpty()) return tokens
        val result = mutableListOf<Token>()
        for (idx in tokens.indices) {
            val current = tokens[idx]
            if (idx > 0) {
                val prev = tokens[idx - 1]
                val prevEndsValue = prev is Token.Number ||
                    prev is Token.Constant ||
                    prev is Token.RightParen ||
                    prev is Token.Percent ||
                    prev is Token.Factorial
                val currStartsValue = current is Token.Number ||
                    current is Token.Constant ||
                    current is Token.Function ||
                    current is Token.LeftParen

                if (prevEndsValue && currStartsValue) {
                    result.add(Token.Operator('*'))
                }
            }
            result.add(current)
        }
        return result
    }

    private fun canEvaluateExact(tokens: List<Token>): Boolean {
        return tokens.none { token ->
            token is Token.Constant ||
                token is Token.Function ||
                token is Token.Factorial ||
                (token is Token.Operator && token.symbol == '^')
        }
    }

    private fun evaluateExact(tokens: List<Token>): EvaluationResult {
        return try {
            val parser = ExactParser(tokens)
            val result = parser.parse()
            val formatted = formatBigDecimal(result)
            EvaluationResult.Success(formatted, result.toDouble())
        } catch (_: SyntaxException) {
            EvaluationResult.Error(CalculationError.SYNTAX_ERROR)
        } catch (e: MathDomainException) {
            EvaluationResult.Error(e.error)
        } catch (_: ArithmeticException) {
            EvaluationResult.Error(CalculationError.OVERFLOW)
        }
    }

    private fun evaluateScientific(tokens: List<Token>, isDegreeMode: Boolean): EvaluationResult {
        return try {
            val parser = ScientificParser(tokens, isDegreeMode)
            val result = parser.parse()
            if (result.isNaN()) return EvaluationResult.Error(CalculationError.DOMAIN_ERROR)
            if (result.isInfinite()) return EvaluationResult.Error(CalculationError.OVERFLOW)
            EvaluationResult.Success(formatDouble(result), result)
        } catch (_: SyntaxException) {
            EvaluationResult.Error(CalculationError.SYNTAX_ERROR)
        } catch (e: MathDomainException) {
            EvaluationResult.Error(e.error)
        }
    }

    private class ExactParser(private val tokens: List<Token>) {
        private var pos = 0

        private fun peek(): Token? = tokens.getOrNull(pos)
        private fun consume(): Token = tokens[pos++]

        fun parse(): BigDecimal {
            val result = parseExpression()
            if (pos != tokens.size) throw SyntaxException()
            return result
        }

        private fun parseExpression(): BigDecimal {
            var value = parseTerm()
            while (true) {
                val op = (peek() as? Token.Operator)?.symbol
                if (op == '+' || op == '-') {
                    consume()
                    val right = parseTerm()
                    value = if (op == '+') value.add(right, exactMathContext) else value.subtract(right, exactMathContext)
                } else {
                    break
                }
            }
            return value
        }

        private fun parseTerm(): BigDecimal {
            var value = parseUnary()
            while (true) {
                val op = (peek() as? Token.Operator)?.symbol
                if (op == '*' || op == '/') {
                    consume()
                    val right = parseUnary()
                    value = if (op == '*') {
                        value.multiply(right, exactMathContext)
                    } else {
                        if (right.compareTo(BigDecimal.ZERO) == 0) {
                            throw MathDomainException(CalculationError.DIVIDE_BY_ZERO)
                        }
                        value.divide(right, exactMathContext)
                    }
                } else {
                    break
                }
            }
            return value
        }

        private fun parseUnary(): BigDecimal {
            val op = (peek() as? Token.Operator)?.symbol
            if (op == '+' || op == '-') {
                consume()
                val operand = parseUnary()
                return if (op == '-') operand.negate() else operand
            }
            return parsePostfix()
        }

        private fun parsePostfix(): BigDecimal {
            var value = parsePrimary()
            while (peek() is Token.Percent) {
                consume()
                value = value.divide(BigDecimal(100), exactMathContext)
            }
            return value
        }

        private fun parsePrimary(): BigDecimal {
            return when (val token = peek()) {
                is Token.Number -> {
                    consume()
                    try {
                        BigDecimal(token.text)
                    } catch (_: NumberFormatException) {
                        throw SyntaxException()
                    }
                }
                is Token.LeftParen -> {
                    consume()
                    val inner = parseExpression()
                    if (peek() !is Token.RightParen) throw SyntaxException()
                    consume()
                    inner
                }
                else -> throw SyntaxException()
            }
        }
    }

    private class ScientificParser(
        private val tokens: List<Token>,
        private val isDegreeMode: Boolean
    ) {
        private var pos = 0

        private fun peek(): Token? = tokens.getOrNull(pos)
        private fun consume(): Token = tokens[pos++]

        fun parse(): Double {
            val result = parseExpression()
            if (pos != tokens.size) throw SyntaxException()
            return result
        }

        private fun parseExpression(): Double {
            var value = parseTerm()
            while (true) {
                val op = (peek() as? Token.Operator)?.symbol
                if (op == '+' || op == '-') {
                    consume()
                    val right = parseTerm()
                    value = if (op == '+') value + right else value - right
                } else {
                    break
                }
            }
            return value
        }

        private fun parseTerm(): Double {
            var value = parsePower()
            while (true) {
                val op = (peek() as? Token.Operator)?.symbol
                if (op == '*' || op == '/') {
                    consume()
                    val right = parsePower()
                    value = if (op == '*') {
                        value * right
                    } else {
                        if (right == 0.0) throw MathDomainException(CalculationError.DIVIDE_BY_ZERO)
                        value / right
                    }
                } else {
                    break
                }
            }
            return value
        }

        private fun parsePower(): Double {
            val base = parseUnary()
            val op = (peek() as? Token.Operator)?.symbol
            if (op == '^') {
                consume()
                val exponent = parsePower()
                val result = base.pow(exponent)
                if (result.isNaN()) throw MathDomainException(CalculationError.DOMAIN_ERROR)
                if (result.isInfinite()) throw MathDomainException(CalculationError.OVERFLOW)
                return result
            }
            return base
        }

        private fun parseUnary(): Double {
            val op = (peek() as? Token.Operator)?.symbol
            if (op == '+' || op == '-') {
                consume()
                val operand = parseUnary()
                return if (op == '-') -operand else operand
            }
            return parsePostfix()
        }

        private fun parsePostfix(): Double {
            var value = parsePrimary()
            while (true) {
                when (peek()) {
                    is Token.Percent -> {
                        consume()
                        value /= 100.0
                    }
                    is Token.Factorial -> {
                        consume()
                        value = computeFactorial(value)
                    }
                    else -> break
                }
            }
            return value
        }

        private fun parsePrimary(): Double {
            return when (val token = peek()) {
                is Token.Number -> {
                    consume()
                    token.text.toDoubleOrNull() ?: throw SyntaxException()
                }
                is Token.Constant -> {
                    consume()
                    if (token.symbol == "π") PI else kotlin.math.E
                }
                is Token.Function -> {
                    consume()
                    val arg = if (peek() is Token.LeftParen) {
                        consume()
                        val inner = parseExpression()
                        if (peek() !is Token.RightParen) throw SyntaxException()
                        consume()
                        inner
                    } else {
                        if (token.name == "sqrt") {
                            parseUnary()
                        } else {
                            throw SyntaxException()
                        }
                    }
                    applyFunction(token.name, arg, isDegreeMode)
                }
                is Token.LeftParen -> {
                    consume()
                    val inner = parseExpression()
                    if (peek() !is Token.RightParen) throw SyntaxException()
                    consume()
                    inner
                }
                else -> throw SyntaxException()
            }
        }
    }

    private fun applyFunction(name: String, arg: Double, isDegreeMode: Boolean): Double {
        val angleRad = if (isDegreeMode) Math.toRadians(arg) else arg
        return when (name) {
            "sin" -> cleanTrigZero(sin(angleRad))
            "cos" -> cleanTrigZero(cos(angleRad))
            "tan" -> {
                val c = cos(angleRad)
                if (abs(c) < 1e-12) throw MathDomainException(CalculationError.DOMAIN_ERROR)
                cleanTrigZero(tan(angleRad))
            }
            "asin" -> {
                if (arg < -1.0 || arg > 1.0) throw MathDomainException(CalculationError.DOMAIN_ERROR)
                val rad = asin(arg)
                if (isDegreeMode) Math.toDegrees(rad) else rad
            }
            "acos" -> {
                if (arg < -1.0 || arg > 1.0) throw MathDomainException(CalculationError.DOMAIN_ERROR)
                val rad = acos(arg)
                if (isDegreeMode) Math.toDegrees(rad) else rad
            }
            "atan" -> {
                val rad = atan(arg)
                if (isDegreeMode) Math.toDegrees(rad) else rad
            }
            "ln" -> {
                if (arg <= 0.0) throw MathDomainException(CalculationError.DOMAIN_ERROR)
                ln(arg)
            }
            "log" -> {
                if (arg <= 0.0) throw MathDomainException(CalculationError.DOMAIN_ERROR)
                log10(arg)
            }
            "sqrt" -> {
                if (arg < 0.0) throw MathDomainException(CalculationError.DOMAIN_ERROR)
                sqrt(arg)
            }
            else -> throw SyntaxException()
        }
    }

    private fun cleanTrigZero(value: Double): Double {
        return if (abs(value) < 1e-12) 0.0 else value
    }

    private fun computeFactorial(value: Double): Double {
        if (value < 0.0 || value != kotlin.math.floor(value)) {
            throw MathDomainException(CalculationError.DOMAIN_ERROR)
        }
        val n = value.toInt()
        if (n > 170) throw MathDomainException(CalculationError.OVERFLOW)
        var acc = 1.0
        for (i in 2..n) {
            acc *= i
        }
        return acc
    }

    private fun formatBigDecimal(value: BigDecimal): String {
        val normalized = if (value.compareTo(BigDecimal.ZERO) == 0) {
            BigDecimal.ZERO
        } else {
            value.stripTrailingZeros()
        }
        val absVal = normalized.abs()
        if (absVal > BigDecimal.ZERO && (absVal >= BigDecimal("1E12") || absVal < BigDecimal("1E-8"))) {
            val rounded = normalized.round(MathContext(10, RoundingMode.HALF_UP)).stripTrailingZeros()
            return rounded.toString()
        }
        val roundedDisplay = normalized.setScale(12, RoundingMode.HALF_UP).stripTrailingZeros()
        return if (roundedDisplay.compareTo(BigDecimal.ZERO) == 0) {
            "0"
        } else {
            roundedDisplay.toPlainString()
        }
    }

    private fun formatDouble(value: Double): String {
        val clean = if (abs(value) < 1e-14) 0.0 else value
        if (clean == 0.0) return "0"

        val absVal = abs(clean)
        if (absVal >= 1e12 || absVal < 1e-8) {
            val bd = BigDecimal.valueOf(clean).round(MathContext(10, RoundingMode.HALF_UP)).stripTrailingZeros()
            return bd.toString()
        }

        // Round slightly to suppress binary floating-point noise (e.g., 0.30000000000000004)
        val rounded = BigDecimal.valueOf(clean)
            .round(MathContext(12, RoundingMode.HALF_UP))
            .stripTrailingZeros()
        val nearestInt = clean.roundToLong()
        if (abs(clean - nearestInt) < 1e-12 && absVal < 1e12) {
            return nearestInt.toString()
        }
        return rounded.toPlainString()
    }
}
