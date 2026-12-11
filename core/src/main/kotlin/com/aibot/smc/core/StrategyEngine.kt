package com.aibot.smc.core

import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.max

data class StrategyRules(
    val pivotLength: Int = 5,
    val fastEma: Int = 50,
    val macroEma: Int = 200,
    val atrLength: Int = 14,
    val sweepLookback: Int = 7,
    val fvgLookback: Int = 15,
    val longRsi2Max: Double = 10.0,
    val shortPriorRsi5Min: Double = 75.0,
    val maxIbs: Double = 0.30,
    val stopAtr: Double = 3.5,
    val targetAtr: Double = 2.0,
    val timeStopBars: Int = 16,
)

data class SignalInput(
    val close: Double,
    val open: Double,
    val ema50: Double,
    val ema200: Double,
    val atr: Double,
    val rsi2: Double,
    val priorRsi5: Double,
    val ibs: Double,
    val sweptLow: Boolean,
    val sweptHigh: Boolean,
    val bullishFvgReclaim: Boolean,
    val bearishFvgReclaim: Boolean,
    val inSession: Boolean = true,
    val vixAllowed: Boolean = true,
    val dailyBullAligned: Boolean = true,
    val dailyBearAligned: Boolean = true,
)

enum class SignalSide { LONG, SHORT, NONE }

data class SignalEvaluation(val side: SignalSide, val setup: String, val reasons: List<String>)

fun evaluateSignal(input: SignalInput, rules: StrategyRules = StrategyRules()): SignalEvaluation {
    val reasons = mutableListOf<String>()
    val values = listOf(
        input.close,
        input.open,
        input.ema50,
        input.ema200,
        input.atr,
        input.rsi2,
        input.priorRsi5,
        input.ibs,
    )
    if (values.any { !it.isFinite() } || input.atr <= 0.0 || input.close <= 0.0) {
        return SignalEvaluation(SignalSide.NONE, "NOT READY", listOf("ATR and price must be positive"))
    }
    if (!input.inSession) reasons += "Outside configured entry session"
    if (!input.vixAllowed) reasons += "VIX guard is blocking entries"

    val bullTrigger = input.sweptLow || input.bullishFvgReclaim
    val bearTrigger = input.sweptHigh || input.bearishFvgReclaim
    val longReady = input.inSession && input.vixAllowed && input.dailyBullAligned &&
        input.close > input.ema200 && bullTrigger &&
        input.rsi2 <= rules.longRsi2Max && input.ibs <= rules.maxIbs
    val shortReady = input.inSession && input.vixAllowed && input.dailyBearAligned &&
        input.close < input.ema200 && input.ema50 < input.ema200 &&
        bearTrigger && input.close < input.open && input.ibs <= rules.maxIbs &&
        input.priorRsi5 >= rules.shortPriorRsi5Min

    return when {
        longReady -> SignalEvaluation(
            SignalSide.LONG,
            setupName(input.sweptLow, input.bullishFvgReclaim),
            reasons,
        )
        shortReady -> SignalEvaluation(
            SignalSide.SHORT,
            setupName(input.sweptHigh, input.bearishFvgReclaim),
            reasons,
        )
        else -> SignalEvaluation(
            SignalSide.NONE,
            "NO SIGNAL",
            reasons + "Required SMC structure and confirmation filters are not all met",
        )
    }
}

private fun setupName(swept: Boolean, fvg: Boolean): String = when {
    swept && fvg -> "SWEEP + FVG"
    swept -> "LIQUIDITY SWEEP"
    else -> "FVG RECLAIM"
}

fun calculatePositionSize(
    equity: Double,
    riskPercent: Double,
    entry: Double,
    stop: Double,
    pointValue: Double = 1.0,
): Long {
    val values = listOf(equity, riskPercent, entry, stop, pointValue)
    if (values.any { !it.isFinite() } ||
        equity <= 0 || riskPercent <= 0 || entry <= 0 || stop <= 0 || pointValue <= 0
    ) return 0
    val riskPerUnit = abs(entry - stop) * max(pointValue, 1.0)
    if (riskPerUnit <= 0) return 0
    val allowedRisk = equity * riskPercent / 100.0
    return floor(allowedRisk / riskPerUnit).toLong().coerceAtLeast(1L)
}

fun canRoutePaperOrder(
    killSwitchActive: Boolean,
    validationGatesPassed: Boolean,
    dailyLossPercent: Double,
    dailyLossLimitPercent: Double,
    openPositions: Int,
    positionLimit: Int,
): Boolean = !killSwitchActive &&
    validationGatesPassed &&
    dailyLossPercent < dailyLossLimitPercent &&
    openPositions < positionLimit

enum class OrderStage(val label: String) {
    BUILT("BUILT"),
    ROUTED("ROUTED"),
    SANDBOX("SANDBOX"),
    FILLED("FILLED"),
    JOURNALED("JOURNALED"),
}

data class PaperOrder(
    val id: String,
    val symbol: String,
    val side: SignalSide,
    val entry: Double,
    val stop: Double,
    val target: Double,
    val quantity: Long,
    val stage: OrderStage,
)
