package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.BloxFruit
import com.example.data.model.StockSnapshot
import com.example.data.model.UserPreferences
import com.example.i18n.AppStrings
import com.example.ui.components.ConnectionStatusBanner
import com.example.ui.components.FruitCard
import com.example.ui.theme.AbyssalCard
import com.example.ui.theme.MysticViolet
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OutOfStockCrimson
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TreasureGold

@Composable
fun CurrentStockScreen(
    snapshot: StockSnapshot,
    prefs: UserPreferences,
    strings: AppStrings,
    onRefresh: () -> Unit,
    onSelectFruit: (BloxFruit) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onToggleAlert: (String) -> Unit,
    onConfigureApi: (() -> Unit)? = null,
    onOpenFruityBlox: (() -> Unit)? = null,
    onShareStock: (() -> Unit)? = null
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val favoriteSet = prefs.favoriteFruits.map { it.lowercase() }.toSet()
    val alertSet = prefs.alertFruits.map { it.lowercase() }.toSet()

    val displayedFruits = when (selectedTab) {
        0 -> snapshot.normalFruits
        1 -> snapshot.mirageFruits
        else -> snapshot.allFruits.filter { !it.isAvailableAnywhere }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("current_stock_screen")
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ConnectionStatusBanner(
                    status = snapshot.status,
                    lastSuccessEpochMs = snapshot.lastSuccessEpochMs,
                    errorMessage = snapshot.errorMessage,
                    strings = strings,
                    onRefresh = onRefresh,
                    onConfigureApi = onConfigureApi,
                    onOpenFruityBlox = onOpenFruityBlox
                )
            }

            if (onOpenFruityBlox != null || onShareStock != null) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (onOpenFruityBlox != null) {
                            OutlinedButton(
                                onClick = onOpenFruityBlox,
                                border = BorderStroke(1.dp, TreasureGold.copy(alpha = 0.65f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("open_fruityblox_stock_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Public,
                                    contentDescription = null,
                                    tint = TreasureGold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "FruityBlox",
                                    color = TreasureGold,
                                    maxLines = 1
                                )
                            }
                        }
                        if (onShareStock != null) {
                            OutlinedButton(
                                onClick = onShareStock,
                                border = BorderStroke(1.dp, com.example.ui.theme.OceanCyan.copy(alpha = 0.65f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("share_current_stock_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = null,
                                    tint = com.example.ui.theme.OceanCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = strings.shareStock,
                                    color = com.example.ui.theme.OceanCyan,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        label = {
                            Text("Normal (${snapshot.normalFruits.size})")
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = TreasureGold,
                            selectedLabelColor = ObsidianBg,
                            containerColor = AbyssalCard
                        ),
                        modifier = Modifier.testTag("stock_tab_normal")
                    )
                    FilterChip(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        label = {
                            Text("Mirage (${snapshot.mirageFruits.size})")
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MysticViolet,
                            selectedLabelColor = ObsidianBg,
                            containerColor = AbyssalCard
                        ),
                        modifier = Modifier.testTag("stock_tab_mirage")
                    )
                    FilterChip(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        label = {
                            val outCount = snapshot.allFruits.count { !it.isAvailableAnywhere }
                            Text("${strings.outOfStock} ($outCount)")
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = OutOfStockCrimson,
                            selectedLabelColor = MaterialTheme.colorScheme.onError,
                            containerColor = AbyssalCard
                        ),
                        modifier = Modifier.testTag("stock_tab_out")
                    )
                }
            }

            if (displayedFruits.isEmpty()) {
                item {
                    Text(
                        text = if (strings.isSpanish) {
                            "No hay frutas en esta categoría todavía."
                        } else {
                            "No fruits in this category yet."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        modifier = Modifier.padding(top = 16.dp)
                    )
                }
            } else {
                items(displayedFruits, key = { "${selectedTab}_${it.id}" }) { fruit ->
                    FruitCard(
                        fruit = fruit,
                        isFavorite = fruit.name.lowercase() in favoriteSet,
                        isAlertActive = fruit.name.lowercase() in alertSet,
                        strings = strings,
                        onToggleFavorite = { onToggleFavorite(fruit.name) },
                        onToggleAlert = { onToggleAlert(fruit.name) },
                        onClick = { onSelectFruit(fruit) }
                    )
                }
            }
        }
    }
}
