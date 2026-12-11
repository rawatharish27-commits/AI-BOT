package com.aibot.smc.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StrategyEngineTest {
    private fun validLong() = SignalInput(
        close = 101.0,
        open = 102.0,
        ema50 = 99.0,
        ema200 = 95.0,
        atr = 2.0,
        rsi2 = 8.0,
        priorRsi5 = 78.0,
        ibs = 0.2,
        sweptLow = true,
        sweptHigh = false,
        bullishFvgReclaim = true,
        bearishFvgReclaim = false,
    )

    @Test
    fun longRequiresTrendTriggerAndExhaustionFilters() {
        assertEquals(SignalSide.LONG, evaluateSignal(validLong()).side)
        assertEquals(SignalSide.NONE, evaluateSignal(validLong().copy(vixAllowed = false)).side)
        assertEquals(SignalSide.NONE, evaluateSignal(validLong().copy(rsi2 = 11.0)).side)
        assertEquals(
            SignalSide.NONE,
            evaluateSignal(validLong().copy(sweptLow = false, bullishFvgReclaim = false)).side,
        )
    }

    @Test
    fun shortRequiresBearTrendSweepAndPriorOverboughtRsi() {
        val short = validLong().copy(
            close = 90.0,
            open = 92.0,
            ema50 = 95.0,
            ema200 = 100.0,
            rsi2 = 30.0,
            priorRsi5 = 80.0,
            sweptLow = false,
            sweptHigh = true,
            bullishFvgReclaim = false,
            bearishFvgReclaim = true,
        )
        assertEquals(SignalSide.SHORT, evaluateSignal(short).side)
        assertEquals(SignalSide.NONE, evaluateSignal(short.copy(priorRsi5 = 74.0)).side)
    }

    @Test
    fun positionSizeRespectsRiskAndRejectsInvalidInputs() {
        assertEquals(1_000L, calculatePositionSize(1_000_000.0, 1.0, 100.0, 90.0))
        assertEquals(0L, calculatePositionSize(1_000_000.0, 1.0, 100.0, 100.0))
        assertEquals(0L, calculatePositionSize(0.0, 1.0, 100.0, 90.0))
        assertEquals(0L, calculatePositionSize(Double.NaN, 1.0, 100.0, 90.0))
    }

    @Test
    fun paperRoutingRequiresEveryGuard() {
        fun allowed(
            killSwitch: Boolean = false,
            gatesPassed: Boolean = true,
            loss: Double = 0.0,
            positions: Int = 0,
        ) = canRoutePaperOrder(killSwitch, gatesPassed, loss, 3.0, positions, 3)

        assertTrue(allowed())
        assertFalse(allowed(killSwitch = true))
        assertFalse(allowed(gatesPassed = false))
        assertFalse(allowed(loss = 3.0))
        assertFalse(allowed(positions = 3))
    }
}
