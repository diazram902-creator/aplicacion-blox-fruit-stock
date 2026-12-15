package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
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
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Redeem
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
import androidx.compose.material3.IconButton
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
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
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

private data class BloxCodeEntry(
    val code: String,
    val rewardEs: String,
    val rewardEn: String,
    val categoryColor: Color
)

private val BLOX_CODES_CATALOG = listOf(
    BloxCodeEntry("KITT_RESET", "Reinicio de Stats", "Stat Reset", MysticViolet),
    BloxCodeEntry("SUB2GAMERROBOT_RESET1", "Reinicio de Stats", "Stat Reset", MysticViolet),
    BloxCodeEntry("SUB2UNCLEKIZARU", "Reinicio de Stats", "Stat Reset", MysticViolet),
    BloxCodeEntry("SUB2GAMERROBOT_EXP1", "2x EXP (20 min)", "2x EXP (20 min)", TreasureGold),
    BloxCodeEntry("SUB2CAPTAINMAUI", "2x EXP (20 min)", "2x EXP (20 min)", TreasureGold),
    BloxCodeEntry("SUB2FER999", "2x EXP (20 min)", "2x EXP (20 min)", TreasureGold),
    BloxCodeEntry("MAGICBUS", "2x EXP (20 min)", "2x EXP (20 min)", TreasureGold),
    BloxCodeEntry("JCWK", "2x EXP (20 min)", "2x EXP (20 min)", TreasureGold),
    BloxCodeEntry("STARCODEHEO", "2x EXP (20 min)", "2x EXP (20 min)", TreasureGold),
    BloxCodeEntry("BLUXXY", "2x EXP (20 min)", "2x EXP (20 min)", TreasureGold),
    BloxCodeEntry("SUB2NOOBMASTER123", "2x EXP (15 min)", "2x EXP (15 min)", TreasureGold),
    BloxCodeEntry("SUB2DAIGROCK", "2x EXP (15 min)", "2x EXP (15 min)", TreasureGold),
    BloxCodeEntry("AXIORE", "2x EXP (20 min)", "2x EXP (20 min)", TreasureGold),
    BloxCodeEntry("TANTAI_GAMING", "2x EXP (15 min)", "2x EXP (15 min)", TreasureGold),
    BloxCodeEntry("STRAWHATMAINE", "2x EXP (15 min)", "2x EXP (15 min)", TreasureGold),
    BloxCodeEntry("FUDD10_V2", "$2 Beli", "$2 Beli", OceanCyan),
    BloxCodeEntry("BIGNWS", "Título in-game", "In-game Title", StockEmerald)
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
    onToggleChecklist: (String) -> Unit,
    onCopyCode: (String) -> Unit = {}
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
                        text = if (strings.isSpanish) "Timers" else "Timers",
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
                        text = "Gacha",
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
                        text = "Sea 1-3",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                modifier = Modifier.testTag("tools_tab_checklist")
            )
            Tab(
                selected = selectedTab == 3,
                onClick = { selectedTab = 3 },
                text = {
                    Text(
                        text = if (strings.isSpanish) "Códigos+" else "Codes+",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                modifier = Modifier.testTag("tools_tab_codes_builds")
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
            2 -> ProgressionChecklistTab(
                completedIds = toolsConfig.completedChecklistIds,
                strings = strings,
                onToggleItem = onToggleChecklist
            )
            else -> CodesAndBuildsTab(
                initialLevel = toolsConfig.gachaLevel,
                strings = strings,
                onCopyCode = onCopyCode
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

private enum class StatBuildPreset(val id: String) {
    FRUIT("fruit"),
    SWORD("sword"),
    HYBRID("hybrid"),
    GUN("gun")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CodesAndBuildsTab(
    initialLevel: Int,
    strings: AppStrings,
    onCopyCode: (String) -> Unit
) {
    val context = LocalContext.current
    var buildLevel by remember(initialLevel) { mutableIntStateOf(initialLevel.coerceIn(1, 2600)) }
    var preset by remember { mutableStateOf(StatBuildPreset.FRUIT) }

    val totalPoints = buildLevel * 3
    val statCap = 2600
    val allocation = remember(totalPoints, preset) {
        when (preset) {
            StatBuildPreset.FRUIT -> {
                val melee = (totalPoints / 3).coerceAtMost(statCap)
                val defense = (totalPoints / 3).coerceAtMost(statCap)
                val fruit = (totalPoints - melee - defense).coerceAtMost(statCap)
                listOf(
                    Triple("Melee", melee, TreasureGold),
                    Triple("Defense", defense, StockEmerald),
                    Triple("Blox Fruit", fruit, MysticViolet),
                    Triple("Sword / Gun", 0, TextMuted)
                )
            }
            StatBuildPreset.SWORD -> {
                val melee = (totalPoints / 3).coerceAtMost(statCap)
                val defense = (totalPoints / 3).coerceAtMost(statCap)
                val sword = (totalPoints - melee - defense).coerceAtMost(statCap)
                listOf(
                    Triple("Melee", melee, TreasureGold),
                    Triple("Defense", defense, StockEmerald),
                    Triple("Sword", sword, OceanCyan),
                    Triple("Blox Fruit", 0, TextMuted)
                )
            }
            StatBuildPreset.GUN -> {
                val melee = (totalPoints / 3).coerceAtMost(statCap)
                val defense = (totalPoints / 3).coerceAtMost(statCap)
                val gun = (totalPoints - melee - defense).coerceAtMost(statCap)
                listOf(
                    Triple("Melee", melee, TreasureGold),
                    Triple("Defense", defense, StockEmerald),
                    Triple("Gun", gun, OceanCyan),
                    Triple("Blox Fruit", 0, TextMuted)
                )
            }
            StatBuildPreset.HYBRID -> {
                val perMain = (totalPoints / 4).coerceAtMost(statCap)
                val remainder = (totalPoints - perMain * 4).coerceAtLeast(0)
                listOf(
                    Triple("Melee", (perMain + remainder.coerceAtMost(1)).coerceAtMost(statCap), TreasureGold),
                    Triple("Defense", perMain, StockEmerald),
                    Triple("Sword", perMain, OceanCyan),
                    Triple("Blox Fruit", perMain, MysticViolet)
                )
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Build & Stat Points Calculator
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = AbyssalCardElevated),
                border = BorderStroke(1.dp, OceanCyan.copy(alpha = 0.5f)),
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
                        Icon(Icons.Default.Bolt, contentDescription = null, tint = OceanCyan)
                        Text(
                            text = if (strings.isSpanish) "Calculadora de Stats / Build" else "Stat & Build Calculator",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (strings.isSpanish) "Nivel $buildLevel" else "Level $buildLevel",
                            style = MaterialTheme.typography.titleMedium,
                            color = TreasureGold,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (strings.isSpanish) "$totalPoints pts totales" else "$totalPoints total pts",
                            style = MaterialTheme.typography.labelLarge,
                            color = OceanCyan
                        )
                    }

                    Slider(
                        value = buildLevel.toFloat(),
                        onValueChange = { buildLevel = it.roundToInt().coerceIn(1, 2600) },
                        valueRange = 1f..2600f,
                        colors = SliderDefaults.colors(
                            thumbColor = OceanCyan,
                            activeTrackColor = OceanCyan
                        )
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StatBuildPreset.entries.forEach { option ->
                            val label = when (option) {
                                StatBuildPreset.FRUIT -> if (strings.isSpanish) "Fruta Main" else "Fruit Main"
                                StatBuildPreset.SWORD -> if (strings.isSpanish) "Espada Main" else "Sword Main"
                                StatBuildPreset.HYBRID -> if (strings.isSpanish) "Híbrido PvP" else "Hybrid PvP"
                                StatBuildPreset.GUN -> if (strings.isSpanish) "Pistola Main" else "Gun Main"
                            }
                            FilterChip(
                                selected = preset == option,
                                onClick = { preset = option },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = TreasureGold,
                                    selectedLabelColor = ObsidianBg,
                                    containerColor = AbyssalCard
                                )
                            )
                        }
                    }

                    allocation.forEach { (statName, pts, color) ->
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = statName, style = MaterialTheme.typography.labelMedium, color = Color.White)
                                Text(text = "$pts / $statCap", style = MaterialTheme.typography.labelMedium, color = color, fontWeight = FontWeight.Bold)
                            }
                            LinearProgressIndicator(
                                progress = { (pts.toFloat() / statCap.toFloat()).coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = color,
                                trackColor = AbyssalBorder
                            )
                        }
                    }
                }
            }
        }

        // Codes Hub Header
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = AbyssalCard),
                border = BorderStroke(1.dp, TreasureGold.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.Redeem, contentDescription = null, tint = TreasureGold)
                    Column {
                        Text(
                            text = if (strings.isSpanish) "Códigos de Blox Fruits (1 toque para copiar)" else "Blox Fruits Codes (1-Tap Copy)",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                        Text(
                            text = if (strings.isSpanish) "Cópialos y pégalos en el icono de regalo dentro del juego." else "Copy and redeem inside the in-game gift icon.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        items(BLOX_CODES_CATALOG, key = { it.code }) { entry ->
            Card(
                colors = CardDefaults.cardColors(containerColor = AbyssalCardElevated),
                border = BorderStroke(1.dp, entry.categoryColor.copy(alpha = 0.45f)),
                shape = MaterialTheme.shapes.medium
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = entry.code,
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            color = entry.categoryColor.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = if (strings.isSpanish) entry.rewardEs else entry.rewardEn,
                                style = MaterialTheme.typography.labelSmall,
                                color = entry.categoryColor,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    IconButton(
                        onClick = {
                            val clipboard = ContextCompat.getSystemService(context, ClipboardManager::class.java)
                            clipboard?.setPrimaryClip(ClipData.newPlainText("Blox Fruits Code", entry.code))
                            onCopyCode(entry.code)
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("copy_code_${entry.code}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = if (strings.isSpanish) "Copiar código" else "Copy code",
                            tint = TreasureGold
                        )
                    }
                }
            }
        }
    }
}

