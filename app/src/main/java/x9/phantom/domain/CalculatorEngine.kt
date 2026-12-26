package x9.phantom.domain

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

enum class CalcErrorType {
    DIVIDE_BY_ZERO,
    INVALID_EXPRESSION,
    OVERFLOW
}

sealed interface CalculationResult {
    data object Empty : CalculationResult
    data class Success(val raw: String, val formatted: String) : CalculationResult
    data class Error(val type: CalcErrorType) : CalculationResult
}

object CalculatorEngine {

    private val mathContext = MathContext.DECIMAL128
    private val displaySymbols = DecimalFormatSymbols(Locale.US)
    private val scientificFormat = DecimalFormat("0.######E0", displaySymbols)
    private val maxMagnitude = BigDecimal("1E100")
    private val minSubnormal = BigDecimal("1E-12")
    private val maxExpressionLength = 80
    private val maxNumberDigits = 18

    private val binaryOps = setOf('+', '−', '×', '÷')

    fun normalizeExpression(input: String): String {
        return input
            .replace('-', '−')
            .replace('*', '×')
            .replace('/', '÷')
            .replace(",", "")
            .replace(" ", "")
    }

    fun isOperator(ch: Char): Boolean = ch in binaryOps

    fun appendDigit(expr: String, digit: String, justEvaluated: Boolean): String {
        if (justEvaluated) return digit
        if (expr.length >= maxExpressionLength) return expr
        val normalized = expr
        if (normalized.isNotEmpty() && normalized.last() == '%') {
            return "$normalized×$digit"
        }
        val segment = currentNumberSegment(normalized)
        val rawDigits = segment.filter { it.isDigit() }
        if (rawDigits.length >= maxNumberDigits) return normalized

        // Replace lone leading zero
        if (segment == "0" || segment == "−0") {
            return normalized.dropLast(1) + digit
        }
        return normalized + digit
    }

    fun appendDecimal(expr: String, justEvaluated: Boolean): String {
        if (justEvaluated) return "0."
        if (expr.length >= maxExpressionLength) return expr
        if (expr.isEmpty()) return "0."
        val last = expr.last()
        if (last == '%') return "$expr×0."
        if (isOperator(last)) return "${expr}0."
        val segment = currentNumberSegment(expr)
        if (segment.contains('.')) return expr
        return "$expr."
    }

    fun appendOperator(expr: String, op: Char, justEvaluated: Boolean): String {
        val target = normalizeOp(op)
        if (expr.isEmpty()) {
            return if (target == '−') "−" else expr
        }
        if (justEvaluated && expr.isNotEmpty()) {
            return "$expr$target"
        }
        val last = expr.last()
        if (last == '.') {
            return "${expr.dropLast(1)}$target"
        }
        if (expr == "−") {
            return if (target == '−') expr else ""
        }
        if (isOperator(last)) {
            // Allow unary minus after × or ÷
            if (target == '−' && (last == '×' || last == '÷')) {
                return "$expr$target"
            }
            // Replace trailing operator(s)
            var trimmed = expr
            while (trimmed.isNotEmpty() && isOperator(trimmed.last())) {
                trimmed = trimmed.dropLast(1)
            }
            return if (trimmed.isEmpty()) {
                if (target == '−') "−" else ""
            } else {
                "$trimmed$target"
            }
        }
        return if (expr.length < maxExpressionLength) "$expr$target" else expr
    }

    fun appendPercent(expr: String): String {
        if (expr.isEmpty() || expr.length >= maxExpressionLength) return expr
        val last = expr.last()
        if (last.isDigit() || last == '.') {
            val cleaned = if (last == '.') expr.dropLast(1) else expr
            return if (cleaned.isNotEmpty() && cleaned.last().isDigit()) "$cleaned%" else expr
        }
        return expr
    }

    fun toggleSign(expr: String): String {
        if (expr.isEmpty()) return "−"
        if (expr == "−") return ""

        // Find start index of the last number (including optional trailing %)
        var end = expr.length
        if (expr.endsWith('%')) end -= 1
        var i = end - 1
        while (i >= 0 && (expr[i].isDigit() || expr[i] == '.')) {
            i--
        }
        if (i == end - 1) {
            // Expression ends with an operator
            val last = expr.last()
            return if (last == '−' && (expr.length == 1 || isOperator(expr[expr.length - 2]))) {
                expr.dropLast(1)
            } else if (last == '×' || last == '÷') {
                "${expr}−"
            } else {
                expr
            }
        }
        val numStart = i + 1
        return if (i >= 0 && expr[i] == '−') {
            val isUnary = (i == 0) || isOperator(expr[i - 1])
            if (isUnary) {
                expr.removeRange(i, i + 1)
            } else {
                // Binary subtraction -> change to addition
                expr.substring(0, i) + "+" + expr.substring(numStart)
            }
        } else if (i >= 0 && expr[i] == '+') {
            expr.substring(0, i) + "−" + expr.substring(numStart)
        } else {
            expr.substring(0, numStart) + "−" + expr.substring(numStart)
        }
    }

