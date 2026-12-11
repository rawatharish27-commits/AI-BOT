package com.aibot.smc

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aibot.smc.core.OrderStage
import com.aibot.smc.core.SignalSide
import com.aibot.smc.core.evaluateSignal
import java.util.Locale

private val Background = androidx.compose.ui.graphics.Color(0xFF0B0F19)
private val SurfaceColor = androidx.compose.ui.graphics.Color(0xFF121A27)
private val SurfaceRaised = androidx.compose.ui.graphics.Color(0xFF192333)
private val TextPrimary = androidx.compose.ui.graphics.Color(0xFFF3F6FB)
private val TextMuted = androidx.compose.ui.graphics.Color(0xFF91A0B4)
private val Green = androidx.compose.ui.graphics.Color(0xFF00D99A)
private val Amber = androidx.compose.ui.graphics.Color(0xFFFFB84D)
private val Red = androidx.compose.ui.graphics.Color(0xFFFF5C68)
private val Blue = androidx.compose.ui.graphics.Color(0xFF54C7FF)
private val Purple = androidx.compose.ui.graphics.Color(0xFFA992FF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SMCTradingApp() }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun SMCTradingApp(trading: TradingViewModel = viewModel()) {
    var showAssistant by remember { mutableStateOf(false) }
    val palette = darkColorScheme(
        primary = Green,
        secondary = Blue,
        background = Background,
        surface = SurfaceColor,
        onPrimary = Background,
        onBackground = TextPrimary,
        onSurface = TextPrimary,
    )

    MaterialTheme(colorScheme = palette) {
        Scaffold(
            contentWindowInsets = WindowInsets.navigationBars,
            containerColor = Background,
            topBar = {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .background(Background)
                        .statusBarsPadding()
                        .padding(top = 12.dp, bottom = 8.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text(
                                "SMC  /  TRADING DESK",
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                            )
                            Text("NIFTY + BANKNIFTY  ·  Strategy v6", color = TextMuted, fontSize = 11.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            StatusPill("PAPER ONLY", Amber)
                            Spacer(Modifier.width(8.dp))
                            Button(
                                onClick = { showAssistant = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SurfaceRaised,
                                    contentColor = Blue,
                                ),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                                    horizontal = 12.dp,
                                    vertical = 6.dp,
                                ),
                                shape = RoundedCornerShape(10.dp),
                            ) {
                                Text("AI", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(top = 10.dp, start = 12.dp, end = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        AppTab.entries.forEach { tab ->
                            FilterChip(
                                selected = trading.selectedTab == tab,
                                onClick = { trading.selectedTab = tab },
                                label = { Text("${tab.icon}  ${tab.label}", fontSize = 12.sp) },
                                shape = RoundedCornerShape(12.dp),
                            )
                        }
                    }
                }
            },
            floatingActionButton = {},
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                when (trading.selectedTab) {
                    AppTab.OVERVIEW -> OverviewScreen(trading)
                    AppTab.RESEARCH -> ResearchScreen(trading)
                    AppTab.STRATEGY -> StrategyScreen(trading)
                    AppTab.VALIDATION -> ValidationScreen(trading)
                    AppTab.RISK -> RiskScreen(trading)
                    AppTab.PAPER -> PaperScreen(trading)
                    AppTab.HEALTH -> HealthScreen()
                }
                trading.notice?.let { message ->
                    Surface(
                        color = SurfaceRaised,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("●", color = Blue, fontSize = 10.sp)
                            Spacer(Modifier.width(8.dp))
                            Text(message, color = TextMuted, fontSize = 12.sp)
                        }
                    }
                }
                Text(
                    "ILLUSTRATIVE DEMO · NOT LIVE MARKET DATA · NOT FINANCIAL ADVICE",
                    color = TextMuted,
                    fontSize = 9.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                )
            }
        }
        if (showAssistant) {
            ModalBottomSheet(
                onDismissRequest = { showAssistant = false },
                containerColor = SurfaceColor,
            ) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp)
                        .padding(bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text("Strategy assistant", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    StatusPill("OFFLINE RULE EXPLAINER", Blue)
                    Text(
                        "A valid long sample requires price above the macro EMA, a recent sell-side sweep or bullish FVG reclaim, RSI(2) at or below 10, and IBS at or below 0.30. Entries are signaled at bar close and simulated at the next bar open.",
                        color = TextMuted,
                        fontSize = 14.sp,
                    )
                    Text(
                        "Remote Gemini/Firebase analysis is not configured in this build. No chart, account, or trade data is sent anywhere.",
                        color = Amber,
                        fontSize = 12.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun OverviewScreen(trading: TradingViewModel) {
    SectionTitle("System overview", "8 agent groups · 96 illustrative agents")
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        MetricCard("Agent runs", "3,906", "+12.4%", Blue, Modifier.weight(1f))
        MetricCard("Signals checked", "1,284", "21 validated", Green, Modifier.weight(1f))
    }
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        MetricCard("Paper orders", "212", "sandbox only", Amber, Modifier.weight(1f))
        MetricCard("Risk blocks", "14", "all logged", Red, Modifier.weight(1f))
    }
    PanelCard("NIFTY 50 · SAMPLE PRICE SERIES", "DEMO") {
        Row(verticalAlignment = Alignment.Bottom) {
            Text("23,450.00", fontSize = 23.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(8.dp))
            Text("+0.42%  ·  illustrative", color = Green, fontSize = 12.sp)
        }
        Spacer(Modifier.height(10.dp))
        DemoChart(Modifier.fillMaxWidth().height(116.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("EMA 50  23,300", color = Blue, fontSize = 10.sp)
            Text("EMA 200  22,900", color = Amber, fontSize = 10.sp)
            Text("ATR 14  120", color = TextMuted, fontSize = 10.sp)
        }
    }
    PanelCard("96-AGENT NETWORK", "8 × 12") {
        val groups = listOf(
            "Monitoring" to Blue,
            "Market data" to Blue,
            "Research" to Purple,
            "Strategy" to Amber,
            "Backtest" to Amber,
            "Validation" to Green,
            "Risk" to Red,
            "Paper execution" to Green,
        )
        groups.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { (name, color) ->
                    NetworkGroup(name, color, Modifier.weight(1f))
                }
            }
        }
    }
    PanelCard("MORNING ONE-PAGER", "4 / 5 ready") {
        listOf(
            "Services healthy · 12 / 12",
            "Data feeds validated · demo",
            "Risk limits loaded",
            "Paper lane armed",
            "Live approval · not granted",
        ).forEachIndexed { index, item ->
            ChecklistRow(item, index < 4)
        }
    }
    PanelCard("QUICK ACTIONS") {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ActionButton("Review strategy", Blue, Modifier.weight(1f)) {
                trading.selectedTab = AppTab.STRATEGY
            }
            ActionButton("Risk limits", Red, Modifier.weight(1f)) {
                trading.selectedTab = AppTab.RISK
            }
        }
    }
}

@Composable
private fun ResearchScreen(trading: TradingViewModel) {
    SectionTitle("Market & research", "Sample snapshots · no live feed connected")
    Row(
        Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        listOf("NIFTY 50", "BANKNIFTY", "NIFTY FUT", "BANKNIFTY FUT").forEach { market ->
            FilterChip(
                selected = trading.selectedMarket == market,
                onClick = { trading.selectedMarket = market },
                label = { Text(market, fontSize = 11.sp) },
            )
        }
    }
    PanelCard(trading.selectedMarket, "DEMO SNAPSHOT") {
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Column {
                Text(if (trading.selectedMarket.contains("BANK")) "51,820.00" else "23,450.00", fontSize = 25.sp, fontWeight = FontWeight.Bold)
                Text("Reference price · not real-time", color = TextMuted, fontSize = 11.sp)
            }
            StatusPill("SMC READY", Green)
        }
        Spacer(Modifier.height(12.dp))
        DemoChart(Modifier.fillMaxWidth().height(96.dp))
        ChecklistRow("Macro trend above EMA 200", true)
        ChecklistRow("Sweep + FVG context", true)
        ChecklistRow("Session and VIX guards", true)
    }
    PanelCard("RANKED IDEAS", "evidence, not predictions") {
        val ideas = listOf(
            Triple("London open range reclaim", "NIFTY · long bias", 0.86f),
            Triple("NY session trend pullback", "BANKNIFTY · watch", 0.72f),
            Triple("Asia range fade", "NIFTY FUT · queued", 0.61f),
            Triple("Post-news continuation", "BANKNIFTY · needs data", 0.48f),
            Triple("Friday close drift", "NIFTY · risk flag", 0.27f),
        )
        ideas.forEachIndexed { index, (title, detail, score) ->
            Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("#${index + 1}  $title", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text(detail, color = TextMuted, fontSize = 11.sp)
                    }
                    Text("${(score * 100).toInt()}%", color = if (score > .65f) Green else Amber, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(7.dp))
                ProgressLine(score, if (score > .65f) Green else Amber)
            }
            if (index < ideas.lastIndex) HorizontalDivider(color = SurfaceRaised)
        }
        ActionButton("Queue sample in paper lane", Green, Modifier.fillMaxWidth()) {
            trading.buildPaperOrder()
            trading.selectedTab = AppTab.PAPER
        }
    }
}

