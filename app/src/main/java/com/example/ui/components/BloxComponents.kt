package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.model.BloxFruit
import com.example.data.model.FruitRarity
import com.example.data.model.StockConnectionStatus
import com.example.i18n.AppStrings
import com.example.ui.theme.AbyssalBorder
import com.example.ui.theme.AbyssalCard
import com.example.ui.theme.AbyssalCardElevated
import com.example.ui.theme.MysticViolet
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OceanCyan
import com.example.ui.theme.OutOfStockCrimson
import com.example.ui.theme.OutOfStockCrimsonBg
import com.example.ui.theme.RarityCommon
import com.example.ui.theme.RarityLegendary
import com.example.ui.theme.RarityMythical
import com.example.ui.theme.RarityRare
import com.example.ui.theme.RarityUncommon
import com.example.ui.theme.StockEmerald
import com.example.ui.theme.StockEmeraldBg
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TreasureGold
import com.example.ui.theme.WarningAmber
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun rarityColor(rarity: FruitRarity): Color = when (rarity) {
    FruitRarity.COMMON -> RarityCommon
    FruitRarity.UNCOMMON -> RarityUncommon
    FruitRarity.RARE -> RarityRare
    FruitRarity.LEGENDARY -> RarityLegendary
    FruitRarity.MYTHICAL -> RarityMythical
}

fun formatNumber(value: Long): String {
    return NumberFormat.getNumberInstance(Locale.US).format(value)
}

fun formatBeli(amount: Long): String {
    return if (amount <= 0L) "—" else "$${formatNumber(amount)}"
}

fun formatRobux(amount: Long): String {
    return if (amount <= 0L) "—" else "R$${formatNumber(amount)}"
}

fun formatDuration(totalSeconds: Long): String {
    val safe = totalSeconds.coerceAtLeast(0L)
    val hrs = safe / 3600L
    val mins = (safe % 3600L) / 60L
    val secs = safe % 60L
    return String.format(Locale.US, "%02d:%02d:%02d", hrs, mins, secs)
}

fun formatEpochDateTime(epochMs: Long?): String {
    if (epochMs == null || epochMs <= 0L) return "—"
    return SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()).format(Date(epochMs))
}

@Composable
fun FruitImageAvatar(
    imageUrl: String?,
    fruitName: String,
    rarity: FruitRarity,
    size: Dp = 54.dp
) {
    val accent = rarityColor(rarity)
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.radialGradient(
                    colors = listOf(accent.copy(alpha = 0.28f), AbyssalCardElevated)
                )
            )
            .border(1.5.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (!imageUrl.isNullOrBlank()) {
            val context = LocalContext.current
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(context)
                    .data(imageUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = fruitName,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(size - 4.dp)
                    .padding(3.dp)
                    .clip(RoundedCornerShape(10.dp)),
                loading = {
                    FruitFallbackBadge(fruitName = fruitName, accent = accent)
                },
                error = {
                    FruitFallbackBadge(fruitName = fruitName, accent = accent)
                }
            )
        } else {
            FruitFallbackBadge(fruitName = fruitName, accent = accent)
        }
    }
}

