package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.BloxFruit
import com.example.data.model.StockConnectionStatus
import com.example.data.model.StockSnapshot
import com.example.data.model.UserPreferences
import com.example.i18n.AppStrings
import com.example.ui.CountdownTimers
import com.example.ui.components.ActiveAlarmBanner
import com.example.ui.components.ConnectionStatusBanner
import com.example.ui.components.CountdownTimerCard
import com.example.ui.components.FruitCard
import com.example.ui.components.FruitImageAvatar
import com.example.ui.components.RarityChip
import com.example.ui.components.formatBeli
import com.example.ui.theme.AbyssalBorder
import com.example.ui.theme.AbyssalCard
import com.example.ui.theme.AbyssalCardElevated
import com.example.ui.theme.MysticViolet
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OceanCyan
import com.example.ui.theme.StockEmerald
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TreasureGold

@Composable
fun HomeScreen(
    snapshot: StockSnapshot,
    timers: CountdownTimers,
    prefs: UserPreferences,
    activeAlarmFruits: List<BloxFruit>,
    strings: AppStrings,
    autoRefreshSeconds: Long = 60L,
    onRefresh: () -> Unit,
    onStopAlarm: () -> Unit,
    onSendAlertEmail: (List<BloxFruit>) -> Unit,
    onShareStock: (() -> Unit)? = null,
    onSelectFruit: (BloxFruit) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onToggleAlert: (String) -> Unit,
    onNavigateRoute: (String) -> Unit
) {
    val favoriteSet = prefs.favoriteFruits.map { it.lowercase() }.toSet()
    val alertSet = prefs.alertFruits.map { it.lowercase() }.toSet()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("home_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            HeroBannerCard(snapshot = snapshot, strings = strings)
        }

        if (activeAlarmFruits.isNotEmpty()) {
            item {
                ActiveAlarmBanner(
                    matchedFruits = activeAlarmFruits,
                    strings = strings,
                    onStopAlarm = onStopAlarm,
                    onSendEmail = { onSendAlertEmail(activeAlarmFruits) }
                )
            }
        }

        item {
            ConnectionStatusBanner(
                status = snapshot.status,
                lastSuccessEpochMs = snapshot.lastSuccessEpochMs,
                errorMessage = snapshot.errorMessage,
                strings = strings,
                onRefresh = onRefresh,
                onConfigureApi = { onNavigateRoute("settings") },
                onOpenFruityBlox = { onNavigateRoute("fruityblox_web") }
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CountdownTimerCard(
                    title = strings.nextNormalUpdate,
                    remainingSeconds = timers.normalRemainingSec,
                    totalSeconds = prefs.normalIntervalHours.coerceIn(1L, 24L) * 3600L,
                    accentColor = TreasureGold,
                    subtitle = "${prefs.normalIntervalHours}h UTC • ${autoRefreshSeconds}s",
                    modifier = Modifier.weight(1f)
                )
                CountdownTimerCard(
                    title = strings.nextMirageUpdate,
                    remainingSeconds = timers.mirageRemainingSec,
                    totalSeconds = prefs.mirageIntervalHours.coerceIn(1L, 24L) * 3600L,
                    accentColor = MysticViolet,
                    subtitle = "${prefs.mirageIntervalHours}h UTC • Mirage",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (prefs.eventTargetEpochMs > 0L || prefs.eventLabel.isNotBlank()) {
            item {
                CountdownTimerCard(
                    title = "${strings.nextEvent}: ${prefs.eventLabel}",
                    remainingSeconds = timers.eventRemainingSec,
                    totalSeconds = 3600L,
                    accentColor = OceanCyan,
                    subtitle = if (timers.eventRemainingSec > 0L) {
                        if (strings.isSpanish) "Cuenta regresiva de evento configurada" else "Configured event countdown"
                    } else {
                        if (strings.isSpanish) "Configura la hora del evento en Configuración" else "Configure event schedule in Settings"
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Quick Actions Grid
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    QuickActionPill(
                        icon = Icons.Default.Public,
                        label = strings.navFruityBloxWeb,
                        color = TreasureGold,
                        onClick = { onNavigateRoute("fruityblox_web") }
                    )
                }
                item {
                    QuickActionPill(
                        icon = Icons.Default.Inventory2,
                        label = strings.navAllFruits,
                        color = OceanCyan,
                        onClick = { onNavigateRoute("all_fruits") }
                    )
                }
                item {
                    QuickActionPill(
                        icon = Icons.Default.TrendingUp,
                        label = strings.navTradingValues,
                        color = MysticViolet,
                        onClick = { onNavigateRoute("trading_values") }
                    )
                }
                item {
                    QuickActionPill(
                        icon = Icons.AutoMirrored.Filled.Chat,
                        label = strings.navCommunityTrades,
                        color = TreasureGold,
                        onClick = { onNavigateRoute("community_trades") }
                    )
                }
                item {
                    QuickActionPill(
                        icon = Icons.Default.Casino,
                        label = strings.navBloxTools,
                        color = OceanCyan,
                        onClick = { onNavigateRoute("blox_tools") }
                    )
                }
                item {
                    QuickActionPill(
                        icon = Icons.Default.Calculate,
                        label = strings.navCalculator,
                        color = TreasureGold,
                        onClick = { onNavigateRoute("calculator") }
                    )
                }
                if (onShareStock != null) {
                    item {
                        QuickActionPill(
                            icon = Icons.Default.Share,
                            label = strings.shareStock,
                            color = com.example.ui.theme.StockEmerald,
                            onClick = onShareStock
                        )
                    }
                }
                item {
                    QuickActionPill(
                        icon = Icons.Default.Favorite,
                        label = strings.navFavorites,
                        color = Color(0xFFF43F5E),
                        onClick = { onNavigateRoute("favorites") }
                    )
                }
                item {
                    QuickActionPill(
                        icon = Icons.Default.History,
                        label = strings.navHistory,
                        color = Color(0xFF10B981),
                        onClick = { onNavigateRoute("history") }
                    )
                }
            }
        }

        // Live Stock Insights Strip
        item {
            val normalBeliTotal = snapshot.normalFruits.sumOf { it.beliPrice }
            val favsInStock = snapshot.allFruits.count { f ->
                f.isAvailableAnywhere && f.name.lowercase() in favoriteSet
            }
            val topRarity = snapshot.normalFruits.maxByOrNull { it.rarity.order }?.rarity?.label(strings.isSpanish) ?: "—"
            Card(
                colors = CardDefaults.cardColors(containerColor = AbyssalCard),
                border = BorderStroke(1.dp, AbyssalBorder),
                shape = MaterialTheme.shapes.medium
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (strings.isSpanish) "Total Stock Normal" else "Normal Stock Beli",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Text(
                            text = formatBeli(normalBeliTotal),
                            style = MaterialTheme.typography.titleSmall,
                            color = TreasureGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (strings.isSpanish) "Máx. Rareza" else "Top Rarity",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Text(
                            text = topRarity,
                            style = MaterialTheme.typography.titleSmall,
                            color = MysticViolet,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = if (strings.isSpanish) "Favs en Stock" else "Favs in Stock",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Text(
                            text = "$favsInStock",
                            style = MaterialTheme.typography.titleSmall,
                            color = if (favsInStock > 0) StockEmerald else OceanCyan,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Best Fruit in Stock Highlight Card
        val bestInStock = (snapshot.normalFruits + snapshot.mirageFruits)
            .distinctBy { it.id }
            .maxWithOrNull(compareBy<BloxFruit> { it.rarity.order }.thenBy { it.beliPrice })
        if (bestInStock != null) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectFruit(bestInStock) }
                        .testTag("best_in_stock_card"),
                    colors = CardDefaults.cardColors(containerColor = AbyssalCardElevated),
                    border = BorderStroke(1.dp, TreasureGold.copy(alpha = 0.55f)),
                    shape = MaterialTheme.shapes.large
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        FruitImageAvatar(
                            imageUrl = bestInStock.imageUrl,
                            fruitName = bestInStock.name,
                            rarity = bestInStock.rarity,
                            size = 52.dp
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = TreasureGold,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = if (strings.isSpanish) "DESTACADA EN STOCK" else "TOP PICK IN STOCK",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TreasureGold,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = bestInStock.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = buildString {
                                    append(formatBeli(bestInStock.beliPrice))
                                    if (bestInStock.inNormalStock && bestInStock.inMirageStock) {
                                        append(if (strings.isSpanish) " • Normal + Mirage" else " • Normal + Mirage")
                                    } else if (bestInStock.inNormalStock) {
                                        append(" • Blox Dealer")
                                    } else {
                                        append(" • Mirage Dealer")
                                    }
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = OceanCyan
                            )
                        }
                        RarityChip(rarity = bestInStock.rarity, isSpanish = strings.isSpanish)
                    }
                }
            }
        }

        // Normal Stock Section
        item {
            SectionHeader(
                icon = Icons.Default.Storefront,
                title = strings.dealerNormal,
                count = snapshot.normalFruits.size,
                accent = TreasureGold,
                actionLabel = strings.navCurrentStock,
                onAction = { onNavigateRoute("current_stock") }
            )
        }

        if (snapshot.status == StockConnectionStatus.CONNECTING && snapshot.allFruits.isEmpty()) {
            item {
                LoadingStockCard(strings = strings)
            }
        } else if (snapshot.normalFruits.isEmpty()) {
            item {
                EmptyDealerCard(
                    message = if (strings.isSpanish) {
                        "No se encontraron frutas disponibles en el Blox Fruit Dealer en este momento."
                    } else {
                        "No fruits currently returned in Blox Fruit Dealer stock."
                    }
                )
            }
        } else {
            items(snapshot.normalFruits, key = { "normal_${it.id}" }) { fruit ->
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

        // Advanced / Mirage Stock Section
        item {
            SectionHeader(
                icon = Icons.Default.AutoAwesome,
                title = strings.dealerMirage,
                count = snapshot.mirageFruits.size,
                accent = MysticViolet,
                actionLabel = strings.navCurrentStock,
                onAction = { onNavigateRoute("current_stock") }
            )
        }

        if (snapshot.mirageFruits.isEmpty()) {
            item {
                EmptyDealerCard(
                    message = if (strings.isSpanish) {
                        "No hay frutas reportadas en el Advanced Fruit Dealer en esta rotación."
                    } else {
                        "No fruits reported in Advanced Fruit Dealer for this rotation."
                    }
                )
            }
        } else {
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(snapshot.mirageFruits, key = { "mirage_${it.id}" }) { fruit ->
                        MirageCompactCard(
                            fruit = fruit,
                            isSpanish = strings.isSpanish,
                            onClick = { onSelectFruit(fruit) }
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun HeroBannerCard(
    snapshot: StockSnapshot,
    strings: AppStrings
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(168.dp),
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, TreasureGold.copy(alpha = 0.45f))
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_banner_1796811998573),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                ObsidianBg.copy(alpha = 0.92f),
                                ObsidianBg.copy(alpha = 0.55f),
                                Color.Transparent
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    color = TreasureGold.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, TreasureGold.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = if (strings.isSpanish) "RASTREADOR EN VIVO" else "LIVE TRACKER",
                        color = TreasureGold,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Column {
                    Text(
                        text = strings.appTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (strings.isSpanish) {
                            "${snapshot.normalFruits.size} Normal • ${snapshot.mirageFruits.size} Avanzado • ${snapshot.allFruits.size} Catálogo"
                        } else {
                            "${snapshot.normalFruits.size} Normal • ${snapshot.mirageFruits.size} Advanced • ${snapshot.allFruits.size} Catalog"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickActionPill(
    icon: ImageVector,
    label: String,
    color: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        color = AbyssalCard,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
            Text(text = label, style = MaterialTheme.typography.labelLarge, color = Color.White)
        }
    }
}

@Composable
private fun SectionHeader(
    icon: ImageVector,
    title: String,
    count: Int,
    accent: Color,
    actionLabel: String,
    onAction: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "$title ($count)",
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        TextButton(onClick = onAction) {
            Text(text = actionLabel, color = accent, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun MirageCompactCard(
    fruit: BloxFruit,
    isSpanish: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(176.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = AbyssalCardElevated),
        border = BorderStroke(1.dp, MysticViolet.copy(alpha = 0.55f)),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FruitImageAvatar(
                    imageUrl = fruit.imageUrl,
                    fruitName = fruit.name,
                    rarity = fruit.rarity,
                    size = 44.dp
                )
                Column {
                    Text(
                        text = fruit.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    RarityChip(rarity = fruit.rarity, isSpanish = isSpanish)
                }
            }
            Text(
                text = formatBeli(fruit.beliPrice),
                style = MaterialTheme.typography.labelLarge,
                color = TreasureGold
            )
        }
    }
}

@Composable
private fun LoadingStockCard(strings: AppStrings) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = AbyssalCard),
        border = BorderStroke(1.dp, AbyssalBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                color = TreasureGold,
                strokeWidth = 2.5.dp
            )
            Text(
                text = strings.statusConnecting,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun EmptyDealerCard(message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = AbyssalCard),
        border = BorderStroke(1.dp, AbyssalBorder)
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            modifier = Modifier.padding(16.dp)
        )
    }
}
