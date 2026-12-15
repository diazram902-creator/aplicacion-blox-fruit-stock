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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.BloxFruit
import com.example.i18n.AppStrings
import com.example.ui.TradeOfferState
import com.example.ui.components.FruitImageAvatar
import com.example.ui.components.RarityChip
import com.example.ui.components.formatBeli
import com.example.ui.components.formatNumber
import com.example.ui.theme.AbyssalBorder
import com.example.ui.theme.AbyssalCard
import com.example.ui.theme.AbyssalCardElevated
import com.example.ui.theme.MysticViolet
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OceanCyan
import com.example.ui.theme.StockEmerald
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TreasureGold
import com.example.ui.theme.WarningAmber

import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TradeCalculatorScreen(
    allFruits: List<BloxFruit>,
    fallbackFruits: List<BloxFruit> = emptyList(),
    tradeOffer: TradeOfferState,
    strings: AppStrings,
    onAddPlayerOne: (BloxFruit) -> Unit,
    onRemovePlayerOne: (Int) -> Unit,
    onAddPlayerTwo: (BloxFruit) -> Unit,
    onRemovePlayerTwo: (Int) -> Unit,
    onClearAll: () -> Unit,
    onSwapSides: () -> Unit = {},
    onPublishTrade: ((offered: List<String>, wanted: List<String>) -> Unit)? = null
) {
    var pickingForPlayer by remember { mutableStateOf<Int?>(null) }
    val selectableFruits = remember(allFruits, fallbackFruits) {
        allFruits.ifEmpty { fallbackFruits }
    }

    val p1HasAllTradeValues = tradeOffer.playerOneFruits.isNotEmpty() &&
        tradeOffer.playerOneFruits.all { it.tradeValue != null }
    val p2HasAllTradeValues = tradeOffer.playerTwoFruits.isNotEmpty() &&
        tradeOffer.playerTwoFruits.all { it.tradeValue != null }

    val p1TradeTotal = tradeOffer.playerOneFruits.sumOf { it.tradeValue ?: 0L }
    val p2TradeTotal = tradeOffer.playerTwoFruits.sumOf { it.tradeValue ?: 0L }
    val p1BeliTotal = tradeOffer.playerOneFruits.sumOf { it.beliPrice }
    val p2BeliTotal = tradeOffer.playerTwoFruits.sumOf { it.beliPrice }

    val useTradeValue = p1HasAllTradeValues && p2HasAllTradeValues && (p1TradeTotal > 0L || p2TradeTotal > 0L)
    val metricOne = if (useTradeValue) p1TradeTotal else p1BeliTotal
    val metricTwo = if (useTradeValue) p2TradeTotal else p2BeliTotal

    val verdictText = when {
        tradeOffer.playerOneFruits.isEmpty() && tradeOffer.playerTwoFruits.isEmpty() -> {
            if (strings.isSpanish) "Añade frutas para calcular el intercambio" else "Add fruits to calculate the trade"
        }
        metricTwo > metricOne -> strings.winnerYou
        metricOne > metricTwo -> strings.winnerThem
        else -> strings.winnerFair
    }

    val verdictColor = when {
        metricTwo > metricOne -> StockEmerald
        metricOne > metricTwo -> WarningAmber
        else -> OceanCyan
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("trade_calculator_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = AbyssalCardElevated),
                border = BorderStroke(1.5.dp, verdictColor.copy(alpha = 0.65f)),
                shape = MaterialTheme.shapes.large
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.SwapHoriz, contentDescription = null, tint = verdictColor)
                            Text(
                                text = verdictText,
                                style = MaterialTheme.typography.titleMedium,
                                color = verdictColor
                            )
                        }
                        Row {
                            IconButton(onClick = onSwapSides, modifier = Modifier.testTag("swap_trade_sides_button")) {
                                Icon(Icons.Default.SwapVert, contentDescription = strings.swapSides, tint = OceanCyan)
                            }
                            IconButton(onClick = onClearAll, modifier = Modifier.testTag("clear_trade_button")) {
                                Icon(Icons.Default.DeleteSweep, contentDescription = "Clear", tint = TextSecondary)
                            }
                        }
                    }

                    Text(
                        text = if (useTradeValue) {
                            if (strings.isSpanish) "Comparando por Valor de Trading configurado" else "Comparing by configured Trading Value"
                        } else {
                            if (strings.isSpanish) "Comparando por Precio Beli oficial de la API" else "Comparing by official API Beli Price"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )

                    val diff = kotlin.math.abs(metricTwo - metricOne)
                    Text(
                        text = if (strings.isSpanish) {
                            "Diferencia: ${formatNumber(diff)}"
                        } else {
                            "Difference: ${formatNumber(diff)}"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = TreasureGold
                    )

                    if (p1BeliTotal > 0L && p2BeliTotal > 0L) {
                        val maxBeli = maxOf(p1BeliTotal, p2BeliTotal)
                        val minBeli = minOf(p1BeliTotal, p2BeliTotal)
                        val pctGap = ((maxBeli - minBeli) * 100.0 / maxBeli.toDouble())
                        val isWithin40 = pctGap <= 40.0
                        val pctLabel = String.format(Locale.US, "%.1f", pctGap).removeSuffix(".0")
                        val neededBeli = kotlin.math.ceil(maxBeli * 0.60 - minBeli).toLong().coerceAtLeast(0L)
                        val ruleColor = if (isWithin40) StockEmerald else com.example.ui.theme.OutOfStockCrimson
                        Surface(
                            color = ruleColor.copy(alpha = 0.14f),
                            shape = MaterialTheme.shapes.small,
                            border = BorderStroke(1.dp, ruleColor.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = if (isWithin40) {
                                    if (strings.isSpanish) {
                                        "Regla del 40%: Aceptable en el juego ($pctLabel% dif. Beli)"
                                    } else {
                                        "40% Rule: Valid in-game ($pctLabel% Beli diff)"
                                    }
                                } else {
                                    if (strings.isSpanish) {
                                        "Regla del 40%: Bloqueado ($pctLabel% dif.) • Faltan ${formatBeli(neededBeli)} en el lado menor"
                                    } else {
                                        "40% Rule: Blocked ($pctLabel% diff) • Add ${formatBeli(neededBeli)} to smaller side"
                                    }
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = ruleColor,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 7.dp)
                            )
                        }
                    }

                    if (onPublishTrade != null &&
                        tradeOffer.playerOneFruits.isNotEmpty() &&
                        tradeOffer.playerTwoFruits.isNotEmpty()
                    ) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Button(
                            onClick = {
                                onPublishTrade(
                                    tradeOffer.playerOneFruits.map { it.name },
                                    tradeOffer.playerTwoFruits.map { it.name }
                                )
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = TreasureGold,
                                contentColor = ObsidianBg
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("publish_from_calc_button")
                        ) {
                            Icon(Icons.Default.Public, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(strings.publishFromCalculator)
                        }
                    }
                }
            }
        }

        item {
            PlayerOfferCard(
                title = strings.playerOneOffer,
                fruits = tradeOffer.playerOneFruits,
                tradeTotal = p1TradeTotal,
                beliTotal = p1BeliTotal,
                accentColor = TreasureGold,
                strings = strings,
                onAddClick = { pickingForPlayer = 1 },
                onRemoveFruit = onRemovePlayerOne,
                testTagPrefix = "p1"
            )
        }

        item {
            PlayerOfferCard(
                title = strings.playerTwoOffer,
                fruits = tradeOffer.playerTwoFruits,
                tradeTotal = p2TradeTotal,
                beliTotal = p2BeliTotal,
                accentColor = MysticViolet,
                strings = strings,
                onAddClick = { pickingForPlayer = 2 },
                onRemoveFruit = onRemovePlayerTwo,
                testTagPrefix = "p2"
            )
        }
    }

    if (pickingForPlayer != null) {
        var search by remember { mutableStateOf("") }
        val filtered = remember(selectableFruits, search) {
            val q = search.trim().lowercase()
            selectableFruits.filter { q.isBlank() || it.name.lowercase().contains(q) }
        }
        ModalBottomSheet(
            onDismissRequest = { pickingForPlayer = null },
            containerColor = AbyssalCard
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (strings.isSpanish) "Seleccionar fruta" else "Select fruit",
                    style = MaterialTheme.typography.titleLarge,
                    color = TreasureGold
                )
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text(strings.searchPlaceholder) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyColumn(
                    modifier = Modifier.height(360.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filtered, key = { "pick_${it.id}" }) { fruit ->
                        Surface(
                            color = AbyssalCardElevated,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (pickingForPlayer == 1) onAddPlayerOne(fruit)
                                    else onAddPlayerTwo(fruit)
                                    pickingForPlayer = null
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                FruitImageAvatar(
                                    imageUrl = fruit.imageUrl,
                                    fruitName = fruit.name,
                                    rarity = fruit.rarity,
                                    size = 40.dp
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(fruit.name, style = MaterialTheme.typography.titleSmall, color = Color.White)
                                    Text(
                                        text = "Beli: ${formatBeli(fruit.beliPrice)}" +
                                            (fruit.tradeValue?.let { " • Trade: ${formatNumber(it)}" } ?: ""),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                                RarityChip(rarity = fruit.rarity, isSpanish = strings.isSpanish)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayerOfferCard(
    title: String,
    fruits: List<BloxFruit>,
    tradeTotal: Long,
    beliTotal: Long,
    accentColor: Color,
    strings: AppStrings,
    onAddClick: () -> Unit,
    onRemoveFruit: (Int) -> Unit,
    testTagPrefix: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = AbyssalCard),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.5f)),
        shape = MaterialTheme.shapes.large
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = accentColor)
                Text("${fruits.size}/4", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            }

            fruits.forEachIndexed { index, fruit ->
                Surface(
                    color = AbyssalCardElevated,
                    shape = MaterialTheme.shapes.small,
                    border = BorderStroke(1.dp, AbyssalBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FruitImageAvatar(
                            imageUrl = fruit.imageUrl,
                            fruitName = fruit.name,
                            rarity = fruit.rarity,
                            size = 38.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(fruit.name, style = MaterialTheme.typography.titleSmall, color = Color.White)
                            Text(
                                text = "Beli: ${formatBeli(fruit.beliPrice)}" +
                                    (fruit.tradeValue?.let { " • Trade: ${formatNumber(it)}" } ?: ""),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        IconButton(onClick = { onRemoveFruit(index) }) {
                            Icon(Icons.Default.Close, contentDescription = "Remove", tint = TextSecondary)
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${strings.totalBeli}: ${formatBeli(beliTotal)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = OceanCyan
                )
                Text(
                    text = "${strings.totalValue}: ${if (tradeTotal > 0) formatNumber(tradeTotal) else "—"}",
                    style = MaterialTheme.typography.labelMedium,
                    color = TreasureGold
                )
            }

            OutlinedButton(
                onClick = onAddClick,
                enabled = fruits.size < 4,
                border = BorderStroke(1.dp, accentColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("${testTagPrefix}_add_fruit_button")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, tint = accentColor)
                Spacer(modifier = Modifier.width(6.dp))
                Text(strings.addFruit, color = accentColor)
            }
        }
    }
}
