package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.StockHistoryEntry
import com.example.data.model.UiState
import com.example.i18n.AppStrings
import com.example.ui.theme.AbyssalBorder
import com.example.ui.theme.AbyssalCard
import com.example.ui.theme.MysticViolet
import com.example.ui.theme.OutOfStockCrimson
import com.example.ui.theme.StockEmerald
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TreasureGold
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HistoryScreen(
    historyState: UiState<List<StockHistoryEntry>>,
    strings: AppStrings
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("history_screen")
    ) {
        when (historyState) {
            UiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = TreasureGold)
                }
            }
            is UiState.Error -> {
                Text(
                    text = historyState.message,
                    color = OutOfStockCrimson,
                    modifier = Modifier.padding(16.dp)
                )
            }
            is UiState.Success -> {
                val list = historyState.data
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.History, contentDescription = null, tint = StockEmerald)
                            Text(
                                text = "${strings.navHistory} (${list.size})",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                        }
                    }
                    if (list.isEmpty()) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = AbyssalCard),
                                border = BorderStroke(1.dp, AbyssalBorder)
                            ) {
                                Text(
                                    text = if (strings.isSpanish) {
                                        "El historial registrará automáticamente cada rotación de stock observada."
                                    } else {
                                        "History automatically logs each live stock rotation observed."
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    } else {
                        items(list, key = { it.id }) { entry ->
                            val dateStr = entry.recordedAt?.toDate()?.let {
                                SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(it)
                            } ?: entry.apiUpdatedAt

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = AbyssalCard),
                                border = BorderStroke(1.dp, AbyssalBorder)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = dateStr.ifBlank { "Snapshot" },
                                            style = MaterialTheme.typography.titleSmall,
                                            color = TreasureGold
                                        )
                                        Text(
                                            text = entry.sourceStatus.uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = StockEmerald
                                        )
                                    }

                                    if (entry.normalFruits.isNotEmpty()) {
                                        Text(
                                            text = "Normal (${entry.normalFruits.size})",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = TextSecondary
                                        )
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            entry.normalFruits.forEach { name ->
                                                HistoryChip(name = name, color = TreasureGold)
                                            }
                                        }
                                    }

                                    if (entry.mirageFruits.isNotEmpty()) {
                                        Text(
                                            text = "Mirage (${entry.mirageFruits.size})",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = TextSecondary
                                        )
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            entry.mirageFruits.forEach { name ->
                                                HistoryChip(name = name, color = MysticViolet)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryChip(name: String, color: Color) {
    Surface(
        color = color.copy(alpha = 0.14f),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.4f))
    ) {
        Text(
            text = name,
            color = color,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
