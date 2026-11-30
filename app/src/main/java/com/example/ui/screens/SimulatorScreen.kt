package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.FeedbackSeverity
import com.example.data.model.MarketScenario
import com.example.data.model.StockAsset
import com.example.data.simulation.MarketCatalog
import com.example.ui.components.DueDiligenceTabContent
import com.example.ui.components.MarketSparklineChart
import com.example.ui.theme.EditorialError
import com.example.ui.theme.EditorialErrorTint
import com.example.ui.theme.EditorialGain
import com.example.ui.theme.EditorialGainTint
import com.example.ui.theme.EditorialHighlight
import com.example.ui.theme.EditorialHighlightTint
import com.example.ui.theme.EditorialPrimaryTint
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.viewmodel.ActiveSimulationState
import kotlin.math.roundToInt

@Composable
fun SimulatorScreen(
    simState: ActiveSimulationState,
    liveAssets: List<StockAsset>,
    isRefreshingMarket: Boolean,
    dueDiligenceResults: Map<String, Boolean>,
    onEvaluateDueDiligence: (String, Boolean) -> Unit,
    onSelectScenario: (MarketScenario) -> Unit,
    onBuyAsset: (String, Double) -> Unit,
    onSellAsset: (String, Double) -> Unit,
    onAdvanceDay: () -> Unit,
    onDismissFeedbackPopup: () -> Unit,
    onRefreshLiveMarket: () -> Unit,
    onGoToArena: () -> Unit,
    modifier: Modifier = Modifier
) {
    var subTab by remember { mutableIntStateOf(0) } // 0 = Interactive Simulation, 1 = Due Diligence, 2 = Real Live Market
    var selectedSymbol by remember(simState.scenario.id) {
        mutableStateOf(simState.scenario.symbols.first())
    }

    // Immediate popup feedback when a mistake or smart move happens during simulation
    val popupFeedback = simState.latestPopupFeedback
    if (popupFeedback != null) {
        val isMistake = popupFeedback.severity == FeedbackSeverity.MISTAKE
        AlertDialog(
            onDismissRequest = onDismissFeedbackPopup,
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(8.dp),
            tonalElevation = 0.dp,
            icon = {
                Icon(
                    imageVector = if (isMistake) Icons.Rounded.Warning else Icons.Rounded.CheckCircle,
                    contentDescription = popupFeedback.title,
                    tint = if (isMistake) EditorialError else EditorialGain,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text(
                    text = popupFeedback.title,
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        color = if (isMistake) EditorialErrorTint else EditorialGainTint,
                        shape = RoundedCornerShape(4.dp),
                        border = BorderStroke(
                            1.dp,
                            (if (isMistake) EditorialError else EditorialGain).copy(alpha = 0.35f)
                        )
                    ) {
                        Text(
                            text = "${popupFeedback.ruleLabel} • Disciplină ${if (popupFeedback.disciplineDelta >= 0) "+" else ""}${popupFeedback.disciplineDelta}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isMistake) EditorialError else EditorialGain,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = popupFeedback.explanation,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = onDismissFeedbackPopup,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.testTag("dismiss_feedback_button")
                ) {
                    Text("Am înțeles")
                }
            }
        )
    }

    // Final debrief modal at the end of simulation
    if (simState.isCompleted) {
        val retPct = simState.returnPercent()
        val mistakes = simState.feedbackLog.filter { it.severity == FeedbackSeverity.MISTAKE }
        AlertDialog(
            onDismissRequest = {},
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(8.dp),
            tonalElevation = 0.dp,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = "Raport final simulare",
                    tint = EditorialHighlight,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text("Raport Final Simulare", style = MaterialTheme.typography.headlineSmall)
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = simState.scenario.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Randament:", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = "${if (retPct >= 0) "+" else ""}${"%.2f".format(retPct)}%",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = if (retPct >= 0) EditorialGain else EditorialError
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Scor Disciplină:", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = "${simState.disciplineScore}/100",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum"
                            )
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Greșeli detectate:", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = "${mistakes.size}",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontFeatureSettings = "tnum"
                            )
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Recompensă câștigată:", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = "+${simState.earnedXpOnCompletion} XP",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = EditorialHighlight
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Text(
                            text = simState.finalSummary,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                    if (mistakes.isNotEmpty()) {
                        Text(
                            text = "Analiza greșelilor tale:",
                            style = MaterialTheme.typography.labelLarge,
                            color = EditorialError
                        )
                        mistakes.distinctBy { it.ruleLabel }.forEach { mistake ->
                            Surface(
                                color = EditorialErrorTint,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, EditorialError.copy(alpha = 0.35f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "Ziua ${mistake.dayNumber} • ${mistake.ruleLabel}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = EditorialError
                                    )
                                    Text(
                                        text = mistake.explanation,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                    if (simState.newlyUnlockedBadges.isNotEmpty()) {
                        Text(
                            text = "Insigne noi deblocate: ${simState.newlyUnlockedBadges.size}!",
                            style = MaterialTheme.typography.labelLarge,
                            color = EditorialGain
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSelectScenario(simState.scenario)
                    },
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.testTag("restart_simulation_button")
                ) {
                    Text("Reia / Alt Scenariu")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        onSelectScenario(simState.scenario)
                        onGoToArena()
                    },
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text("Vezi Clasamentul")
                }
            }
        )
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    val segColors = SegmentedButtonDefaults.colors(
                        activeContainerColor = MaterialTheme.colorScheme.primary,
                        activeContentColor = MaterialTheme.colorScheme.onPrimary,
                        inactiveContainerColor = MaterialTheme.colorScheme.surface,
                        inactiveContentColor = MaterialTheme.colorScheme.onSurface,
                        activeBorderColor = MaterialTheme.colorScheme.primary,
                        inactiveBorderColor = MaterialTheme.colorScheme.outline
                    )
                    SegmentedButton(
                        selected = subTab == 0,
                        onClick = { subTab = 0 },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3, baseShape = RoundedCornerShape(6.dp)),
                        colors = segColors,
                        modifier = Modifier.testTag("sim_tab_interactive")
                    ) {
                        Text("Simulare")
                    }
                    SegmentedButton(
                        selected = subTab == 1,
                        onClick = { subTab = 1 },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 3, baseShape = RoundedCornerShape(6.dp)),
                        colors = segColors,
                        modifier = Modifier.testTag("sim_tab_due_diligence")
                    ) {
                        Text("Verifică Sursa")
                    }
                    SegmentedButton(
                        selected = subTab == 2,
                        onClick = { subTab = 2 },
                        shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3, baseShape = RoundedCornerShape(6.dp)),
                        colors = segColors,
                        modifier = Modifier.testTag("sim_tab_live_market")
                    ) {
                        Text("Piața Live")
                    }
                }
            }

            if (subTab == 0) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(MarketCatalog.scenarios) { sc ->
                                val selected = sc.id == simState.scenario.id
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectScenario(sc) },
                                    shape = RoundedCornerShape(6.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                        containerColor = MaterialTheme.colorScheme.surface,
                                        labelColor = MaterialTheme.colorScheme.onSurface
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = selected,
                                        borderColor = MaterialTheme.colorScheme.outline,
                                        selectedBorderColor = MaterialTheme.colorScheme.primary
                                    ),
                                    modifier = Modifier.testTag("scenario_chip_${sc.id}"),
                                    label = { Text("${sc.title.substringBefore(" (")} • ${sc.difficulty}") }
                                )
                            }
                        }
                        Text(
                            text = simState.scenario.subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                item {
                    PortfolioHudCard(simState = simState)
                }

                item {
                    val dayQuote = simState.currentDayQuote
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Newspaper,
                                contentDescription = "Știrea zilei",
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${dayQuote.dateLabel} din ${simState.scenario.days.size} • ${simState.scenario.realBasisNote}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = dayQuote.headline,
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                item {
                    // Asset selector chips inside scenario
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(simState.scenario.symbols) { symbol ->
                            val curPrice = simState.currentDayQuote.pricesBySymbol[symbol] ?: 0.0
                            val prevPrice = simState.scenario.days.getOrNull(simState.dayIndex - 1)?.pricesBySymbol?.get(symbol)
                            val pct = if (prevPrice != null && prevPrice > 0.0) ((curPrice - prevPrice) / prevPrice) * 100.0 else 0.0
                            val selected = selectedSymbol == symbol
                            FilterChip(
                                selected = selected,
                                onClick = { selectedSymbol = symbol },
                                shape = RoundedCornerShape(6.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    labelColor = MaterialTheme.colorScheme.onSurface
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = MaterialTheme.colorScheme.outline,
                                    selectedBorderColor = MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier.testTag("sim_asset_$symbol"),
                                label = {
                                    Text(
                                        text = "$symbol  ${"%.1f".format(curPrice)} (${if (pct >= 0) "+" else ""}${"%.1f".format(pct)}%)",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFamily = JetBrainsMonoFamily,
                                            fontFeatureSettings = "tnum"
                                        )
                                    )
                                }
                            )
                        }
                    }
                }

                item {
                    val priceHistory = simState.scenario.days
                        .take(simState.dayIndex + 1)
                        .mapNotNull { it.pricesBySymbol[selectedSymbol] }
                    val startPrice = priceHistory.firstOrNull() ?: 1.0
                    val curPrice = priceHistory.lastOrNull() ?: startPrice
                    val totalTrendPositive = curPrice >= startPrice
                    val heldPosition = simState.holdings[selectedSymbol]
                    val assetMeta = MarketCatalog.findAssetMeta(selectedSymbol)

                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "$selectedSymbol • ${assetMeta?.name ?: selectedSymbol}",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    val peText = assetMeta?.peRatio?.takeIf { it > 0.0 }?.let { "${"%.1f".format(it)}" } ?: "N/A"
                                    Text(
                                        text = "P/E: $peText  •  Risc: ${assetMeta?.riskLabel ?: "Mediu"}",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontFamily = JetBrainsMonoFamily,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "${"%.2f".format(curPrice)}",
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontFamily = JetBrainsMonoFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = if (totalTrendPositive) EditorialGain else EditorialError
                                )
                            }

                            if (assetMeta != null) {
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(6.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    modifier = Modifier.testTag("asset_clue_card")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Info,
                                            contentDescription = "Detalii sursă și activ",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "${assetMeta.sector}: ${assetMeta.shortFact}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            MarketSparklineChart(
                                points = if (priceHistory.size >= 2) priceHistory else listOf(curPrice, curPrice),
                                positive = totalTrendPositive,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(145.dp)
                            )

                            if (heldPosition != null) {
                                val posVal = heldPosition.shares * curPrice
                                val pnlPct = ((curPrice - heldPosition.avgBuyPrice) / heldPosition.avgBuyPrice) * 100.0
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(6.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Deții ${"%.2f".format(heldPosition.shares)} acț. (${posVal.roundToInt()} RON)",
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontFamily = JetBrainsMonoFamily,
                                                fontFeatureSettings = "tnum"
                                            )
                                        )
                                        Text(
                                            text = "${if (pnlPct >= 0) "+" else ""}${"%.1f".format(pnlPct)}%",
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontFamily = JetBrainsMonoFamily,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            color = if (pnlPct >= 0) EditorialGain else EditorialError
                                        )
                                    }
                                }
                            }

                            // Buy Actions
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(500.0, 1500.0, 3000.0).forEach { amount ->
                                    Button(
                                        onClick = { onBuyAsset(selectedSymbol, amount) },
                                        enabled = simState.cash >= amount && !simState.isCompleted,
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .testTag("buy_${selectedSymbol}_${amount.toInt()}"),
                                        shape = RoundedCornerShape(6.dp),
                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp)
                                    ) {
                                        Text(
                                            text = "+${amount.toInt()}",
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontFamily = JetBrainsMonoFamily,
                                                fontFeatureSettings = "tnum"
                                            )
                                        )
                                    }
                                }
                            }

                            // Sell Actions
                            if (heldPosition != null) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { onSellAsset(selectedSymbol, 0.5) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .testTag("sell_half_$selectedSymbol"),
                                        shape = RoundedCornerShape(6.dp),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                    ) {
                                        Text("Vinde 50%")
                                    }
                                    OutlinedButton(
                                        onClick = { onSellAsset(selectedSymbol, 1.0) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .testTag("sell_all_$selectedSymbol"),
                                        shape = RoundedCornerShape(6.dp),
                                        border = BorderStroke(1.dp, EditorialError.copy(alpha = 0.55f)),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            contentColor = EditorialError
                                        )
                                    ) {
                                        Text("Vinde Tot")
                                    }
                                }
                            }

                            val isLastDay = simState.dayIndex >= simState.scenario.days.lastIndex
                            FilledTonalButton(
                                onClick = onAdvanceDay,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("advance_day_button"),
                                shape = RoundedCornerShape(6.dp),
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = EditorialPrimaryTint,
                                    contentColor = MaterialTheme.colorScheme.primary
                                ),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FastForward,
                                    contentDescription = "Avansează ziua",
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isLastDay) "Finalizează Simularea & Vezi Raportul" else "Ziua Următoare (${simState.dayIndex + 2}/${simState.scenario.days.size})",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }
                    }
                }

                if (simState.feedbackLog.isNotEmpty()) {
                    item {
                        Text(
                            text = "Jurnal Feedback Mentor (${simState.feedbackLog.size})",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    items(simState.feedbackLog, key = { it.id }) { fb ->
                        val isMistake = fb.severity == FeedbackSeverity.MISTAKE
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isMistake) {
                                    EditorialErrorTint
                                } else {
                                    EditorialGainTint
                                }
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(
                                1.dp,
                                (if (isMistake) EditorialError else EditorialGain).copy(alpha = 0.35f)
                            )
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "Ziua ${fb.dayNumber} • ${fb.title}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isMistake) EditorialError else EditorialGain
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = fb.explanation,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            } else if (subTab == 1) {
                item {
                    DueDiligenceTabContent(
                        dueDiligenceResults = dueDiligenceResults,
                        onEvaluateDueDiligence = onEvaluateDueDiligence
                    )
                }
            } else {
                // Live Yahoo Finance Real Market Watchlist
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Cote Bursiere Reale (NASDAQ & BVB)",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                val anyLive = liveAssets.any { it.isLiveMarketData }
                                Text(
                                    text = if (anyLive) "Actualizat live via Yahoo Finance (ultimele 16 ședințe)"
                                    else "Set de date reale de referință (offline fallback)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = onRefreshLiveMarket,
                                enabled = !isRefreshingMarket,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("refresh_live_market_button")
                            ) {
                                if (isRefreshingMarket) {
                                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = "Actualizează cotațiile reale"
                                    )
                                }
                            }
                        }
                    }
                }

                items(liveAssets, key = { it.symbol }) { asset ->
                    val isPos = asset.changePercent >= 0
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = asset.symbol,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Surface(
                                            color = if (asset.isLiveMarketData) {
                                                EditorialGainTint
                                            } else {
                                                MaterialTheme.colorScheme.surfaceVariant
                                            },
                                            shape = RoundedCornerShape(4.dp),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                        ) {
                                            Text(
                                                text = if (asset.isLiveMarketData) "LIVE" else "ISTORIC",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (asset.isLiveMarketData) EditorialGain else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = "${asset.name} • ${asset.sector}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "${"%.2f".format(asset.currentPrice)} ${asset.currency}",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = JetBrainsMonoFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${if (isPos) "+" else ""}${"%.2f".format(asset.changePercent)}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isPos) EditorialGain else EditorialError
                                    )
                                }
                            }

                            MarketSparklineChart(
                                points = asset.priceHistory,
                                positive = isPos,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(72.dp)
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Info,
                                    contentDescription = "Analiză",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                val assetPeText = if (asset.peRatio > 0.0) "P/E ${"%.1f".format(asset.peRatio)}" else "P/E N/A"
                                Text(
                                    text = "$assetPeText • Risc ${asset.riskLabel} — ${asset.shortFact}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PortfolioHudCard(simState: ActiveSimulationState) {
    val total = simState.totalPortfolioValue()
    val ret = simState.returnPercent()
    val isPos = ret >= 0.0

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "PORTOFOLIU TOTAL",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${total.roundToInt()} RON",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Cash liber: ${simState.cash.roundToInt()} RON",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = JetBrainsMonoFamily,
                        fontFeatureSettings = "tnum"
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    color = if (isPos) EditorialGainTint else EditorialErrorTint,
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = "${if (isPos) "+" else ""}${"%.2f".format(ret)}%",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = JetBrainsMonoFamily,
                            fontFeatureSettings = "tnum"
                        ),
                        color = if (isPos) EditorialGain else EditorialError,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Surface(
                    color = EditorialHighlightTint,
                    shape = RoundedCornerShape(4.dp),
                    border = BorderStroke(1.dp, EditorialHighlight.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = "Disciplină: ${simState.disciplineScore}/100",
                        style = MaterialTheme.typography.labelSmall,
                        color = EditorialHighlight,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}
