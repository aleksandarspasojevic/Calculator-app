package com.example

import com.example.domain.CalculationError
import com.example.domain.CalculatorEngine
import com.example.domain.EvaluationResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatorEngineTest {

    @Test
    fun `exact decimal addition avoids floating point drift`() {
        val result = CalculatorEngine.evaluate("0.1+0.2")
        assertEquals(EvaluationResult.Success("0.3", 0.3), result)
    }

    @Test
    fun `respects operator precedence and parentheses`() {
        val result = CalculatorEngine.evaluate("2+3×(4+5)−6÷2")
        assertTrue(result is EvaluationResult.Success)
        assertEquals("26", (result as EvaluationResult.Success).formatted)
    }

    @Test
    fun `handles implicit multiplication`() {
        val result = CalculatorEngine.evaluate("2(3+4)")
        assertTrue(result is EvaluationResult.Success)
        assertEquals("14", (result as EvaluationResult.Success).formatted)
    }

    @Test
    fun `handles percentage and factorial`() {
        val pct = CalculatorEngine.evaluate("200×15%")
        assertTrue(pct is EvaluationResult.Success)
        assertEquals("30", (pct as EvaluationResult.Success).formatted)

        val fact = CalculatorEngine.evaluate("5!")
        assertTrue(fact is EvaluationResult.Success)
        assertEquals("120", (fact as EvaluationResult.Success).formatted)
    }

    @Test
    fun `handles trigonometric functions in degrees and radians`() {
        val sinDeg = CalculatorEngine.evaluate("sin(30)", isDegreeMode = true)
        assertTrue(sinDeg is EvaluationResult.Success)
        assertEquals("0.5", (sinDeg as EvaluationResult.Success).formatted)

        val cosRad = CalculatorEngine.evaluate("cos(π)", isDegreeMode = false)
        assertTrue(cosRad is EvaluationResult.Success)
        assertEquals("-1", (cosRad as EvaluationResult.Success).formatted)
    }

    @Test
    fun `returns divide by zero error`() {
        val result = CalculatorEngine.evaluate("8÷0")
        assertEquals(EvaluationResult.Error(CalculationError.DIVIDE_BY_ZERO), result)
    }

    @Test
    fun `returns domain error for negative square root`() {
        val result = CalculatorEngine.evaluate("√(−9)")
        assertEquals(EvaluationResult.Error(CalculationError.DOMAIN_ERROR), result)
    }
}
