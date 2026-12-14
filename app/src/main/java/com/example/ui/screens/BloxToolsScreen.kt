package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.LocalToolsConfig
import com.example.data.local.LocalToolsStore
import com.example.i18n.AppStrings
import com.example.ui.CountdownTimers
import com.example.ui.components.formatBeli
import com.example.ui.components.formatDuration
import com.example.ui.theme.AbyssalBorder
import com.example.ui.theme.AbyssalCard
import com.example.ui.theme.AbyssalCardElevated
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MysticViolet
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OceanCyan
import com.example.ui.theme.StockEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TreasureGold
import kotlin.math.roundToInt

private data class SeaChecklistItem(
    val id: String,
    val sea: Int,
    val titleEs: String,
    val titleEn: String,
    val hintEs: String,
    val hintEn: String
)

private val BLOX_CHECKLIST_ITEMS = listOf(
    SeaChecklistItem("s1_aura", 1, "Aura (Buso Haki) + Skyjump + Flash Step", "Aura (Buso Haki) + Skyjump + Flash Step", "Ability Teacher en Frozen Village", "Ability Teacher at Frozen Village"),
    SeaChecklistItem("s1_instinct", 1, "Instinct (Ken Haki) — Lvl 300+", "Instinct (Ken Haki) — Lvl 300+", "Upper Skylands tras vencer a Saber Expert", "Upper Skylands after Saber Expert"),
    SeaChecklistItem("s1_saber", 1, "Espada Saber (Puzzle Jungle)", "Saber Sword (Jungle Puzzle)", "Requerido para vencer a Shanks Lvl 200+", "Required to defeat Saber Expert Lvl 200+"),
    SeaChecklistItem("s2_entry", 2, "Desbloquear Second Sea — Lvl 700", "Unlock Second Sea — Lvl 700", "Hablar con Military Detective en Prison", "Talk to Military Detective at Prison"),
    SeaChecklistItem("s2_trade", 2, "Trading en el Café (Second Sea)", "Trading at Café (Second Sea)", "Mesas de intercambio sin requisitos extra", "Trade tables unlocked on arrival"),
    SeaChecklistItem("s2_v2", 2, "Raza V2 (Quest de Alchemist)", "Race V2 (Alchemist Quest)", "500K Beli + 3 flores (Red, Blue, Yellow)", "500K Beli + 3 flowers (Red, Blue, Yellow)"),
    SeaChecklistItem("s2_v3", 2, "Raza V3 (Quest de Arowe)", "Race V3 (Arowe Quest)", "2M Beli + requisito de tu raza + Don Swan", "2M Beli + race task + Don Swan"),
    SeaChecklistItem("s2_awakening", 2, "Despertar Fruta (Raids en Hot and Cold)", "Fruit Awakening (Raids at Hot & Cold)", "Fragmentos + chip de Raid desde Lvl 1100", "Fragments + Raid chip from Lvl 1100"),
    SeaChecklistItem("s3_entry", 3, "Desbloquear Third Sea — Lvl 1500", "Unlock Third Sea — Lvl 1500", "Vencer a Don Swan y rip_indra en Colosseum", "Defeat Don Swan & rip_indra in Colosseum"),
    SeaChecklistItem("s3_blue_gear", 3, "Mirage Island + Blue Gear (V4)", "Mirage Island + Blue Gear (V4)", "Resonar con la Luna Llena usando espejo", "Resonate with Full Moon using Mirror Fractal"),
    SeaChecklistItem("s3_v4", 3, "Temple of Time — Raza V4", "Temple of Time — Race V4", "Trials en Full Moon con 3 jugadores", "Trials on Full Moon with 3 players"),
    SeaChecklistItem("s3_godhuman", 3, "Estilos Godhuman / Sanguine Art", "Godhuman / Sanguine Art Styles", "Maestría 400 en estilos previos + materiales", "400 Mastery on prerequisite styles + mats")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BloxToolsScreen(
    timers: CountdownTimers,
    toolsConfig: LocalToolsConfig,
    strings: AppStrings,
    onUpdateGachaLevel: (Int) -> Unit,
    onStartTimer: (timerKey: String, minutes: Long, customLabel: String) -> Unit,
    onClearTimer: (timerKey: String) -> Unit,
    onToggleChecklist: (String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("blox_tools_screen")
    ) {
        SecondaryTabRow(
            selectedTabIndex = selectedTab,
            containerColor = MidnightSurface,
            contentColor = TreasureGold,
            indicator = {
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(selectedTab),
                    color = TreasureGold
                )
            }
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = {
                    Text(
                        text = if (strings.isSpanish) "Raids / Timers" else "Raids / Timers",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                modifier = Modifier.testTag("tools_tab_timers")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = {
                    Text(
                        text = if (strings.isSpanish) "Gacha Zioles" else "Gacha Calc",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                modifier = Modifier.testTag("tools_tab_gacha")
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = {
                    Text(
                        text = if (strings.isSpanish) "Progreso Sea" else "Sea Checklist",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                modifier = Modifier.testTag("tools_tab_checklist")
            )
        }

        when (selectedTab) {
            0 -> TimersAndRaidsTab(
                timers = timers,
                toolsConfig = toolsConfig,
                strings = strings,
                onStartTimer = onStartTimer,
                onClearTimer = onClearTimer
            )
            1 -> GachaCalculatorTab(
                timers = timers,
                gachaLevel = toolsConfig.gachaLevel,
                strings = strings,
                onUpdateLevel = onUpdateGachaLevel,
                onStartGachaTimer = { onStartTimer(LocalToolsStore.TIMER_GACHA, 120L, "") }
            )
            else -> ProgressionChecklistTab(
                completedIds = toolsConfig.completedChecklistIds,
                strings = strings,
                onToggleItem = onToggleChecklist
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TimersAndRaidsTab(
    timers: CountdownTimers,
    toolsConfig: LocalToolsConfig,
    strings: AppStrings,
    onStartTimer: (timerKey: String, minutes: Long, customLabel: String) -> Unit,
    onClearTimer: (timerKey: String) -> Unit
) {
    var customLabel by remember(toolsConfig.customTimerLabel) {
        mutableStateOf(toolsConfig.customTimerLabel)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ToolTimerCard(
                title = if (strings.isSpanish) "Zioles (Gacha de Fruta)" else "Zioles (Fruit Gacha)",
                subtitle = if (strings.isSpanish) "Cooldown oficial: 2 horas entre tiradas" else "Official cooldown: 2 hours between rolls",
                remainingSec = timers.gachaRemainingSec,
                totalSec = 120L * 60L,
                accent = TreasureGold,
                startLabel = if (strings.isSpanish) "Iniciar 2h" else "Start 2h",
                resetLabel = if (strings.isSpanish) "Reiniciar" else "Reset",
                readyLabel = if (strings.isSpanish) "¡Listo para tirar!" else "Ready to roll!",
                onStart = { onStartTimer(LocalToolsStore.TIMER_GACHA, 120L, "") },
                onClear = { onClearTimer(LocalToolsStore.TIMER_GACHA) }
            )
        }

        item {
            ToolTimerCard(
                title = "Factory Raid (Second Sea)",
                subtitle = if (strings.isSpanish) "Aparece cada 1h 30m en Kingdom of Rose" else "Spawns every 1h 30m at Kingdom of Rose",
                remainingSec = timers.factoryRemainingSec,
                totalSec = 90L * 60L,
                accent = OceanCyan,
                startLabel = if (strings.isSpanish) "Iniciar 90m" else "Start 90m",
                resetLabel = if (strings.isSpanish) "Reiniciar" else "Reset",
                readyLabel = if (strings.isSpanish) "Sin alarma activa" else "No timer running",
                onStart = { onStartTimer(LocalToolsStore.TIMER_FACTORY, 90L, "") },
                onClear = { onClearTimer(LocalToolsStore.TIMER_FACTORY) }
            )
        }

        item {
            ToolTimerCard(
                title = "Pirate Raid (Third Sea)",
                subtitle = if (strings.isSpanish) "Aparece cada 1h 15m en Castle on the Sea" else "Spawns every 1h 15m at Castle on the Sea",
                remainingSec = timers.pirateRaidRemainingSec,
                totalSec = 75L * 60L,
                accent = MysticViolet,
                startLabel = if (strings.isSpanish) "Iniciar 75m" else "Start 75m",
                resetLabel = if (strings.isSpanish) "Reiniciar" else "Reset",
                readyLabel = if (strings.isSpanish) "Sin alarma activa" else "No timer running",
                onStart = { onStartTimer(LocalToolsStore.TIMER_PIRATE, 75L, "") },
                onClear = { onClearTimer(LocalToolsStore.TIMER_PIRATE) }
            )
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = AbyssalCardElevated),
                border = BorderStroke(1.dp, StockEmerald.copy(alpha = 0.5f)),
                shape = MaterialTheme.shapes.large
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Schedule, contentDescription = null, tint = StockEmerald)
                        Text(
                            text = if (strings.isSpanish) "Temporizador Personalizado (Jefes / Mirage)" else "Custom Tracker (Boss / Mirage)",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                    }

                    Text(
                        text = if (timers.customToolRemainingSec > 0L) {
                            "${toolsConfig.customTimerLabel}: ${formatDuration(timers.customToolRemainingSec)}"
                        } else {
                            if (strings.isSpanish) "Elige una duración rápida para Mirage, Full Moon o Boss:" else "Pick a quick duration for Mirage, Full Moon or Boss:"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        color = if (timers.customToolRemainingSec > 0L) StockEmerald else TextSecondary
                    )

                    OutlinedTextField(
                        value = customLabel,
                        onValueChange = { customLabel = it.take(48) },
                        label = { Text(if (strings.isSpanish) "Nombre del evento / jefe" else "Event / boss name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(15L, 30L, 45L, 60L).forEach { mins ->
                            FilterChip(
                                selected = false,
                                onClick = {
                                    onStartTimer(
                                        LocalToolsStore.TIMER_CUSTOM,
                                        mins,
                                        customLabel.ifBlank { "Mirage / Boss" }
                                    )
                                },
                                label = { Text("+${mins}m") },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = AbyssalCard,
                                    labelColor = StockEmerald
                                )
                            )
                        }
                        if (timers.customToolRemainingSec > 0L) {
                            OutlinedButton(
                                onClick = { onClearTimer(LocalToolsStore.TIMER_CUSTOM) },
                                border = BorderStroke(1.dp, AbyssalBorder)
                            ) {
                                Text(if (strings.isSpanish) "Detener" else "Stop", color = TextSecondary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ToolTimerCard(
    title: String,
    subtitle: String,
    remainingSec: Long,
    totalSec: Long,
    accent: Color,
    startLabel: String,
    resetLabel: String,
    readyLabel: String,
    onStart: () -> Unit,
    onClear: () -> Unit
) {
    val isRunning = remainingSec > 0L
    val progress = if (isRunning && totalSec > 0L) {
        1f - (remainingSec.toFloat() / totalSec.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = AbyssalCard),
        border = BorderStroke(1.dp, accent.copy(alpha = if (isRunning) 0.7f else 0.35f)),
        shape = MaterialTheme.shapes.large
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = Color.White)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Text(
                text = if (isRunning) formatDuration(remainingSec) else readyLabel,
                style = MaterialTheme.typography.headlineMedium,
                color = if (isRunning) accent else StockEmerald,
                fontWeight = FontWeight.Bold
            )
            if (isRunning) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = accent,
                    trackColor = AbyssalBorder
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onStart,
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = ObsidianBg),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(startLabel, fontWeight = FontWeight.Bold)
                }
                if (isRunning) {
                    OutlinedButton(
                        onClick = onClear,
                        border = BorderStroke(1.dp, AbyssalBorder)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(resetLabel, color = TextSecondary)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GachaCalculatorTab(
    timers: CountdownTimers,
    gachaLevel: Int,
    strings: AppStrings,
    onUpdateLevel: (Int) -> Unit,
    onStartGachaTimer: () -> Unit
) {
    var levelInput by remember(gachaLevel) { mutableStateOf(gachaLevel.toString()) }
    val clampedLevel = gachaLevel.coerceIn(50, 2600)
    // Official Blox Fruits Zioles Gacha formula: $25,000 + (Level - 50) * $150
    val singleCost = 25_000L + (clampedLevel - 50L).coerceAtLeast(0L) * 150L
    val seaLabel = when {
        clampedLevel < 700 -> if (strings.isSpanish) "First Sea (Cafetería/Jungle)" else "First Sea (Jungle)"
        clampedLevel < 1500 -> if (strings.isSpanish) "Second Sea (Café)" else "Second Sea (Café)"
        else -> if (strings.isSpanish) "Third Sea (Mansion)" else "Third Sea (Mansion)"
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = AbyssalCardElevated),
                border = BorderStroke(1.dp, TreasureGold.copy(alpha = 0.55f)),
                shape = MaterialTheme.shapes.large
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Casino, contentDescription = null, tint = TreasureGold)
                        Text(
                            text = if (strings.isSpanish) "Calculadora de Gacha (Zioles)" else "Blox Fruit Gacha Calculator",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (strings.isSpanish) "Nivel: $clampedLevel" else "Level: $clampedLevel",
                                style = MaterialTheme.typography.titleLarge,
                                color = TreasureGold,
                                fontWeight = FontWeight.Bold
                            )
                            Text(text = seaLabel, style = MaterialTheme.typography.bodySmall, color = OceanCyan)
                        }
                        OutlinedTextField(
                            value = levelInput,
                            onValueChange = { raw ->
                                val digits = raw.filter { it.isDigit() }.take(4)
                                levelInput = digits
                                digits.toIntOrNull()?.let { parsed ->
                                    if (parsed >= 50) onUpdateLevel(parsed.coerceAtMost(2600))
                                }
                            },
                            label = { Text("Lvl") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.width(108.dp)
                        )
                    }

                    Slider(
                        value = clampedLevel.toFloat(),
                        onValueChange = { onUpdateLevel(it.roundToInt()) },
                        valueRange = 50f..2600f,
                        colors = SliderDefaults.colors(
                            thumbColor = TreasureGold,
                            activeTrackColor = TreasureGold
                        )
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(50, 700, 1500, 2600).forEach { preset ->
                            FilterChip(
                                selected = clampedLevel == preset,
                                onClick = { onUpdateLevel(preset) },
                                label = { Text("Lvl $preset") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = TreasureGold,
                                    selectedLabelColor = ObsidianBg,
                                    containerColor = AbyssalCard
                                )
                            )
                        }
                    }

                    Surface(
                        color = AbyssalCard,
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, AbyssalBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GachaCostRow(
                                label = if (strings.isSpanish) "Costo 1 tirada (2h)" else "1 Roll Cost (2h)",
                                value = formatBeli(singleCost),
                                color = TreasureGold
                            )
                            GachaCostRow(
                                label = if (strings.isSpanish) "Presupuesto 5 tiradas" else "5 Rolls Budget",
                                value = formatBeli(singleCost * 5L),
                                color = OceanCyan
                            )
                            GachaCostRow(
                                label = if (strings.isSpanish) "Presupuesto 10 tiradas" else "10 Rolls Budget",
                                value = formatBeli(singleCost * 10L),
                                color = MysticViolet
                            )
                        }
                    }

                    Button(
                        onClick = onStartGachaTimer,
                        colors = ButtonDefaults.buttonColors(containerColor = TreasureGold, contentColor = ObsidianBg),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (timers.gachaRemainingSec > 0L) {
                                "${if (strings.isSpanish) "Reiniciar 2h" else "Restart 2h"} (${formatDuration(timers.gachaRemainingSec)})"
                            } else {
                                if (strings.isSpanish) "Acabo de tirar (Iniciar 2h)" else "Just Rolled (Start 2h)"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GachaCostRow(label: String, value: String, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Text(text = value, style = MaterialTheme.typography.titleMedium, color = color, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ProgressionChecklistTab(
    completedIds: Set<String>,
    strings: AppStrings,
    onToggleItem: (String) -> Unit
) {
    val completedCount = BLOX_CHECKLIST_ITEMS.count { it.id in completedIds }
    val totalCount = BLOX_CHECKLIST_ITEMS.size
    val progress = if (totalCount > 0) completedCount.toFloat() / totalCount.toFloat() else 0f

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = AbyssalCardElevated),
                border = BorderStroke(1.dp, StockEmerald.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = StockEmerald)
                            Text(
                                text = if (strings.isSpanish) "Progreso Sea 1 → Sea 3" else "Sea 1 → Sea 3 Progress",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                        }
                        Text(
                            text = "$completedCount / $totalCount",
                            style = MaterialTheme.typography.titleSmall,
                            color = TreasureGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = StockEmerald,
                        trackColor = AbyssalBorder
                    )
                }
            }
        }

        items(BLOX_CHECKLIST_ITEMS, key = { it.id }) { item ->
            val checked = item.id in completedIds
            val seaColor = when (item.sea) {
                1 -> OceanCyan
                2 -> MysticViolet
                else -> TreasureGold
            }
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleItem(item.id) },
                colors = CardDefaults.cardColors(
                    containerColor = if (checked) AbyssalCardElevated else AbyssalCard
                ),
                border = BorderStroke(
                    1.dp,
                    if (checked) StockEmerald.copy(alpha = 0.55f) else AbyssalBorder
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = checked,
                        onCheckedChange = { onToggleItem(item.id) },
                        colors = CheckboxDefaults.colors(
                            checkedColor = StockEmerald,
                            uncheckedColor = TextMuted
                        )
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = seaColor.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "Sea ${item.sea}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = seaColor,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = if (strings.isSpanish) item.titleEs else item.titleEn,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (checked) TextSecondary else Color.White,
                                textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None
                            )
                        }
                        Text(
                            text = if (strings.isSpanish) item.hintEs else item.hintEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                }
            }
        }
    }
}
