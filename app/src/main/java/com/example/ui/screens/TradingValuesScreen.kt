package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.BloxFruit
import com.example.data.model.FruitRarity
import com.example.data.model.StockSnapshot
import com.example.data.model.UserPreferences
import com.example.i18n.AppStrings
import com.example.ui.components.FruitImageAvatar
import com.example.ui.components.RarityChip
import com.example.ui.components.formatBeli
import com.example.ui.components.formatNumber
import com.example.ui.components.rarityColor
import com.example.ui.theme.AbyssalBorder
import com.example.ui.theme.AbyssalCard
import com.example.ui.theme.AbyssalCardElevated
import com.example.ui.theme.MysticViolet
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OceanCyan
import com.example.ui.theme.StockEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TreasureGold

@Composable
fun TradingValuesScreen(
    snapshot: StockSnapshot,
    prefs: UserPreferences,
    comparedIds: Set<String>,
    strings: AppStrings,
    onToggleCompare: (String) -> Unit,
    onClearCompare: () -> Unit,
    onSaveCustomValue: (BloxFruit, Long, String, String) -> Unit,
    onNavigateSettings: () -> Unit
) {
    var editingFruit by remember { mutableStateOf<BloxFruit?>(null) }
    var showCompareDialog by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedRarity by remember { mutableStateOf<FruitRarity?>(null) }
    var sortMode by remember { mutableIntStateOf(0) } // 0=TradeValue, 1=Beli, 2=Name

    val comparedFruits = remember(snapshot.allFruits, comparedIds) {
        snapshot.allFruits.filter { it.id in comparedIds }
    }

    val filteredFruits = remember(snapshot.allFruits, searchQuery, selectedRarity, sortMode) {
        val q = searchQuery.trim().lowercase()
        snapshot.allFruits
            .filter { f ->
                (q.isBlank() || f.name.lowercase().contains(q)) &&
                    (selectedRarity == null || f.rarity == selectedRarity)
            }
            .let { list ->
                when (sortMode) {
                    0 -> list.sortedWith(
                        compareByDescending<BloxFruit> { it.tradeValue ?: -1L }
                            .thenByDescending { it.rarity.order }
                            .thenByDescending { it.beliPrice }
                    )
                    1 -> list.sortedByDescending { it.beliPrice }
                    else -> list.sortedBy { it.name.lowercase() }
                }
            }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("trading_values_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = AbyssalCard),
                border = BorderStroke(1.dp, MysticViolet.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = MysticViolet)
                        Text(
                            text = strings.navTradingValues,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                    }
                    Text(
                        text = strings.tradeDataNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Text(
                        text = if (strings.isSpanish) {
                            "Última actualización de valores: ${snapshot.tradingValuesUpdatedAt ?: "Fuente manual / N/D"}"
                        } else {
                            "Values updated at: ${snapshot.tradingValuesUpdatedAt ?: "Manual source / N/A"}"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = TreasureGold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onNavigateSettings,
                            border = BorderStroke(1.dp, OceanCyan)
                        ) {
                            Text(strings.configureValues, color = OceanCyan)
                        }
                        if (comparedFruits.size >= 2) {
                            Button(
                                onClick = { showCompareDialog = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MysticViolet,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier.testTag("open_compare_dialog_button")
                            ) {
                                Icon(Icons.Default.CompareArrows, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("${strings.compareMode} (${comparedFruits.size})")
                            }
                        }
                    }
                }
            }
        }

        if (comparedFruits.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (comparedFruits.size < 2) strings.selectToCompare else {
                            comparedFruits.joinToString(" vs ") { it.name }
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = OceanCyan,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = onClearCompare) {
                        Text(if (strings.isSpanish) "Limpiar" else "Clear", color = TextSecondary)
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(strings.searchPlaceholder) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TreasureGold) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear", tint = TextSecondary)
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedRarity == null,
                            onClick = { selectedRarity = null },
                            label = { Text(strings.allRarities) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = TreasureGold,
                                selectedLabelColor = ObsidianBg
                            )
                        )
                    }
                    items(FruitRarity.entries) { rarity ->
                        val rc = rarityColor(rarity)
                        FilterChip(
                            selected = selectedRarity == rarity,
                            onClick = { selectedRarity = if (selectedRarity == rarity) null else rarity },
                            label = { Text(rarity.label(strings.isSpanish)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = rc,
                                selectedLabelColor = ObsidianBg
                            )
                        )
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val sortOpts = listOf(
                        0 to (if (strings.isSpanish) "Mayor Valor" else "Top Value"),
                        1 to (if (strings.isSpanish) "Mayor Beli" else "Top Beli"),
                        2 to strings.sortByName
                    )
                    items(sortOpts) { (idx, lbl) ->
                        FilterChip(
                            selected = sortMode == idx,
                            onClick = { sortMode = idx },
                            label = { Text(lbl) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MysticViolet,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }
        }

        items(filteredFruits, key = { "trade_${it.id}" }) { fruit ->
            val isCompared = fruit.id in comparedIds
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { editingFruit = fruit },
                colors = CardDefaults.cardColors(
                    containerColor = if (isCompared) AbyssalCardElevated else AbyssalCard
                ),
                border = BorderStroke(
                    1.dp,
                    if (isCompared) MysticViolet else AbyssalBorder
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = isCompared,
                        onCheckedChange = { onToggleCompare(fruit.id) },
                        colors = CheckboxDefaults.colors(
                            checkedColor = MysticViolet,
                            uncheckedColor = TextMuted
                        )
                    )
                    FruitImageAvatar(
                        imageUrl = fruit.imageUrl,
                        fruitName = fruit.name,
                        rarity = fruit.rarity,
                        size = 46.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = fruit.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White
                            )
                            RarityChip(rarity = fruit.rarity, isSpanish = strings.isSpanish)
                        }
                        Text(
                            text = "${strings.totalValue}: ${fruit.tradeValue?.let { formatNumber(it) } ?: strings.notAvailable}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (fruit.tradeValue != null) TreasureGold else TextMuted
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "Beli: ${formatBeli(fruit.beliPrice)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            if (!fruit.demand.isNullOrBlank()) {
                                Text(
                                    text = "${if (strings.isSpanish) "Demanda" else "Demand"}: ${fruit.demand}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OceanCyan
                                )
                            }
                            if (!fruit.trend.isNullOrBlank()) {
                                Text(
                                    text = "${if (strings.isSpanish) "Tendencia" else "Trend"}: ${fruit.trend}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = StockEmerald
                                )
                            }
                        }
                    }
                    IconButton(
                        onClick = { editingFruit = fruit },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit value",
                            tint = TreasureGold
                        )
                    }
                }
            }
        }
    }

    editingFruit?.let { target ->
        EditTradeValueDialog(
            fruit = target,
            isSpanish = strings.isSpanish,
            onDismiss = { editingFruit = null },
            onSave = { valNum, demand, trend ->
                onSaveCustomValue(target, valNum, demand, trend)
                editingFruit = null
            }
        )
    }

    if (showCompareDialog && comparedFruits.size >= 2) {
        CompareFruitsDialog(
            fruits = comparedFruits,
            strings = strings,
            onDismiss = { showCompareDialog = false }
        )
    }
}

