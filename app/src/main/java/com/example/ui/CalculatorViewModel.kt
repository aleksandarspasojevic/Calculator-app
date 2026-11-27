package com.example.ui

import androidx.lifecycle.ViewModel
import com.example.domain.CalculationError
import com.example.domain.CalculatorEngine
import com.example.domain.EvaluationResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class CalculatorViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    private var nextHistoryId = 1L

    private val binaryOperators = setOf('+', '−', '-', '×', '*', '÷', '/', '^')
    private val functionTokens = listOf(
        "sin⁻¹(",
        "cos⁻¹(",
        "tan⁻¹(",
        "sin(",
        "cos(",
        "tan(",
        "sqrt(",
        "log(",
        "ln("
    )

    fun onDigit(digit: String) {
        updateExpression { state ->
            val base = if (state.justEvaluated || state.error != null) "" else state.expression
            // Prevent redundant leading zeros like "00" at start of number
            val lastTokenChar = base.lastOrNull()
            if (digit == "0" && base == "0") {
                return@updateExpression state.copy(expression = "0", justEvaluated = false, error = null)
            }
            val nextExpr = if (base == "0") digit else base + digit
            state.copy(expression = nextExpr, justEvaluated = false, error = null)
        }
    }

    fun onDecimal() {
        updateExpression { state ->
            val base = if (state.justEvaluated || state.error != null) "" else state.expression
            val trailingSegment = extractTrailingNumber(base)
            if (trailingSegment.contains('.')) {
                return@updateExpression state
            }
            val needsZeroPrefix = base.isEmpty() ||
                base.last() in binaryOperators ||
                base.last() == '(' ||
                base.last() == '√' ||
                base.last() == ')' ||
                base.last() == '%' ||
                base.last() == '!' ||
                base.last() == 'π' ||
                base.last() == 'e'
            val addition = if (needsZeroPrefix) "0." else "."
            state.copy(expression = base + addition, justEvaluated = false, error = null)
        }
    }

    fun onOperator(operatorSymbol: String) {
        updateExpression { state ->
            if (state.error != null) {
                return@updateExpression state
            }
            val expr = state.expression
            if (expr.isEmpty()) {
                return@updateExpression if (operatorSymbol == "−") {
                    state.copy(expression = "−", justEvaluated = false, error = null)
                } else {
                    state
                }
            }

            val last = expr.last()
            val nextExpr = when {
                last == '(' && operatorSymbol == "−" -> expr + "−"
                last == '(' -> expr
                last == '−' && expr.length == 1 -> if (operatorSymbol == "−") expr else ""
                last == '−' && expr.length >= 2 && (expr[expr.length - 2] in binaryOperators || expr[expr.length - 2] == '(') -> {
                    if (operatorSymbol == "−") expr else expr.dropLast(1)
                }
                last in binaryOperators -> {
                    if (operatorSymbol == "−" && (last == '×' || last == '÷' || last == '^')) {
                        expr + "−"
                    } else {
                        expr.dropLast(1) + operatorSymbol
                    }
                }
                else -> expr + operatorSymbol
            }
            state.copy(expression = nextExpr, justEvaluated = false, error = null)
        }
    }

    fun onParenthesisSmart() {
        updateExpression { state ->
            val base = if (state.justEvaluated || state.error != null) "" else state.expression
            val openCount = base.count { it == '(' }
            val closeCount = base.count { it == ')' }
            val last = base.lastOrNull()
            val canClose = openCount > closeCount && last != null && (
                last.isDigit() || last == ')' || last == '%' || last == '!' || last == 'π' || last == 'e'
                )
            val token = if (canClose) ")" else "("
            state.copy(expression = base + token, justEvaluated = false, error = null)
        }
    }

    fun onOpenParenthesis() {
        updateExpression { state ->
            val base = if (state.justEvaluated || state.error != null) "" else state.expression
            state.copy(expression = "$base(", justEvaluated = false, error = null)
        }
    }

    fun onCloseParenthesis() {
        updateExpression { state ->
            if (state.error != null) return@updateExpression state
            val base = state.expression
            val openCount = base.count { it == '(' }
            val closeCount = base.count { it == ')' }
            val last = base.lastOrNull()
            val canClose = openCount > closeCount && last != null && last != '(' && last !in binaryOperators
            if (canClose) {
                state.copy(expression = "$base)", justEvaluated = false, error = null)
            } else {
                state
            }
        }
    }

    fun onFunction(funcToken: String) {
        updateExpression { state ->
            val base = if (state.justEvaluated || state.error != null) "" else state.expression
            state.copy(expression = base + funcToken, justEvaluated = false, error = null)
        }
    }

    fun onConstant(symbol: String) {
        updateExpression { state ->
            val base = if (state.justEvaluated || state.error != null) "" else state.expression
            state.copy(expression = base + symbol, justEvaluated = false, error = null)
        }
    }

    fun onPercent() {
        updateExpression { state ->
            if (state.error != null || state.expression.isEmpty()) return@updateExpression state
            val last = state.expression.last()
            if (last.isDigit() || last == ')' || last == 'π' || last == 'e') {
                state.copy(expression = state.expression + "%", justEvaluated = false, error = null)
            } else {
                state
            }
        }
    }

    fun onPostfixOperator(symbol: String) {
        updateExpression { state ->
            if (state.error != null || state.expression.isEmpty()) return@updateExpression state
            val last = state.expression.last()
            if (last.isDigit() || last == ')' || last == 'π' || last == 'e' || last == '%') {
                state.copy(expression = state.expression + symbol, justEvaluated = false, error = null)
            } else {
                state
            }
        }
    }

    fun onReciprocal() {
        updateExpression { state ->
            val base = if (state.error != null) "" else state.expression
            if (base.isEmpty()) {
                state.copy(expression = "1÷", justEvaluated = false, error = null)
            } else if (state.justEvaluated || base.all { it.isDigit() || it == '.' }) {
                state.copy(expression = "1÷($base)", justEvaluated = false, error = null)
            } else {
                state.copy(expression = "$base×1÷", justEvaluated = false, error = null)
            }
        }
    }

    fun onToggleSign() {
        updateExpression { state ->
            if (state.error != null) return@updateExpression state
            val expr = state.expression
            if (expr.isEmpty()) {
                return@updateExpression state.copy(expression = "−", justEvaluated = false)
            }
            // If expression is a plain negative or positive number, flip directly
            if (expr.startsWith("−") && expr.drop(1).all { it.isDigit() || it == '.' }) {
                return@updateExpression state.copy(expression = expr.drop(1), justEvaluated = false)
            }
            if (expr.startsWith("-") && expr.drop(1).all { it.isDigit() || it == '.' }) {
                return@updateExpression state.copy(expression = expr.drop(1), justEvaluated = false)
            }
            if (expr.all { it.isDigit() || it == '.' }) {
                return@updateExpression state.copy(expression = "−$expr", justEvaluated = false)
            }

            // Check if trailing token is wrapped in (−...)
            val wrappedNegRegex = Regex("""\(−([0-9.]+)\)$""")
            val wrappedMatch = wrappedNegRegex.find(expr)
            if (wrappedMatch != null) {
                val numberPart = wrappedMatch.groupValues[1]
                val next = expr.substring(0, wrappedMatch.range.first) + numberPart
                return@updateExpression state.copy(expression = next, justEvaluated = false)
            }

            val trailingNumber = extractTrailingNumber(expr)
            if (trailingNumber.isNotEmpty()) {
                val prefix = expr.dropLast(trailingNumber.length)
                val next = "$prefix(−$trailingNumber)"
                return@updateExpression state.copy(expression = next, justEvaluated = false)
            }

            state
        }
    }

    fun onBackspace() {
        updateExpression { state ->
            if (state.error != null) {
                return@updateExpression state.copy(expression = "", livePreview = "", error = null, justEvaluated = false)
            }
            val expr = state.expression
            if (expr.isEmpty()) return@updateExpression state

            val matchedFunc = functionTokens.firstOrNull { expr.endsWith(it) }
            val nextExpr = if (matchedFunc != null) {
                expr.dropLast(matchedFunc.length)
            } else {
                expr.dropLast(1)
            }
            state.copy(expression = nextExpr, justEvaluated = false, error = null)
        }
    }

    fun onClearAll() {
        _uiState.update { state ->
            state.copy(
                expression = "",
                livePreview = "",
                error = null,
                justEvaluated = false
            )
        }
    }

    fun onEquals() {
        _uiState.update { state ->
            val expr = state.expression.trim()
            if (expr.isEmpty()) return@update state

            when (val eval = CalculatorEngine.evaluate(expr, state.isDegreeMode, autoCloseParentheses = true)) {
                is EvaluationResult.Empty -> state
                is EvaluationResult.Error -> {
                    state.copy(error = eval.error, livePreview = "", justEvaluated = false)
                }
                is EvaluationResult.Success -> {
                    val balancedExpr = autoCloseForHistory(expr)
                    val shouldRecord = balancedExpr != eval.formatted &&
                        (state.history.firstOrNull()?.expression != balancedExpr ||
                            state.history.firstOrNull()?.result != eval.formatted)
                    val updatedHistory = if (shouldRecord) {
                        listOf(
                            CalculationHistoryItem(
                                id = nextHistoryId++,
                                expression = balancedExpr,
                                result = eval.formatted,
                                isDegreeMode = state.isDegreeMode
                            )
                        ) + state.history.take(99)
                    } else {
                        state.history
                    }
                    state.copy(
                        expression = eval.formatted,
                        livePreview = "",
                        error = null,
                        justEvaluated = true,
                        history = updatedHistory
                    )
                }
            }
        }
    }

    fun onToggleScientific() {
        _uiState.update { it.copy(isScientificExpanded = !it.isScientificExpanded) }
    }

    fun onToggleAngleUnit() {
        updateExpression { state ->
            state.copy(isDegreeMode = !state.isDegreeMode)
        }
    }

    fun onToggleInverse() {
        _uiState.update { it.copy(isInverseMode = !it.isInverseMode) }
    }

    fun onInsertHistoryItem(item: CalculationHistoryItem, useResult: Boolean) {
        updateExpression { state ->
            val valueToInsert = if (useResult) item.result else item.expression
            val nextExpr = if (state.justEvaluated || state.error != null || state.expression.isEmpty()) {
                valueToInsert
            } else {
                state.expression + valueToInsert
            }
            state.copy(expression = nextExpr, justEvaluated = false, error = null)
        }
    }

    fun onClearHistory() {
        _uiState.update { it.copy(history = emptyList()) }
    }

    fun onCycleTheme() {
        _uiState.update { state ->
            val nextTheme = when (state.themeMode) {
                ThemeMode.SYSTEM -> ThemeMode.DARK
                ThemeMode.DARK -> ThemeMode.LIGHT
                ThemeMode.LIGHT -> ThemeMode.SYSTEM
            }
            state.copy(themeMode = nextTheme)
        }
    }

    private fun updateExpression(transform: (CalculatorUiState) -> CalculatorUiState) {
        _uiState.update { current ->
            val updated = transform(current)
            val preview = computeLivePreview(updated.expression, updated.isDegreeMode, updated.justEvaluated, updated.error)
            updated.copy(livePreview = preview)
        }
    }

    private fun computeLivePreview(
        expression: String,
        isDegreeMode: Boolean,
        justEvaluated: Boolean,
        error: CalculationError?
    ): String {
        if (expression.isBlank() || justEvaluated || error != null) return ""
        val hasCalculation = expression.any {
            it in binaryOperators || it == '(' || it == ')' || it == '%' || it == '!' || it == 'π' || it == 'e' || it == '√' || it.isLetter()
        }
        if (!hasCalculation) return ""

        return when (val result = CalculatorEngine.evaluate(expression, isDegreeMode, autoCloseParentheses = true)) {
            is EvaluationResult.Success -> if (result.formatted == expression) "" else result.formatted
            else -> ""
        }
    }

    private fun extractTrailingNumber(expr: String): String {
        var idx = expr.length - 1
        while (idx >= 0 && (expr[idx].isDigit() || expr[idx] == '.')) {
            idx--
        }
        return expr.substring(idx + 1)
    }

    private fun autoCloseForHistory(expr: String): String {
        val openCount = expr.count { it == '(' }
        val closeCount = expr.count { it == ')' }
        return if (openCount > closeCount) {
            expr + ")".repeat(openCount - closeCount)
        } else {
            expr
        }
    }
}
