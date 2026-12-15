package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.BloxFruit
import com.example.data.model.FruitRarity
import com.example.data.model.TradeChat
import com.example.data.model.TradeMessage
import com.example.data.model.TradePost
import com.example.data.model.UiState
import com.example.data.remote.normalizeFruitKey
import com.example.i18n.AppStrings
import com.example.ui.components.FruitImageAvatar
import com.example.ui.components.RarityChip
import com.example.ui.components.formatBeli
import com.example.ui.components.formatNumber
import com.example.ui.components.rarityColor
import com.example.ui.theme.AbyssalBorder
import com.example.ui.theme.AbyssalCard
import com.example.ui.theme.AbyssalCardElevated
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MysticViolet
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OceanCyan
import com.example.ui.theme.OutOfStockCrimson
import com.example.ui.theme.StockEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TreasureGold
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityTradesScreen(
    allFruits: List<BloxFruit>,
    fallbackFruits: List<BloxFruit> = emptyList(),
    robloxUsername: String = "",
    currentUserId: String,
    postsState: UiState<List<TradePost>>,
    chatsState: UiState<List<TradeChat>>,
    activeChat: TradeChat?,
    activeMessagesState: UiState<List<TradeMessage>>,
    strings: AppStrings,
    onPublishTrade: (offeredFruits: List<String>, wantedFruits: List<String>, note: String) -> Unit,
    onClosePost: (String) -> Unit,
    onDeletePost: (String) -> Unit,
    onOpenChatForPost: (TradePost) -> Unit,
    onOpenExistingChat: (TradeChat) -> Unit,
    onCloseActiveChat: () -> Unit,
    onSendChatMessage: (String) -> Unit
) {
    if (activeChat != null) {
        BackHandler(onBack = onCloseActiveChat)
        PrivateChatRoomView(
            chat = activeChat,
            currentUserId = currentUserId,
            robloxUsername = robloxUsername,
            messagesState = activeMessagesState,
            strings = strings,
            onBack = onCloseActiveChat,
            onSendMessage = onSendChatMessage
        )
        return
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var showMineOnly by remember { mutableStateOf(false) }
    var showPublishSheet by remember { mutableStateOf(false) }

    val effectiveFruits = remember(allFruits, fallbackFruits) {
        allFruits.ifEmpty { fallbackFruits }
    }
    val fruitLookup = remember(effectiveFruits) {
        effectiveFruits.associateBy { normalizeFruitKey(it.name) }
    }

    val chatsCount = (chatsState as? UiState.Success)?.data?.size ?: 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("community_trades_screen")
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
                        text = strings.tradesBoardTab,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                modifier = Modifier.testTag("tab_global_trades")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = {
                    val label = if (chatsCount > 0) {
                        "${strings.privateChatsTab} ($chatsCount)"
                    } else {
                        strings.privateChatsTab
                    }
                    Text(
                        text = label,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                modifier = Modifier.testTag("tab_private_chats")
            )
        }

        if (selectedTab == 0) {
            PublicTradeBoardTab(
                currentUserId = currentUserId,
                postsState = postsState,
                fruitLookup = fruitLookup,
                searchQuery = searchQuery,
                showMineOnly = showMineOnly,
                strings = strings,
                onSearchChange = { searchQuery = it },
                onToggleMineOnly = { showMineOnly = it },
                onOpenPublish = { showPublishSheet = true },
                onClosePost = onClosePost,
                onDeletePost = onDeletePost,
                onOpenChatForPost = onOpenChatForPost
            )
        } else {
            PrivateChatsListTab(
                currentUserId = currentUserId,
                chatsState = chatsState,
                strings = strings,
                onOpenChat = onOpenExistingChat
            )
        }
    }

    if (showPublishSheet) {
        PublishTradeBottomSheet(
            allFruits = effectiveFruits,
            fruitLookup = fruitLookup,
            strings = strings,
            onDismiss = { showPublishSheet = false },
            onPublish = { offered, wanted, note ->
                onPublishTrade(offered, wanted, note)
                showPublishSheet = false
            }
        )
    }
}