@Composable
private fun StrategyScreen(trading: TradingViewModel) {
    SectionTitle("Strategy & backtest", "SMC Institutional Sweep + FVG Reclaim v6")
    Row(
        Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        listOf("1D", "1H", "15M", "5M").forEach { timeframe ->
            FilterChip(
                selected = trading.selectedTimeframe == timeframe,
                onClick = { trading.selectedTimeframe = timeframe },
                label = { Text(timeframe) },
            )
        }
    }
    PanelCard("STRATEGY RULES SPEC", "NON-REPAINTING · BAR CLOSE") {
        RuleRow("Structure", "5-bar swing pivots · liquidity sweep")
        RuleRow("FVG", "Reclaim of a recent imbalance · 15 bars")
        RuleRow("Long filter", "Close > EMA 200 · RSI(2) ≤ 10 · IBS ≤ 0.30")
        RuleRow("Short filter", "Close < EMA 50 < EMA 200 · prior RSI(5) ≥ 75")
        RuleRow("Execution", "Signal on close → market entry next bar open")
        RuleRow("Bracket", "Stop 3.5 × ATR · target 2.0 × ATR")
        RuleRow("Position exit", "Reclaim profit exit or 16-bar time stop")
    }
    PanelCard("SAMPLE SETUP", "ILLUSTRATIVE") {
        val signal = evaluateSignal(trading.sampleSignal, trading.rules)
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text("${signal.side} · ${signal.setup}", color = Green, fontWeight = FontWeight.Bold)
                Text("NIFTY 50 · ${trading.selectedTimeframe}", color = TextMuted, fontSize = 11.sp)
            }
            StatusPill("FILTERS PASS", Green)
        }
        Spacer(Modifier.height(10.dp))
        RuleRow("Entry reference", "23,450.00")
        RuleRow("Stop loss", "23,030.00  (−3.5 ATR)")
        RuleRow("Take profit", "23,690.00  (+2.0 ATR)")
        Text("The values above are fabricated UI samples, not current prices or a recommendation.", color = Amber, fontSize = 10.sp)
        ActionButton("Build paper order", Green, Modifier.fillMaxWidth()) {
            trading.buildPaperOrder()
            trading.selectedTab = AppTab.PAPER
        }
    }
    PanelCard("BACKTEST / WALK-FORWARD", "SAMPLE SUMMARY") {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricCard("Trades", "428", "5Y sample", Blue, Modifier.weight(1f))
            MetricCard("Win rate", "58.4%", "illustrative", Green, Modifier.weight(1f))
            MetricCard("Profit factor", "1.42", "net costs", Amber, Modifier.weight(1f))
        }
        Spacer(Modifier.height(10.dp))
        Text("No historical dataset is bundled into this Android build; these are display placeholders.", color = TextMuted, fontSize = 11.sp)
    }
}