    fun deleteLast(expr: String): String = if (expr.isNotEmpty()) expr.dropLast(1) else ""

    fun evaluate(expression: String, forLivePreview: Boolean = false): CalculationResult {
        val clean = normalizeExpression(expression)
        if (clean.isEmpty()) return CalculationResult.Empty

        val trimmed = if (forLivePreview) {
            clean.trimEnd { isOperator(it) }
        } else {
            clean
        }
        if (trimmed.isEmpty() || trimmed == "−" || trimmed == ".") {
            return CalculationResult.Empty
        }
        if (!forLivePreview && isOperator(trimmed.last())) {
            return CalculationResult.Error(CalcErrorType.INVALID_EXPRESSION)
        }
        if (forLivePreview && trimmed == clean && !clean.any { it in binaryOps || it == '%' }) {
            return CalculationResult.Empty
        }
        // For live preview, avoid showing just a leading unary negative number
        if (forLivePreview && trimmed.startsWith('−') && trimmed.drop(1).none { it in binaryOps || it == '%' }) {
            return CalculationResult.Empty
        }

        return try {
            val tokens = tokenize(trimmed)
            if (tokens.isEmpty()) return CalculationResult.Empty
            val value = evaluateTokens(tokens)
            val absVal = value.abs()
            if (absVal > maxMagnitude) {
                CalculationResult.Error(CalcErrorType.OVERFLOW)
            } else {
                val cleaned = cleanBigDecimal(value)
                CalculationResult.Success(
                    raw = cleaned.toPlainString(),
                    formatted = formatBigDecimal(cleaned)
                )
            }
        } catch (_: ArithmeticException) {
            CalculationResult.Error(CalcErrorType.DIVIDE_BY_ZERO)
        } catch (_: IllegalArgumentException) {
            CalculationResult.Error(CalcErrorType.INVALID_EXPRESSION)
        }
    }

    fun formatExpressionForDisplay(expr: String): String {
        if (expr.isEmpty()) return ""
        val sb = StringBuilder()
        var i = 0
        while (i < expr.length) {
            val ch = expr[i]
            if (ch.isDigit() || ch == '.') {
                val start = i
                while (i < expr.length && (expr[i].isDigit() || expr[i] == '.')) {
                    i++
                }
                sb.append(formatNumberToken(expr.substring(start, i)))
            } else {
                sb.append(ch)
                i++
            }
        }
        return sb.toString()
    }

    fun formatDisplayString(raw: String): String {
        return try {
            val bd = BigDecimal(raw.replace('−', '-').replace(",", ""))
            formatBigDecimal(cleanBigDecimal(bd))
        } catch (_: NumberFormatException) {
            raw
        }
    }

    private fun formatNumberToken(token: String): String {
        val dotIndex = token.indexOf('.')
        val intPart = if (dotIndex >= 0) token.substring(0, dotIndex) else token
        val fracPart = if (dotIndex >= 0) token.substring(dotIndex) else ""
        if (intPart.length <= 3) return intPart + fracPart
        val grouped = StringBuilder()
        var count = 0
        for (j in intPart.length - 1 downTo 0) {
            if (count > 0 && count % 3 == 0) grouped.append(',')
            grouped.append(intPart[j])
            count++
        }
        return grouped.reverse().toString() + fracPart
    }

    private fun cleanBigDecimal(value: BigDecimal): BigDecimal {
        if (value.compareTo(BigDecimal.ZERO) == 0) return BigDecimal.ZERO
        val rounded = value.setScale(12, RoundingMode.HALF_UP).stripTrailingZeros()
        return if (rounded.compareTo(BigDecimal.ZERO) == 0) BigDecimal.ZERO else rounded
    }

    private fun formatBigDecimal(value: BigDecimal): String {
        if (value.compareTo(BigDecimal.ZERO) == 0) return "0"
        val abs = value.abs()
        val isNegative = value.signum() < 0
        val prefix = if (isNegative) "−" else ""
        if (abs >= BigDecimal("1E12") || (abs > BigDecimal.ZERO && abs < minSubnormal)) {
            return prefix + scientificFormat.format(abs)
                .replace("E-", "E−")
        }
        val plain = abs.toPlainString()
        return prefix + formatNumberToken(plain)
    }

