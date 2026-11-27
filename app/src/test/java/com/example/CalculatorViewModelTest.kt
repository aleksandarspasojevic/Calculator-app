package com.example

import com.example.domain.CalculationError
import com.example.ui.CalculatorViewModel
import com.example.ui.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatorViewModelTest {

    @Test
    fun `entering expression computes live preview and equals records history`() {
        val vm = CalculatorViewModel()
        vm.onDigit("7")
        vm.onOperator("+")
        vm.onDigit("5")

        assertEquals("7+5", vm.uiState.value.expression)
        assertEquals("12", vm.uiState.value.livePreview)

        vm.onEquals()

        assertEquals("12", vm.uiState.value.expression)
        assertEquals("", vm.uiState.value.livePreview)
        assertTrue(vm.uiState.value.justEvaluated)
        assertEquals(1, vm.uiState.value.history.size)
        assertEquals("7+5", vm.uiState.value.history.first().expression)
        assertEquals("12", vm.uiState.value.history.first().result)
    }

    @Test
    fun `prevents multiple decimals in same number and supports operator replacement`() {
        val vm = CalculatorViewModel()
        vm.onDigit("3")
        vm.onDecimal()
        vm.onDigit("5")
        vm.onDecimal() // ignored
        vm.onOperator("+")
        vm.onOperator("×") // replaces +
        vm.onDigit("2")

        assertEquals("3.5×2", vm.uiState.value.expression)
        assertEquals("7", vm.uiState.value.livePreview)
    }

    @Test
    fun `backspace removes function token as a whole unit`() {
        val vm = CalculatorViewModel()
        vm.onDigit("2")
        vm.onFunction("sin(")
        assertEquals("2sin(", vm.uiState.value.expression)

        vm.onBackspace()
        assertEquals("2", vm.uiState.value.expression)
    }

    @Test
    fun `scientific mode, angle unit, and divide by zero error behave cleanly`() {
        val vm = CalculatorViewModel()
        vm.onToggleScientific()
        assertTrue(vm.uiState.value.isScientificExpanded)

        vm.onFunction("sin(")
        vm.onDigit("3")
        vm.onDigit("0")
        vm.onCloseParenthesis()
        assertEquals("0.5", vm.uiState.value.livePreview)

        vm.onToggleAngleUnit()
        assertFalse(vm.uiState.value.isDegreeMode)

        vm.onClearAll()
        vm.onDigit("9")
        vm.onOperator("÷")
        vm.onDigit("0")
        vm.onEquals()
        assertEquals(CalculationError.DIVIDE_BY_ZERO, vm.uiState.value.error)
    }

    @Test
    fun `cycles through theme modes`() {
        val vm = CalculatorViewModel()
        assertEquals(ThemeMode.SYSTEM, vm.uiState.value.themeMode)
        vm.onCycleTheme()
        assertEquals(ThemeMode.DARK, vm.uiState.value.themeMode)
        vm.onCycleTheme()
        assertEquals(ThemeMode.LIGHT, vm.uiState.value.themeMode)
        vm.onCycleTheme()
        assertEquals(ThemeMode.SYSTEM, vm.uiState.value.themeMode)
    }
}