@Composable
private fun ValidationScreen(trading: TradingViewModel) {
    SectionTitle("Validation hub", "AI suggests · rules validate")
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        MetricCard("Suggested", "180", "demo", Purple, Modifier.weight(1f))
        MetricCard("Rejected", "159", "code gates", Red, Modifier.weight(1f))
        MetricCard("Validated", "21", "paper eligible", Green, Modifier.weight(1f))
    }
    PanelCard("12 VALIDATION GATES", "${trading.validationGates.count { it }} / 12 passed") {
        val names = listOf(
            "Signal structure check",
            "Market data freshness",
            "Duplicate signal guard",
            "Trading session gate",
            "News window gate",
            "Schema / symbol check",
            "Spread threshold",
            "Price sanity bounds",
            "Conflict resolver",
            "Replay / backtest tester",
            "Explainability reason",
            "Reject logger",
        )
        names.forEachIndexed { index, label ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(label, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    Text(if (trading.validationGates[index]) "Gate passed" else "Paper routing blocked", color = if (trading.validationGates[index]) Green else Red, fontSize = 10.sp)
                }
                Switch(
                    checked = trading.validationGates[index],
                    onCheckedChange = { trading.validationGates[index] = it },
                )
            }
        }
    }
    PanelCard("REJECT LOG") {
        listOf(
            "stale-data · feed timestamp outside limit",
            "session-gate · entry outside configured window",
            "spread-gate · simulated spread exceeded cap",
            "duplicate-guard · repeated setup fingerprint",
        ).forEach { ChecklistRow(it, false) }
    }
}

