package x9.phantom

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import x9.phantom.domain.CalcErrorType
import x9.phantom.domain.CalculationResult
import x9.phantom.domain.CalculatorEngine

class CalculatorEngineTest {

    @Test
    fun `respects operator precedence`() {
        val result = CalculatorEngine.evaluate("2+3×4")
        assertTrue(result is CalculationResult.Success)
        assertEquals("14", (result as CalculationResult.Success).formatted)
    }

    @Test
    fun `handles decimal precision accurately`() {
        val result = CalculatorEngine.evaluate("0.1+0.2")
        assertTrue(result is CalculationResult.Success)
        assertEquals("0.3", (result as CalculationResult.Success).formatted)
    }

    @Test
    fun `handles division by zero error`() {
        val result = CalculatorEngine.evaluate("12÷0")
        assertTrue(result is CalculationResult.Error)
        assertEquals(CalcErrorType.DIVIDE_BY_ZERO, (result as CalculationResult.Error).type)
    }

    @Test
    fun `handles smart percentage addition and multiplication`() {
        val addPct = CalculatorEngine.evaluate("200+10%")
        assertEquals("220", (addPct as CalculationResult.Success).formatted)

        val subPct = CalculatorEngine.evaluate("100−25%")
        assertEquals("75", (subPct as CalculationResult.Success).formatted)

        val mulPct = CalculatorEngine.evaluate("200×10%")
        assertEquals("20", (mulPct as CalculationResult.Success).formatted)

        val standalonePct = CalculatorEngine.evaluate("50%")
        assertEquals("0.5", (standalonePct as CalculationResult.Success).formatted)
    }

    @Test
    fun `handles negative numbers and sign toggle`() {
        val unaryEval = CalculatorEngine.evaluate("−5×−3")
        assertEquals("15", (unaryEval as CalculationResult.Success).formatted)

        assertEquals("−42", CalculatorEngine.toggleSign("42"))
        assertEquals("42", CalculatorEngine.toggleSign("−42"))
        assertEquals("10−5", CalculatorEngine.toggleSign("10+5"))
        assertEquals("10+5", CalculatorEngine.toggleSign("10−5"))
    }

    @Test
    fun `prevents duplicate decimals and formats thousands`() {
        val withDot = CalculatorEngine.appendDecimal("12.3", justEvaluated = false)
        assertEquals("12.3", withDot)
        assertEquals("1,234,567.89", CalculatorEngine.formatExpressionForDisplay("1234567.89"))
    }

    @Test
    fun `handles live preview while trailing operator present`() {
        val preview = CalculatorEngine.evaluate("20+30+", forLivePreview = true)
        assertTrue(preview is CalculationResult.Success)
        assertEquals("50", (preview as CalculationResult.Success).formatted)
    }
}