@Composable
private fun PublicTradeBoardTab(
    currentUserId: String,
    postsState: UiState<List<TradePost>>,
    fruitLookup: Map<String, BloxFruit>,
    searchQuery: String,
    showMineOnly: Boolean,
    strings: AppStrings,
    onSearchChange: (String) -> Unit,
    onToggleMineOnly: (Boolean) -> Unit,
    onOpenPublish: () -> Unit,
    onClosePost: (String) -> Unit,
    onDeletePost: (String) -> Unit,
    onOpenChatForPost: (TradePost) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text(strings.searchTradesHint, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TreasureGold) },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("search_trades_input")
                )
                Button(
                    onClick = onOpenPublish,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TreasureGold,
                        contentColor = ObsidianBg
                    ),
                    modifier = Modifier
                        .height(54.dp)
                        .testTag("open_publish_trade_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(strings.publishTrade, fontWeight = FontWeight.Bold)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !showMineOnly,
                    onClick = { onToggleMineOnly(false) },
                    label = { Text(strings.allTradesFilter) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = TreasureGold.copy(alpha = 0.2f),
                        selectedLabelColor = TreasureGold
                    )
                )
                FilterChip(
                    selected = showMineOnly,
                    onClick = { onToggleMineOnly(true) },
                    label = { Text(strings.myTradesOnly) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MysticViolet.copy(alpha = 0.25f),
                        selectedLabelColor = MysticViolet
                    )
                )
            }
        }

        when (postsState) {
            is UiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = TreasureGold)
                }
            }
            is UiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = AbyssalCard),
                        border = BorderStroke(1.dp, OutOfStockCrimson.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = postsState.message,
                            color = OutOfStockCrimson,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }
            is UiState.Success -> {
                val queryLower = searchQuery.trim().lowercase()
                val filtered = remember(postsState.data, queryLower, showMineOnly, currentUserId) {
                    postsState.data.filter { post ->
                        val matchesOwner = !showMineOnly || post.authorUid == currentUserId
                        val matchesQuery = queryLower.isBlank() ||
                            post.authorName.lowercase().contains(queryLower) ||
                            post.note.lowercase().contains(queryLower) ||
                            post.offeredFruits.any { it.lowercase().contains(queryLower) } ||
                            post.wantedFruits.any { it.lowercase().contains(queryLower) }
                        matchesOwner && matchesQuery
                    }
                }

                if (filtered.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.SwapHoriz,
                                contentDescription = null,
                                tint = TreasureGold.copy(alpha = 0.7f),
                                modifier = Modifier.size(48.dp)
                            )
                            Text(
                                text = strings.noPublicTrades,
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextSecondary
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filtered, key = { it.id }) { post ->
                            TradePostCard(
                                post = post,
                                isAuthor = post.authorUid == currentUserId,
                                fruitLookup = fruitLookup,
                                strings = strings,
                                onClosePost = { onClosePost(post.id) },
                                onDeletePost = { onDeletePost(post.id) },
                                onChatClick = { onOpenChatForPost(post) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TradePostCard(
    post: TradePost,
    isAuthor: Boolean,
    fruitLookup: Map<String, BloxFruit>,
    strings: AppStrings,
    onClosePost: () -> Unit,
    onDeletePost: () -> Unit,
    onChatClick: () -> Unit
) {
    val timeLabel = remember(post.updatedAt) {
        post.updatedAt?.toDate()?.let {
            SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()).format(it)
        } ?: "Live"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("trade_post_card_${post.id}"),
        colors = CardDefaults.cardColors(containerColor = AbyssalCardElevated),
        border = BorderStroke(
            width = 1.dp,
            color = if (isAuthor) MysticViolet.copy(alpha = 0.65f) else TreasureGold.copy(alpha = 0.45f)
        ),
        shape = MaterialTheme.shapes.large
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(if (isAuthor) MysticViolet.copy(alpha = 0.25f) else TreasureGold.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = post.authorName.take(1).uppercase().ifBlank { "P" },
                            style = MaterialTheme.typography.titleSmall,
                            color = if (isAuthor) MysticViolet else TreasureGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column {
                        Text(
                            text = post.authorName.ifBlank { "Pirate" },
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = timeLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                }

                val fairnessBadge = remember(post.offeredFruits, post.wantedFruits, fruitLookup, strings.isSpanish) {
                    val offeredList = post.offeredFruits.mapNotNull { fruitLookup[normalizeFruitKey(it)] }
                    val wantedList = post.wantedFruits.mapNotNull { fruitLookup[normalizeFruitKey(it)] }
                    val offeredTradeSum = offeredList.sumOf { it.tradeValue ?: 0L }
                    val wantedTradeSum = wantedList.sumOf { it.tradeValue ?: 0L }
                    val (offScore, wantScore) = if (offeredTradeSum > 0L && wantedTradeSum > 0L) {
                        offeredTradeSum to wantedTradeSum
                    } else {
                        offeredList.sumOf { it.beliPrice } to wantedList.sumOf { it.beliPrice }
                    }
                    if (offScore <= 0L || wantScore <= 0L) {
                        null
                    } else {
                        val ratio = offScore.toDouble() / wantScore.toDouble()
                        when {
                            ratio >= 1.12 -> Triple("WIN", StockEmerald, StockEmerald.copy(alpha = 0.16f))
                            ratio <= 0.88 -> Triple(if (strings.isSpanish) "BAJO" else "LOW", TreasureGold, TreasureGold.copy(alpha = 0.16f))
                            else -> Triple(if (strings.isSpanish) "JUSTO" else "FAIR", OceanCyan, OceanCyan.copy(alpha = 0.16f))
                        }
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (fairnessBadge != null) {
                        val (label, fg, bg) = fairnessBadge
                        Surface(
                            color = bg,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, fg.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = fg,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Surface(
                        color = StockEmerald.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, StockEmerald.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = if (strings.isSpanish) "ABIERTO" else "OPEN",
                            style = MaterialTheme.typography.labelSmall,
                            color = StockEmerald,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = strings.offeringLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = TreasureGold,
                    fontWeight = FontWeight.Bold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    post.offeredFruits.forEach { fruitName ->
                        TradeFruitMiniPill(
                            fruitName = fruitName,
                            matchedFruit = fruitLookup[normalizeFruitKey(fruitName)]
                        )
                    }
                }
            }

            HorizontalDivider(color = AbyssalBorder.copy(alpha = 0.6f))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = strings.lookingForLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MysticViolet,
                    fontWeight = FontWeight.Bold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    post.wantedFruits.forEach { fruitName ->
                        TradeFruitMiniPill(
                            fruitName = fruitName,
                            matchedFruit = fruitLookup[normalizeFruitKey(fruitName)]
                        )
                    }
                }
            }

            if (post.note.isNotBlank()) {
                Surface(
                    color = AbyssalCard,
                    shape = MaterialTheme.shapes.small,
                    border = BorderStroke(1.dp, AbyssalBorder)
                ) {
                    Text(
                        text = post.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (isAuthor) {
                    OutlinedButton(
                        onClick = onClosePost,
                        border = BorderStroke(1.dp, StockEmerald.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("close_trade_${post.id}")
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = StockEmerald, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.closeTrade, color = StockEmerald)
                    }
                    OutlinedButton(
                        onClick = onDeletePost,
                        border = BorderStroke(1.dp, OutOfStockCrimson.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("delete_trade_${post.id}")
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, tint = OutOfStockCrimson, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.deleteTrade, color = OutOfStockCrimson)
                    }
                } else {
                    Button(
                        onClick = onChatClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TreasureGold,
                            contentColor = ObsidianBg
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("chat_with_author_${post.id}")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.chatPrivate, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun TradeFruitMiniPill(
    fruitName: String,
    matchedFruit: BloxFruit?
) {
    val rarity = matchedFruit?.rarity ?: FruitRarity.COMMON
    val accent = rarityColor(rarity)
    Surface(
        color = AbyssalCard,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FruitImageAvatar(
                imageUrl = matchedFruit?.imageUrl,
                fruitName = fruitName,
                rarity = rarity,
                size = 24.dp
            )
            Text(
                text = fruitName,
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PrivateChatsListTab(
    currentUserId: String,
    chatsState: UiState<List<TradeChat>>,
    strings: AppStrings,
    onOpenChat: (TradeChat) -> Unit
) {
    when (chatsState) {
        is UiState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = TreasureGold)
            }
        }
        is UiState.Error -> {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Text(text = chatsState.message, color = OutOfStockCrimson)
            }
        }
        is UiState.Success -> {
            if (chatsState.data.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Forum,
                            contentDescription = null,
                            tint = OceanCyan.copy(alpha = 0.7f),
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = strings.noPrivateChats,
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextSecondary
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(chatsState.data, key = { it.id }) { chat ->
                        val otherUid = chat.participantUids.firstOrNull { it != currentUserId }.orEmpty()
                        val partnerName = chat.participantNames[otherUid].orEmpty().ifBlank { "Trader" }
                        val timeText = remember(chat.updatedAt) {
                            chat.updatedAt?.toDate()?.let {
                                SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()).format(it)
                            } ?: ""
                        }

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenChat(chat) }
                                .testTag("chat_item_${chat.id}"),
                            colors = CardDefaults.cardColors(containerColor = AbyssalCardElevated),
                            border = BorderStroke(1.dp, OceanCyan.copy(alpha = 0.45f)),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(OceanCyan.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = partnerName.take(1).uppercase(),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = OceanCyan,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = partnerName,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (timeText.isNotBlank()) {
                                            Text(
                                                text = timeText,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextMuted
                                            )
                                        }
                                    }
                                    if (chat.tradeSummary.isNotBlank()) {
                                        Text(
                                            text = chat.tradeSummary,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TreasureGold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = chat.lastMessage.ifBlank { strings.startChatHint },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary,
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
    }
}

@Composable
private fun PrivateChatRoomView(
    chat: TradeChat,
    currentUserId: String,
    robloxUsername: String,
    messagesState: UiState<List<TradeMessage>>,
    strings: AppStrings,
    onBack: () -> Unit,
    onSendMessage: (String) -> Unit
) {
    val otherUid = chat.participantUids.firstOrNull { it != currentUserId }.orEmpty()
    val partnerName = chat.participantNames[otherUid].orEmpty().ifBlank { "Trader" }
    var draftMessage by remember(chat.id) { mutableStateOf("") }
    val listState = rememberLazyListState()

    val quickReplies = remember(strings.isSpanish, robloxUsername) {
        val base = if (strings.isSpanish) {
            listOf(
                "¡Hola! ¿Sigue disponible el trade?",
                "¿En qué Sea nos vemos?",
                "Acepto, te paso mi usuario de Roblox",
                "¿Puedes añadir algo más?"
            )
        } else {
            listOf(
                "Hi! Is this trade still available?",
                "Which Sea should we meet in?",
                "Deal! I'll send my Roblox username",
                "Can you add anything else?"
            )
        }
        val cleanHandle = robloxUsername.trim().removePrefix("@")
        if (cleanHandle.isNotBlank()) {
            val shareLine = if (strings.isSpanish) "Mi Roblox: @$cleanHandle" else "My Roblox: @$cleanHandle"
            listOf(shareLine) + base
        } else {
            base
        }
    }

    val loadedMessages = (messagesState as? UiState.Success)?.data.orEmpty()
    LaunchedEffect(loadedMessages.size) {
        if (loadedMessages.isNotEmpty()) {
            listState.animateScrollToItem(loadedMessages.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .testTag("private_chat_room")
    ) {
        Surface(
            color = MidnightSurface,
            border = BorderStroke(1.dp, AbyssalBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("chat_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = TreasureGold
                    )
                }
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(OceanCyan.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = partnerName.take(1).uppercase(),
                        style = MaterialTheme.typography.titleSmall,
                        color = OceanCyan,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = partnerName,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (chat.tradeSummary.isNotBlank()) {
                        Text(
                            text = chat.tradeSummary,
                            style = MaterialTheme.typography.labelSmall,
                            color = TreasureGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (messagesState) {
                is UiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = TreasureGold)
                    }
                }
                is UiState.Error -> {
                    Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                        Text(text = messagesState.message, color = OutOfStockCrimson)
                    }
                }
                is UiState.Success -> {
                    if (messagesState.data.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = strings.startChatHint,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    } else {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(messagesState.data, key = { it.id }) { msg ->
                                val isMine = msg.senderUid == currentUserId
                                ChatMessageBubble(message = msg, isMine = isMine)
                            }
                        }
                    }
                }
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(quickReplies) { quick ->
                Surface(
                    color = AbyssalCard,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, OceanCyan.copy(alpha = 0.4f)),
                    modifier = Modifier.clickable {
                        onSendMessage(quick)
                    }
                ) {
                    Text(
                        text = quick,
                        style = MaterialTheme.typography.labelSmall,
                        color = OceanCyan,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        Surface(
            color = MidnightSurface,
            border = BorderStroke(1.dp, AbyssalBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = draftMessage,
                    onValueChange = { if (it.length <= 500) draftMessage = it },
                    placeholder = { Text(strings.writeMessageHint, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    maxLines = 3,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_message_input")
                )
                IconButton(
                    onClick = {
                        val toSend = draftMessage.trim()
                        if (toSend.isNotBlank()) {
                            onSendMessage(toSend)
                            draftMessage = ""
                        }
                    },
                    enabled = draftMessage.isNotBlank(),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .background(if (draftMessage.isNotBlank()) TreasureGold else AbyssalCard)
                        .testTag("send_chat_message_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = strings.sendMessage,
                        tint = if (draftMessage.isNotBlank()) ObsidianBg else TextMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatMessageBubble(
    message: TradeMessage,
    isMine: Boolean
) {
    val timeLabel = remember(message.createdAt) {
        message.createdAt?.toDate()?.let {
            SimpleDateFormat("HH:mm", Locale.getDefault()).format(it)
        } ?: "..."
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            color = if (isMine) TreasureGold.copy(alpha = 0.16f) else AbyssalCardElevated,
            border = BorderStroke(
                1.dp,
                if (isMine) TreasureGold.copy(alpha = 0.55f) else AbyssalBorder
            ),
            shape = RoundedCornerShape(
                topStart = 14.dp,
                topEnd = 14.dp,
                bottomStart = if (isMine) 14.dp else 4.dp,
                bottomEnd = if (isMine) 4.dp else 14.dp
            ),
            modifier = Modifier.widthIn(max = 290.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (!isMine) {
                    Text(
                        text = message.senderName.ifBlank { "Trader" },
                        style = MaterialTheme.typography.labelSmall,
                        color = OceanCyan,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White
                )
                Text(
                    text = timeLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    modifier = Modifier.align(Alignment.End)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun PublishTradeBottomSheet(
    allFruits: List<BloxFruit>,
    fruitLookup: Map<String, BloxFruit>,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onPublish: (offered: List<String>, wanted: List<String>, note: String) -> Unit
) {
    val offeredList = remember { mutableStateListOf<String>() }
    val wantedList = remember { mutableStateListOf<String>() }
    var note by remember { mutableStateOf("") }
    var pickingSlot by remember { mutableStateOf<Int?>(null) } // 1 = offered, 2 = wanted
    var fruitSearch by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = AbyssalCard
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = strings.publishTrade,
                style = MaterialTheme.typography.headlineSmall,
                color = TreasureGold,
                fontWeight = FontWeight.Bold
            )

            if (pickingSlot == null) {
                // Offered section
                Text(
                    text = "${strings.offeringLabel} (${offeredList.size}/4)",
                    style = MaterialTheme.typography.labelLarge,
                    color = TreasureGold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    offeredList.forEachIndexed { idx, name ->
                        Surface(
                            color = AbyssalCardElevated,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, TreasureGold.copy(alpha = 0.6f)),
                            modifier = Modifier.clickable { offeredList.removeAt(idx) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val mf = fruitLookup[normalizeFruitKey(name)]
                                FruitImageAvatar(
                                    imageUrl = mf?.imageUrl,
                                    fruitName = name,
                                    rarity = mf?.rarity ?: FruitRarity.COMMON,
                                    size = 22.dp
                                )
                                Text(name, style = MaterialTheme.typography.labelMedium, color = Color.White)
                                Icon(Icons.Default.Close, contentDescription = "Remove", tint = TextSecondary, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                    if (offeredList.size < 4) {
                        OutlinedButton(
                            onClick = { fruitSearch = ""; pickingSlot = 1 },
                            border = BorderStroke(1.dp, TreasureGold),
                            modifier = Modifier.testTag("pick_offered_fruit_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = TreasureGold, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(strings.addFruit, color = TreasureGold)
                        }
                    }
                }

                // Wanted section
                Text(
                    text = "${strings.lookingForLabel} (${wantedList.size}/4)",
                    style = MaterialTheme.typography.labelLarge,
                    color = MysticViolet
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    wantedList.forEachIndexed { idx, name ->
                        Surface(
                            color = AbyssalCardElevated,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, MysticViolet.copy(alpha = 0.6f)),
                            modifier = Modifier.clickable { wantedList.removeAt(idx) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val mf = fruitLookup[normalizeFruitKey(name)]
                                FruitImageAvatar(
                                    imageUrl = mf?.imageUrl,
                                    fruitName = name,
                                    rarity = mf?.rarity ?: FruitRarity.COMMON,
                                    size = 22.dp
                                )
                                Text(name, style = MaterialTheme.typography.labelMedium, color = Color.White)
                                Icon(Icons.Default.Close, contentDescription = "Remove", tint = TextSecondary, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                    if (wantedList.size < 4) {
                        OutlinedButton(
                            onClick = { fruitSearch = ""; pickingSlot = 2 },
                            border = BorderStroke(1.dp, MysticViolet),
                            modifier = Modifier.testTag("pick_wanted_fruit_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = MysticViolet, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(strings.addFruit, color = MysticViolet)
                        }
                    }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { if (it.length <= 240) note = it },
                    placeholder = { Text(strings.tradeNoteHint) },
                    maxLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("publish_trade_note_input")
                )

                Button(
                    onClick = {
                        onPublish(offeredList.toList(), wantedList.toList(), note.trim())
                    },
                    enabled = offeredList.isNotEmpty() && wantedList.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TreasureGold,
                        contentColor = ObsidianBg
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("confirm_publish_trade_button")
                ) {
                    Text(strings.publishForEveryone, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(12.dp))
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (pickingSlot == 1) strings.offeringLabel else strings.lookingForLabel,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (pickingSlot == 1) TreasureGold else MysticViolet
                    )
                    IconButton(onClick = { pickingSlot = null }) {
                        Icon(Icons.Default.Close, contentDescription = "Back", tint = TextSecondary)
                    }
                }
                OutlinedTextField(
                    value = fruitSearch,
                    onValueChange = { fruitSearch = it },
                    placeholder = { Text(strings.searchPlaceholder) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                val filteredFruits = remember(allFruits, fruitSearch) {
                    val q = fruitSearch.trim().lowercase()
                    allFruits.filter { q.isBlank() || it.name.lowercase().contains(q) }
                }
                LazyColumn(
                    modifier = Modifier.height(320.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredFruits, key = { "pub_pick_${it.id}" }) { fruit ->
                        Surface(
                            color = AbyssalCardElevated,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (pickingSlot == 1 && offeredList.size < 4) {
                                        offeredList.add(fruit.name)
                                    } else if (pickingSlot == 2 && wantedList.size < 4) {
                                        wantedList.add(fruit.name)
                                    }
                                    pickingSlot = null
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
                                    size = 38.dp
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
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}