@Composable
private fun RiskScreen(trading: TradingViewModel) {
    SectionTitle("Risk & limits", "Hard limits are code-enforced")
    PanelCard("EMERGENCY KILL SWITCH") {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(Modifier.weight(1f)) {
                Text(if (trading.killSwitchActive) "ARMED · ROUTING PAUSED" else "DISARMED · PAPER ONLY", color = if (trading.killSwitchActive) Red else Green, fontWeight = FontWeight.Bold)
                Text("Blocks new paper orders and order progression.", color = TextMuted, fontSize = 11.sp)
            }
            Switch(
                checked = trading.killSwitchActive,
                onCheckedChange = { trading.killSwitchActive = it },
            )
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        MetricCard("Daily loss cap", "3.0%", "current 0.0%", Amber, Modifier.weight(1f))
        MetricCard("Open positions", "${trading.paperOrders.count { it.stage != OrderStage.JOURNALED }} / 3", "paper", Blue, Modifier.weight(1f))
    }
    PanelCard("12 HARD LIMITS", "NO AGENT OVERRIDES") {
        val limits = listOf(
            "Risk per trade" to "1.0% equity",
            "Daily loss cap" to "3.0% equity",
            "Open positions" to "max 3",
            "Stop distance" to "3.5 × ATR",
            "Target distance" to "2.0 × ATR",
            "Maximum hold" to "16 bars",
            "Duplicate signal" to "blocked",
            "Session window" to "09:15–14:15 IST (optional)",
            "VIX guard" to "24.0 cap (optional)",
            "Max order size" to "sized by risk",
            "Order direction" to "long / short rule gated",
            "Live broker routing" to "disabled",
        )
        limits.forEach { (title, value) ->
            RuleRow(title, value, if (title == "Live broker routing") Red else TextPrimary)
        }
    }
    PanelCard("RISK LOG") {
        ChecklistRow("14:12  spread-gate · order rejected", false)
        ChecklistRow("13:48  daily-loss check · passed", true)
        ChecklistRow("11:03  position-size · capped to 2 units", true)
    }
}