@Composable
private fun FruitFallbackBadge(fruitName: String, accent: Color) {
    Box(contentAlignment = Alignment.Center) {
        Image(
            painter = painterResource(id = R.drawable.img_mystic_fruit_orb_1796811998944),
            contentDescription = fruitName,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .alpha(0.35f)
        )
        Text(
            text = fruitName.take(2).uppercase(),
            style = MaterialTheme.typography.titleMedium,
            color = accent,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun RarityChip(rarity: FruitRarity, isSpanish: Boolean) {
    val color = rarityColor(rarity)
    Surface(
        color = color.copy(alpha = 0.16f),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.45f))
    ) {
        Text(
            text = rarity.label(isSpanish).uppercase(),
            color = color,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun StockStatusChip(inStock: Boolean, strings: AppStrings) {
    val bg = if (inStock) StockEmeraldBg else OutOfStockCrimsonBg
    val fg = if (inStock) StockEmerald else OutOfStockCrimson
    Surface(
        color = bg,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, fg.copy(alpha = 0.5f))
    ) {
        Text(
            text = if (inStock) strings.inStock else strings.outOfStock,
            color = fg,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FruitCard(
    fruit: BloxFruit,
    isFavorite: Boolean,
    isAlertActive: Boolean,
    strings: AppStrings,
    onToggleFavorite: () -> Unit,
    onToggleAlert: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rarityAccent = rarityColor(fruit.rarity)
    val borderColor by animateColorAsState(
        targetValue = if (fruit.isAvailableAnywhere) rarityAccent.copy(alpha = 0.65f) else AbyssalBorder,
        label = "fruit_card_border"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("fruit_card_${fruit.id}")
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (fruit.isAvailableAnywhere) AbyssalCardElevated else AbyssalCard
        ),
        border = BorderStroke(1.dp, borderColor),
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FruitImageAvatar(
                imageUrl = fruit.imageUrl,
                fruitName = fruit.name,
                rarity = fruit.rarity,
                size = 56.dp
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = fruit.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    RarityChip(rarity = fruit.rarity, isSpanish = strings.isSpanish)
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    StockStatusChip(inStock = fruit.isAvailableAnywhere, strings = strings)
                    if (fruit.inNormalStock) {
                        DealerMiniTag(label = "Normal", color = TreasureGold)
                    }
                    if (fruit.inMirageStock) {
                        DealerMiniTag(label = "Mirage", color = MysticViolet)
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Beli: ${formatBeli(fruit.beliPrice)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = TreasureGold
                    )
                    Text(
                        text = "Robux: ${formatRobux(fruit.robuxPrice)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = OceanCyan
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("favorite_toggle_${fruit.id}")
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = if (strings.isSpanish) "Favorito ${fruit.name}" else "Favorite ${fruit.name}",
                        tint = if (isFavorite) Color(0xFFF43F5E) else TextSecondary
                    )
                }
                IconButton(
                    onClick = onToggleAlert,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("alert_toggle_${fruit.id}")
                ) {
                    Icon(
                        imageVector = if (isAlertActive) Icons.Default.NotificationsActive else Icons.Outlined.Notifications,
                        contentDescription = if (strings.isSpanish) "Alerta ${fruit.name}" else "Alert ${fruit.name}",
                        tint = if (isAlertActive) TreasureGold else TextMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun DealerMiniTag(label: String, color: Color) {
    Surface(
        color = color.copy(alpha = 0.16f),
        shape = RoundedCornerShape(6.dp)
    ) {
        Text(
            text = label,
            color = color,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun ConnectionStatusBanner(
    status: StockConnectionStatus,
    lastSuccessEpochMs: Long?,
    errorMessage: String?,
    strings: AppStrings,
    onRefresh: () -> Unit,
    onConfigureApi: (() -> Unit)? = null,
    onOpenFruityBlox: (() -> Unit)? = null
) {
    val (color, icon, label) = when (status) {
        StockConnectionStatus.LIVE -> Triple(StockEmerald, Icons.Default.CloudDone, strings.statusLive)
        StockConnectionStatus.CONNECTING -> Triple(OceanCyan, Icons.Default.Sync, strings.statusConnecting)
        StockConnectionStatus.RETRYING -> Triple(WarningAmber, Icons.Default.Sync, strings.statusRetrying)
        StockConnectionStatus.STALE -> Triple(WarningAmber, Icons.Default.Warning, strings.statusStale)
        StockConnectionStatus.ERROR -> Triple(OutOfStockCrimson, Icons.Default.CloudOff, strings.statusError)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = AbyssalCard),
        border = BorderStroke(1.dp, color.copy(alpha = 0.55f)),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(color.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = color,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.titleSmall,
                        color = color
                    )
                    Text(
                        text = "${strings.lastUpdate}: ${formatEpochDateTime(lastSuccessEpochMs)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    if (!errorMessage.isNullOrBlank() && (status == StockConnectionStatus.STALE || status == StockConnectionStatus.ERROR)) {
                        Text(
                            text = errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = OutOfStockCrimson,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("refresh_stock_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = strings.refreshNow,
                        tint = TreasureGold
                    )
                }
            }

            if ((onOpenFruityBlox != null || onConfigureApi != null) &&
                (status == StockConnectionStatus.STALE || status == StockConnectionStatus.ERROR)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (onOpenFruityBlox != null) {
                        Button(
                            onClick = onOpenFruityBlox,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = TreasureGold,
                                contentColor = ObsidianBg
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("open_fruityblox_banner_button")
                        ) {
                            Text(
                                text = strings.openFruityBloxLive,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (onConfigureApi != null) {
                        OutlinedButton(
                            onClick = onConfigureApi,
                            border = BorderStroke(1.dp, OceanCyan.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("configure_api_button")
                        ) {
                            Text(
                                text = if (strings.isSpanish) "Configurar API" else "API Settings",
                                color = OceanCyan,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CountdownTimerCard(
    title: String,
    remainingSeconds: Long,
    totalSeconds: Long,
    accentColor: Color,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    val progress = if (totalSeconds > 0L) {
        1f - (remainingSeconds.toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = AbyssalCard),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.4f)),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = formatDuration(remainingSeconds),
                style = MaterialTheme.typography.headlineMedium,
                color = accentColor
            )
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = accentColor,
                trackColor = AbyssalBorder
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ActiveAlarmBanner(
    matchedFruits: List<BloxFruit>,
    strings: AppStrings,
    onStopAlarm: () -> Unit,
    onSendEmail: () -> Unit
) {
    AnimatedVisibility(visible = matchedFruits.isNotEmpty()) {
        val pulse = rememberInfiniteTransition(label = "alarm_pulse")
        val borderAlpha by pulse.animateFloat(
            initialValue = 0.4f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse),
            label = "alarm_border_alpha"
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("active_alarm_banner"),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF2D1622)
            ),
            border = BorderStroke(2.dp, TreasureGold.copy(alpha = borderAlpha)),
            shape = MaterialTheme.shapes.large
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.NotificationsActive,
                        contentDescription = null,
                        tint = TreasureGold
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.alarmBannerTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = TreasureGold
                        )
                        Text(
                            text = matchedFruits.joinToString(", ") { it.name },
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White
                        )
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = onStopAlarm,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = OutOfStockCrimson,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("stop_alarm_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsOff,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.stopAlarm)
                    }
                    OutlinedButton(
                        onClick = onSendEmail,
                        border = BorderStroke(1.dp, TreasureGold),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("send_alert_email_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Email,
                            contentDescription = null,
                            tint = TreasureGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.sendEmailNow, color = TreasureGold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FruitDetailBottomSheet(
    fruit: BloxFruit,
    isFavorite: Boolean,
    isAlertActive: Boolean,
    strings: AppStrings,
    onToggleFavorite: () -> Unit,
    onToggleAlert: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = AbyssalCard
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                FruitImageAvatar(
                    imageUrl = fruit.imageUrl,
                    fruitName = fruit.name,
                    rarity = fruit.rarity,
                    size = 72.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = fruit.name,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        RarityChip(rarity = fruit.rarity, isSpanish = strings.isSpanish)
                        StockStatusChip(inStock = fruit.isAvailableAnywhere, strings = strings)
                    }
                }
            }

            Surface(
                color = AbyssalCardElevated,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, AbyssalBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DetailStatRow(
                        label = if (strings.isSpanish) "Precio Beli" else "Beli Price",
                        value = formatBeli(fruit.beliPrice),
                        valueColor = TreasureGold
                    )
                    DetailStatRow(
                        label = if (strings.isSpanish) "Precio Robux" else "Robux Price",
                        value = formatRobux(fruit.robuxPrice),
                        valueColor = OceanCyan
                    )
                    DetailStatRow(
                        label = if (strings.isSpanish) "Tipo" else "Type",
                        value = fruit.fruitType,
                        valueColor = MaterialTheme.colorScheme.onSurface
                    )
                    DetailStatRow(
                        label = strings.dealerNormal,
                        value = if (fruit.inNormalStock) strings.inStock else strings.outOfStock,
                        valueColor = if (fruit.inNormalStock) StockEmerald else TextMuted
                    )
                    DetailStatRow(
                        label = strings.dealerMirage,
                        value = if (fruit.inMirageStock) strings.inStock else strings.outOfStock,
                        valueColor = if (fruit.inMirageStock) StockEmerald else TextMuted
                    )
                    DetailStatRow(
                        label = strings.totalValue,
                        value = fruit.tradeValue?.let { formatNumber(it) } ?: strings.notAvailable,
                        valueColor = MysticViolet
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.weight(1f),
                    border = BorderStroke(1.dp, if (isFavorite) Color(0xFFF43F5E) else AbyssalBorder)
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = null,
                        tint = if (isFavorite) Color(0xFFF43F5E) else TextSecondary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (strings.isSpanish) "Favorito" else "Favorite",
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Button(
                    onClick = onToggleAlert,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isAlertActive) TreasureGold else AbyssalCardElevated,
                        contentColor = if (isAlertActive) ObsidianBg else MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    Icon(
                        imageVector = if (isAlertActive) Icons.Default.NotificationsActive else Icons.Outlined.Notifications,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (strings.isSpanish) "Alarma" else "Alarm")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun DetailStatRow(label: String, value: String, valueColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = valueColor
        )
    }
}
