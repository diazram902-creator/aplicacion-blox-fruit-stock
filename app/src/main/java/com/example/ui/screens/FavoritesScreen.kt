package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.BloxFruit
import com.example.data.model.UserPreferences
import com.example.i18n.AppStrings
import com.example.ui.components.FruitCard
import com.example.ui.theme.AbyssalBorder
import com.example.ui.theme.AbyssalCard
import com.example.ui.theme.OceanCyan
import com.example.ui.theme.OutOfStockCrimson
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TreasureGold

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FavoritesScreen(
    allFruits: List<BloxFruit>,
    prefs: UserPreferences,
    strings: AppStrings,
    onSelectFruit: (BloxFruit) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onToggleAlert: (String) -> Unit,
    onEnableAlertsForFavorites: () -> Unit = {},
    onClearAllAlerts: () -> Unit = {},
    onShareFavorites: () -> Unit = {}
) {
    val favoriteSet = prefs.favoriteFruits.map { it.lowercase() }.toSet()
    val alertSet = prefs.alertFruits.map { it.lowercase() }.toSet()

    val favoriteFruits = allFruits.filter { it.name.lowercase() in favoriteSet }
    val alertedFruits = allFruits.filter { it.name.lowercase() in alertSet }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("favorites_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Favorite, contentDescription = null, tint = Color(0xFFF43F5E))
                    Text(
                        text = "${strings.navFavorites} (${favoriteFruits.size})",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (favoriteFruits.isNotEmpty()) {
                        FilterChip(
                            selected = false,
                            onClick = onEnableAlertsForFavorites,
                            leadingIcon = {
                                Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = TreasureGold, modifier = Modifier.size(16.dp))
                            },
                            label = {
                                Text(if (strings.isSpanish) "Alertar mis favoritas" else "Alert all favorites")
                            },
                            colors = FilterChipDefaults.filterChipColors(labelColor = TreasureGold)
                        )
                        FilterChip(
                            selected = false,
                            onClick = onShareFavorites,
                            leadingIcon = {
                                Icon(Icons.Default.Share, contentDescription = null, tint = OceanCyan, modifier = Modifier.size(16.dp))
                            },
                            label = {
                                Text(if (strings.isSpanish) "Compartir lista" else "Share list")
                            },
                            colors = FilterChipDefaults.filterChipColors(labelColor = OceanCyan)
                        )
                    }
                    if (prefs.alertFruits.isNotEmpty()) {
                        FilterChip(
                            selected = false,
                            onClick = onClearAllAlerts,
                            leadingIcon = {
                                Icon(Icons.Default.DeleteSweep, contentDescription = null, tint = OutOfStockCrimson, modifier = Modifier.size(16.dp))
                            },
                            label = {
                                Text(if (strings.isSpanish) "Limpiar alertas" else "Clear alerts")
                            },
                            colors = FilterChipDefaults.filterChipColors(labelColor = OutOfStockCrimson)
                        )
                    }
                }
            }
        }

        if (favoriteFruits.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = AbyssalCard),
                    border = BorderStroke(1.dp, AbyssalBorder)
                ) {
                    Text(
                        text = if (strings.isSpanish) {
                            "Aún no tienes frutas favoritas. Toca el corazón en cualquier fruta para guardarla en tu cuenta."
                        } else {
                            "No favorite fruits yet. Tap the heart icon on any fruit to save it to your account."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(favoriteFruits, key = { "fav_${it.id}" }) { fruit ->
                FruitCard(
                    fruit = fruit,
                    isFavorite = true,
                    isAlertActive = fruit.name.lowercase() in alertSet,
                    strings = strings,
                    onToggleFavorite = { onToggleFavorite(fruit.name) },
                    onToggleAlert = { onToggleAlert(fruit.name) },
                    onClick = { onSelectFruit(fruit) }
                )
            }
        }

        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = TreasureGold)
                Text(
                    text = if (strings.isSpanish) {
                        "Alertas activas (${prefs.alertFruits.size})"
                    } else {
                        "Active Fruit Alerts (${prefs.alertFruits.size})"
                    },
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
            }
        }

        if (alertedFruits.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = AbyssalCard),
                    border = BorderStroke(1.dp, AbyssalBorder)
                ) {
                    Text(
                        text = if (strings.isSpanish) {
                            if (prefs.alertFruits.isEmpty()) {
                                "Toca la campana en cualquier fruta para activar la alarma con vibración cuando aparezca en stock."
                            } else {
                                "Alertas configuradas: ${prefs.alertFruits.joinToString(", ")}"
                            }
                        } else {
                            if (prefs.alertFruits.isEmpty()) {
                                "Tap the bell icon on any fruit to trigger an alarm & vibration when it appears in stock."
                            } else {
                                "Configured alerts: ${prefs.alertFruits.joinToString(", ")}"
                            }
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(alertedFruits, key = { "alert_${it.id}" }) { fruit ->
                FruitCard(
                    fruit = fruit,
                    isFavorite = fruit.name.lowercase() in favoriteSet,
                    isAlertActive = true,
                    strings = strings,
                    onToggleFavorite = { onToggleFavorite(fruit.name) },
                    onToggleAlert = { onToggleAlert(fruit.name) },
                    onClick = { onSelectFruit(fruit) }
                )
            }
        }
    }
}