@Composable
private fun PaperScreen(trading: TradingViewModel) {
    SectionTitle("Paper & live", "Paper first · no broker connection")
    PanelCard("PAPER ORDER LANE", "SANDBOX SIMULATION") {
        val stages = listOf("Build", "Route", "Sandbox", "Fill", "Journal")
        Row(
            Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            stages.forEachIndexed { index, stage ->
                Surface(
                    color = if (index == 0) SurfaceRaised else SurfaceColor,
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Text(
                        "${index + 1}  $stage",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                        color = if (index == 0) Amber else TextMuted,
                        fontSize = 10.sp,
                        maxLines = 1,
                    )
                }
                if (index < stages.lastIndex) Text("›", color = TextMuted)
            }
        }
        Spacer(Modifier.height(12.dp))
        ActionButton("Build sample paper order", Green, Modifier.fillMaxWidth()) {
            trading.buildPaperOrder()
        }
        Spacer(Modifier.height(8.dp))
        ActionButton("Advance order one stage", Blue, Modifier.fillMaxWidth()) {
            trading.advancePaperOrder()
        }
    }
    if (trading.paperOrders.isEmpty()) {
        PanelCard("ORDER BOOK", "EMPTY") {
            Text("No paper orders yet. Build a sample order to see its controlled lifecycle.", color = TextMuted, fontSize = 12.sp)
        }
    } else {
        PanelCard("ORDER BOOK", "${trading.paperOrders.size} simulated") {
            trading.paperOrders.forEach { order ->
                Column(Modifier.fillMaxWidth().padding(vertical = 7.dp)) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("${order.id}  ${order.symbol}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        StatusPill(order.stage.label, if (order.stage == OrderStage.JOURNALED) Green else Amber)
                    }
                    Text("${order.side} ${order.quantity} units · entry ${price(order.entry)}", color = TextMuted, fontSize = 11.sp)
                    Text("SL ${price(order.stop)}  ·  TP ${price(order.target)}", color = TextMuted, fontSize = 10.sp)
                }
                HorizontalDivider(color = SurfaceRaised)
            }
        }
    }
    PanelCard("GO-LIVE APPROVAL", "LOCKED") {
        Text("Live trading is intentionally unavailable. There is no broker adapter, credential storage, or live order route in this prototype.", color = TextMuted, fontSize = 12.sp)
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = {},
            enabled = false,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(disabledContainerColor = SurfaceRaised),
        ) {
            Text("LIVE DISABLED · PAPER MODE ONLY", color = TextMuted)
        }
    }
}

@Composable
private fun HealthScreen() {
    SectionTitle("Watchdog & health", "Monitoring layer · illustrative statuses")
    PanelCard("SERVICE HEALTH", "12 / 12 NOMINAL") {
        val services = listOf(
            "Feed collector" to Green,
            "Candle builder" to Green,
            "Research queue" to Green,
            "Signal validator" to Green,
            "Risk guard" to Green,
            "Paper router" to Amber,
            "Sandbox adapter" to Green,
            "Journal writer" to Green,
            "Drift monitor" to Green,
            "Alert sender" to Green,
            "Error catcher" to Green,
            "Recovery watchdog" to Green,
        )
        services.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { (name, color) ->
                    NetworkGroup(name, color, Modifier.weight(1f))
                }
            }
        }
    }
    PanelCard("DRIFT DETECTION", "INSIDE BAND") {
        DemoChart(Modifier.fillMaxWidth().height(108.dp), color = Purple)
        RuleRow("Paper vs expected", "0.12% gap")
        RuleRow("Latency", "184 ms · sample")
        RuleRow("Error rate", "0.3% · sample")
    }
    PanelCard("WATCHDOG ALERTS") {
        ChecklistRow("Feed retry after market open · recovered", true)
        ChecklistRow("One stale-candle warning · resolved", true)
        ChecklistRow("Live broker heartbeat · not configured", false)
    }
}