    private fun currentNumberSegment(expr: String): String {
        var i = expr.length - 1
        while (i >= 0 && (expr[i].isDigit() || expr[i] == '.')) {
            i--
        }
        val start = if (i >= 0 && expr[i] == '−' && (i == 0 || isOperator(expr[i - 1]))) i else i + 1
        return expr.substring(start)
    }

    private fun normalizeOp(op: Char): Char = when (op) {
        '-' -> '−'
        '*' -> '×'
        '/' -> '÷'
        else -> op
    }

    private sealed interface Token {
        data class Number(val value: BigDecimal, val isPercent: Boolean) : Token
        data class Op(val symbol: Char) : Token
    }

    private fun tokenize(expr: String): List<Token> {
        val tokens = mutableListOf<Token>()
        var i = 0
        while (i < expr.length) {
            val ch = expr[i]
            val expectsUnaryMinus = ch == '−' && (tokens.isEmpty() || tokens.last() is Token.Op)
            if (expectsUnaryMinus || ch.isDigit() || ch == '.') {
                val start = i
                if (expectsUnaryMinus) i++
                var hasDigit = false
                var hasDot = false
                while (i < expr.length && (expr[i].isDigit() || expr[i] == '.')) {
                    if (expr[i] == '.') {
                        if (hasDot) throw IllegalArgumentException("Multiple decimals")
                        hasDot = true
                    } else {
                        hasDigit = true
                    }
                    i++
                }
                if (!hasDigit) throw IllegalArgumentException("Missing digits")
                var isPercent = false
                if (i < expr.length && expr[i] == '%') {
                    isPercent = true
                    i++
                }
                val numText = expr.substring(start, if (isPercent) i - 1 else i).replace('−', '-')
                tokens.add(Token.Number(BigDecimal(numText, mathContext), isPercent))
            } else if (isOperator(ch)) {
                tokens.add(Token.Op(ch))
                i++
            } else {
                throw IllegalArgumentException("Unexpected symbol: $ch")
            }
        }
        return tokens
    }

    private fun evaluateTokens(tokens: List<Token>): BigDecimal {
        val parser = ExpressionParser(tokens)
        val result = parser.parseAddSub()
        if (parser.hasMore()) throw IllegalArgumentException("Trailing tokens")
        return result
    }

    private class ExpressionParser(private val tokens: List<Token>) {
        private var index = 0

        fun hasMore(): Boolean = index < tokens.size

        fun parseAddSub(): BigDecimal {
            var left = parseMulDiv()
            while (hasMore()) {
                val token = tokens[index]
                if (token is Token.Op && (token.symbol == '+' || token.symbol == '−')) {
                    index++
                    val nextToken = tokens.getOrNull(index)
                    // Smart calculator percentage for + / − (e.g., 200 + 10% = 220)
                    val right = if (nextToken is Token.Number && nextToken.isPercent &&
                        !isFollowedByHighPrecedence(index + 1)
                    ) {
                        index++
                        left.multiply(nextToken.value, mathContext)
                            .divide(BigDecimal(100), mathContext)
                    } else {
                        parseMulDiv()
                    }
                    left = if (token.symbol == '+') {
                        left.add(right, mathContext)
                    } else {
                        left.subtract(right, mathContext)
                    }
                } else {
                    break
                }
            }
            return left
        }

        private fun isFollowedByHighPrecedence(pos: Int): Boolean {
            val next = tokens.getOrNull(pos)
            return next is Token.Op && (next.symbol == '×' || next.symbol == '÷')
        }

        private fun parseMulDiv(): BigDecimal {
            var left = parsePrimary()
            while (hasMore()) {
                val token = tokens[index]
                if (token is Token.Op && (token.symbol == '×' || token.symbol == '÷')) {
                    index++
                    val right = parsePrimary()
                    left = if (token.symbol == '×') {
                        left.multiply(right, mathContext)
                    } else {
                        if (right.compareTo(BigDecimal.ZERO) == 0) {
                            throw ArithmeticException("Division by zero")
                        }
                        left.divide(right, mathContext)
                    }
                } else {
                    break
                }
            }
            return left
        }

        private fun parsePrimary(): BigDecimal {
            if (!hasMore()) throw IllegalArgumentException("Unexpected end")
            val token = tokens[index++]
            if (token is Token.Number) {
                return if (token.isPercent) {
                    token.value.divide(BigDecimal(100), mathContext)
                } else {
                    token.value
                }
            }
            throw IllegalArgumentException("Expected number")
        }
    }
}