@Composable
private fun EditTradeValueDialog(
    fruit: BloxFruit,
    isSpanish: Boolean,
    onDismiss: () -> Unit,
    onSave: (Long, String, String) -> Unit
) {
    var valueText by remember { mutableStateOf(fruit.tradeValue?.toString() ?: "") }
    var demandText by remember { mutableStateOf(fruit.demand ?: "Medium") }
    var trendText by remember { mutableStateOf(fruit.trend ?: "Stable") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AbyssalCard,
        title = {
            Text(
                text = "${if (isSpanish) "Configurar valor" else "Set Value"}: ${fruit.name}",
                color = TreasureGold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = valueText,
                    onValueChange = { valueText = it.filter { ch -> ch.isDigit() } },
                    label = { Text(if (isSpanish) "Valor de Trading" else "Trading Value") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = demandText,
                    onValueChange = { demandText = it.take(30) },
                    label = { Text(if (isSpanish) "Demanda (ej. High, Medium)" else "Demand (e.g. High, Medium)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = trendText,
                    onValueChange = { trendText = it.take(30) },
                    label = { Text(if (isSpanish) "Tendencia (ej. Rising, Stable)" else "Trend (e.g. Rising, Stable)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsed = valueText.toLongOrNull() ?: 0L
                    onSave(parsed, demandText, trendText)
                },
                colors = ButtonDefaults.buttonColors(containerColor = TreasureGold, contentColor = ObsidianBg)
            ) {
                Text(if (isSpanish) "Guardar" else "Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isSpanish) "Cancelar" else "Cancel")
            }
        }
    )
}

@Composable
private fun CompareFruitsDialog(
    fruits: List<BloxFruit>,
    strings: AppStrings,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AbyssalCard,
        title = {
            Text(strings.compareMode, color = TreasureGold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                fruits.forEach { f ->
                    Surface(
                        color = AbyssalCardElevated,
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, AbyssalBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(f.name, style = MaterialTheme.typography.titleSmall, color = Color.White)
                            Text(
                                text = "${strings.totalValue}: ${f.tradeValue?.let { formatNumber(it) } ?: strings.notAvailable}",
                                style = MaterialTheme.typography.labelMedium,
                                color = TreasureGold
                            )
                            Text(
                                text = "Beli: ${formatBeli(f.beliPrice)} • ${f.rarity.label(strings.isSpanish)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Text(
                                text = "${if (strings.isSpanish) "Demanda" else "Demand"}: ${f.demand ?: "—"} • ${if (strings.isSpanish) "Tendencia" else "Trend"}: ${f.trend ?: "—"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = OceanCyan
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = TreasureGold, contentColor = ObsidianBg)
            ) {
                Text("OK")
            }
        }
    )
}