@Composable
private fun SectionTitle(title: String, subtitle: String) {
    Column {
        Text(title, fontSize = 21.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        Text(subtitle, fontSize = 11.sp, color = TextMuted)
    }
}

@Composable
private fun PanelCard(
    title: String,
    trailing: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceColor),
        shape = RoundedCornerShape(18.dp),
    ) {
        Column(
            Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(title, color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp, modifier = Modifier.weight(1f))
                trailing?.let { Text(it, color = Blue, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) }
            }
            content()
        }
    }
}

@Composable
private fun MetricCard(
    title: String,
    value: String,
    detail: String,
    tint: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = SurfaceColor),
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(Modifier.padding(12.dp)) {
            Text(title, color = TextMuted, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(5.dp))
            Text(value, color = tint, fontSize = 19.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(detail, color = TextMuted, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun StatusPill(label: String, color: androidx.compose.ui.graphics.Color) {
    Surface(color = color.copy(alpha = 0.12f), shape = RoundedCornerShape(8.dp)) {
        Text(
            label,
            color = color,
            fontSize = 8.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp),
            maxLines = 1,
        )
    }
}

@Composable
private fun NetworkGroup(name: String, color: androidx.compose.ui.graphics.Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = SurfaceRaised,
        shape = RoundedCornerShape(12.dp),
    ) {
        Row(
            Modifier.padding(horizontal = 9.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(7.dp).background(color, CircleShape))
            Spacer(Modifier.width(7.dp))
            Text(name, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.weight(1f))
            Text("12", fontSize = 9.sp, color = TextMuted)
        }
    }
}

@Composable
private fun ChecklistRow(label: String, passed: Boolean) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(if (passed) "✓" else "×", color = if (passed) Green else Red, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Spacer(Modifier.width(8.dp))
        Text(label, color = if (passed) TextPrimary else TextMuted, fontSize = 11.sp)
    }
}

@Composable
private fun RuleRow(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color = TextPrimary,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, color = TextMuted, fontSize = 11.sp, modifier = Modifier.weight(0.9f))
        Text(value, color = valueColor, fontSize = 11.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1.1f))
    }
}

@Composable
private fun ProgressLine(progress: Float, color: androidx.compose.ui.graphics.Color) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(5.dp)
            .background(SurfaceRaised, RoundedCornerShape(8.dp)),
    ) {
        Box(
            Modifier
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .height(5.dp)
                .background(color, RoundedCornerShape(8.dp)),
        )
    }
}

@Composable
private fun ActionButton(
    label: String,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = Background),
        shape = RoundedCornerShape(12.dp),
    ) {
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun DemoChart(
    modifier: Modifier = Modifier,
    color: androidx.compose.ui.graphics.Color = Green,
) {
    val points = listOf(
        .72f, .66f, .71f, .55f, .61f, .49f, .57f, .42f, .47f, .34f, .39f, .44f,
        .31f, .37f, .27f, .33f, .20f, .26f, .17f, .23f, .12f, .18f, .10f, .15f,
    )
    Canvas(modifier = modifier) {
        val stepX = size.width / (points.size - 1)
        val line = Path()
        points.forEachIndexed { index, point ->
            val pointOffset = Offset(index * stepX, size.height * point)
            if (index == 0) line.moveTo(pointOffset.x, pointOffset.y)
            else line.lineTo(pointOffset.x, pointOffset.y)
        }
        for (index in 1..3) {
            val y = size.height * index / 4f
            drawLine(
                color = SurfaceRaised,
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1.dp.toPx(),
            )
        }
        drawPath(line, color = color, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
        drawCircle(color, radius = 4.dp.toPx(), center = Offset(size.width, size.height * points.last()))
    }
}

private fun price(value: Double): String = String.format(Locale.US, "%,.2f", value)
