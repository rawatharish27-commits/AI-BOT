package com.aibot.smc

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.aibot.smc.core.OrderStage
import com.aibot.smc.core.PaperOrder
import com.aibot.smc.core.SignalInput
import com.aibot.smc.core.SignalSide
import com.aibot.smc.core.StrategyRules
import com.aibot.smc.core.calculatePositionSize
import com.aibot.smc.core.canRoutePaperOrder
import com.aibot.smc.core.evaluateSignal

class TradingViewModel : ViewModel() {
    var selectedTab by mutableStateOf(AppTab.OVERVIEW)
    var selectedMarket by mutableStateOf("NIFTY 50")
    var selectedTimeframe by mutableStateOf("1D")
    var killSwitchActive by mutableStateOf(false)
    val validationGates = mutableStateListOf<Boolean>().apply {
        repeat(12) { add(true) }
    }
    val paperOrders = mutableStateListOf<PaperOrder>()
    var notice by mutableStateOf<String?>(null)

    val rules = StrategyRules()
    val sampleSignal = SignalInput(
        close = 23_450.0,
        open = 23_500.0,
        ema50 = 23_300.0,
        ema200 = 22_900.0,
        atr = 120.0,
        rsi2 = 8.0,
        priorRsi5 = 78.0,
        ibs = 0.21,
        sweptLow = true,
        sweptHigh = false,
        bullishFvgReclaim = true,
        bearishFvgReclaim = false,
    )

    fun buildPaperOrder() {
        val evaluation = evaluateSignal(sampleSignal, rules)
        if (evaluation.side == SignalSide.NONE) {
            notice = "No qualifying setup; paper order not built."
            return
        }
        val entry = sampleSignal.close
        val stopDistance = sampleSignal.atr * rules.stopAtr
        val stop = if (evaluation.side == SignalSide.LONG) entry - stopDistance else entry + stopDistance
        val target = if (evaluation.side == SignalSide.LONG) {
            entry + sampleSignal.atr * rules.targetAtr
        } else {
            entry - sampleSignal.atr * rules.targetAtr
        }
        val allowed = canRoutePaperOrder(
            killSwitchActive = killSwitchActive,
            validationGatesPassed = validationGates.all { it },
            dailyLossPercent = 0.0,
            dailyLossLimitPercent = 3.0,
            openPositions = paperOrders.count { it.stage != OrderStage.JOURNALED },
            positionLimit = 3,
        )
        if (!allowed) {
            notice = "Blocked by kill switch, validation, daily loss, or position limit."
            return
        }
        paperOrders.add(
            0,
            PaperOrder(
                id = "P-${paperOrders.size + 2401}",
                symbol = selectedMarket,
                side = evaluation.side,
                entry = entry,
                stop = stop,
                target = target,
                quantity = calculatePositionSize(1_000_000.0, 1.0, entry, stop),
                stage = OrderStage.BUILT,
            ),
        )
        notice = "Paper order built from the sample $selectedMarket setup."
    }

    fun advancePaperOrder() {
        if (killSwitchActive) {
            notice = "Kill switch is armed; paper routing is paused."
            return
        }
        if (validationGates.any { !it }) {
            notice = "Validation gate failed; paper routing is paused."
            return
        }
        val order = paperOrders.firstOrNull { it.stage != OrderStage.JOURNALED }
        if (order == null) {
            notice = "Build a paper order first."
            return
        }
        val next = OrderStage.entries[order.stage.ordinal + 1]
        val index = paperOrders.indexOf(order)
        paperOrders[index] = order.copy(stage = next)
        notice = "Paper order ${order.id} advanced to ${next.label.lowercase()}."
    }
}

enum class AppTab(val label: String, val icon: String) {
    OVERVIEW("Overview", "⌂"),
    RESEARCH("Research", "◎"),
    STRATEGY("Strategy", "▤"),
    VALIDATION("Validate", "✓"),
    RISK("Risk", "◇"),
    PAPER("Paper", "⇄"),
    HEALTH("Health", "⌁"),
}
