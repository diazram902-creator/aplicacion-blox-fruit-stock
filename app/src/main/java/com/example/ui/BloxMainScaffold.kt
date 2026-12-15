package com.example.ui

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.PermanentDrawerSheet
import androidx.compose.material3.PermanentNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.model.BloxFruit
import com.example.data.model.StockConnectionStatus
import com.example.i18n.AppStrings
import com.example.ui.auth.signOutUser
import com.example.ui.components.FruitDetailBottomSheet
import com.example.ui.screens.AllFruitsScreen
import com.example.ui.screens.BloxToolsScreen
import com.example.ui.screens.CommunityTradesScreen
import com.example.ui.screens.CurrentStockScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.FruityBloxWebScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TradeCalculatorScreen
import com.example.ui.screens.TradingValuesScreen
import com.example.ui.theme.AbyssalBorder
import com.example.ui.theme.AbyssalCard
import com.example.ui.theme.AbyssalCardElevated
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OceanCyan
import com.example.ui.theme.OutOfStockCrimson
import com.example.ui.theme.StockEmerald
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TreasureGold
import com.example.ui.theme.WarningAmber
import kotlinx.coroutines.launch

object BloxRoutes {
    const val HOME = "home"
    const val CURRENT_STOCK = "current_stock"
    const val FRUITYBLOX_WEB = "fruityblox_web"
    const val ALL_FRUITS = "all_fruits"
    const val TRADING_VALUES = "trading_values"
    const val CALCULATOR = "calculator"
    const val COMMUNITY_TRADES = "community_trades"
    const val BLOX_TOOLS = "blox_tools"
    const val FAVORITES = "favorites"
    const val HISTORY = "history"
    const val SETTINGS = "settings"
}

private data class NavSection(
    val route: String,
    val label: String,
    val icon: ImageVector
)

@Composable
fun BloxMainScaffold(
    viewModel: BloxViewModel,
    currentUserId: String,
    userEmail: String,
    userName: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val snapshot by viewModel.stockSnapshot.collectAsStateWithLifecycle()
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val timers by viewModel.timers.collectAsStateWithLifecycle()
    val filterState by viewModel.filterState.collectAsStateWithLifecycle()
    val filteredFruits by viewModel.filteredFruits.collectAsStateWithLifecycle()
    val tradeOffer by viewModel.tradeOffer.collectAsStateWithLifecycle()
    val comparedIds by viewModel.comparedFruitIds.collectAsStateWithLifecycle()
    val historyState by viewModel.stockHistoryState.collectAsStateWithLifecycle()
    val activeAlarmFruits by viewModel.activeAlarmFruits.collectAsStateWithLifecycle()
    val uiMessage by viewModel.uiMessage.collectAsStateWithLifecycle()
    val apiTestResult by viewModel.apiTestResult.collectAsStateWithLifecycle()
    val isTestingApi by viewModel.isTestingApi.collectAsStateWithLifecycle()
    val openTradePostsState by viewModel.openTradePostsState.collectAsStateWithLifecycle()
    val userChatsState by viewModel.userChatsState.collectAsStateWithLifecycle()
    val activeChat by viewModel.activeChat.collectAsStateWithLifecycle()
    val activeChatMessagesState by viewModel.activeChatMessagesState.collectAsStateWithLifecycle()
    val toolsConfig by viewModel.toolsConfig.collectAsStateWithLifecycle()

    val isSpanish = prefs.language != "en"
    val strings = remember(isSpanish) { AppStrings(isSpanish) }

    var selectedFruit by remember { mutableStateOf<BloxFruit?>(null) }

    LaunchedEffect(uiMessage) {
        val msg = uiMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessage()
        }
    }

    val sections = remember(strings) {
        listOf(
            NavSection(BloxRoutes.HOME, strings.navHome, Icons.Default.Home),
            NavSection(BloxRoutes.CURRENT_STOCK, strings.navCurrentStock, Icons.Default.Storefront),
            NavSection(BloxRoutes.FRUITYBLOX_WEB, strings.navFruityBloxWeb, Icons.Default.Public),
            NavSection(BloxRoutes.ALL_FRUITS, strings.navAllFruits, Icons.Default.Inventory2),
            NavSection(BloxRoutes.TRADING_VALUES, strings.navTradingValues, Icons.Default.TrendingUp),
            NavSection(BloxRoutes.CALCULATOR, strings.navCalculator, Icons.Default.Calculate),
            NavSection(BloxRoutes.COMMUNITY_TRADES, strings.navCommunityTrades, Icons.AutoMirrored.Filled.Chat),
            NavSection(BloxRoutes.BLOX_TOOLS, strings.navBloxTools, Icons.Default.Casino),
            NavSection(BloxRoutes.FAVORITES, strings.navFavorites, Icons.Default.Favorite),
            NavSection(BloxRoutes.HISTORY, strings.navHistory, Icons.Default.History),
            NavSection(BloxRoutes.SETTINGS, strings.navSettings, Icons.Default.Settings)
        )
    }

    val bottomSections = remember(strings) {
        listOf(
            NavSection(BloxRoutes.HOME, strings.navHome, Icons.Default.Home),
            NavSection(BloxRoutes.CURRENT_STOCK, strings.navCurrentStock, Icons.Default.Storefront),
            NavSection(BloxRoutes.ALL_FRUITS, strings.navAllFruits, Icons.Default.Inventory2),
            NavSection(BloxRoutes.CALCULATOR, strings.navCalculator, Icons.Default.Calculate),
            NavSection(BloxRoutes.COMMUNITY_TRADES, strings.navTradesShort, Icons.AutoMirrored.Filled.Chat)
        )
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: BloxRoutes.HOME

    fun navigateTo(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun launchEmailAlert(fruits: List<BloxFruit>) {
        val intent = viewModel.buildAlertEmailIntent(fruits)
        if (intent == null) {
            viewModel.postUiMessage(
                if (strings.isSpanish) {
                    "Configura primero un correo destino en Ajustes."
                } else {
                    "Please configure a target email in Settings first."
                }
            )
            return
        }
        runCatching {
            context.startActivity(Intent.createChooser(intent, strings.sendEmailNow))
        }.onFailure {
            viewModel.postUiMessage(
                if (strings.isSpanish) {
                    "No se encontró una app de correo disponible en el dispositivo."
                } else {
                    "No email app available on this device."
                }
            )
        }
    }

    fun shareIntent(intent: Intent, chooserTitle: String) {
        runCatching {
            context.startActivity(Intent.createChooser(intent, chooserTitle))
        }.onFailure {
            viewModel.postUiMessage(
                if (strings.isSpanish) {
                    "No se encontró una app compatible para compartir."
                } else {
                    "No compatible app found to share."
                }
            )
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 840.dp
        val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

        val drawerContent: @Composable () -> Unit = {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MidnightSurface)
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 18.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)) {
                    Text(
                        text = strings.appTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = TreasureGold,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = userName.ifBlank { userEmail },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                HorizontalDivider(
                    color = AbyssalBorder,
                    modifier = Modifier.padding(vertical = 8.dp)
                )

                sections.forEach { section ->
                    val selected = currentRoute == section.route
                    NavigationDrawerItem(
                        icon = {
                            Icon(
                                imageVector = section.icon,
                                contentDescription = null
                            )
                        },
                        label = {
                            Text(
                                text = section.label,
                                style = MaterialTheme.typography.labelLarge
                            )
                        },
                        selected = selected,
                        onClick = {
                            navigateTo(section.route)
                            if (!isExpanded) {
                                scope.launch { drawerState.close() }
                            }
                        },
                        colors = NavigationDrawerItemDefaults.colors(
                            selectedContainerColor = AbyssalCardElevated,
                            selectedIconColor = TreasureGold,
                            selectedTextColor = TreasureGold,
                            unselectedContainerColor = Color.Transparent,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = Color.White
                        ),
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                            .testTag("drawer_item_${section.route}")
                    )
                }
            }
        }

        val scaffoldBody: @Composable () -> Unit = {
            BloxScaffoldContent(
                isExpanded = isExpanded,
                currentRoute = currentRoute,
                sections = sections,
                bottomSections = bottomSections,
                snapshotStatus = snapshot.status,
                strings = strings,
                snackbarHostState = snackbarHostState,
                onOpenDrawer = { scope.launch { drawerState.open() } },
                onRefresh = { viewModel.refreshNow() },
                onNavigate = ::navigateTo
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ObsidianBg)
                        .padding(innerPadding)
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = BloxRoutes.HOME
                    ) {
                        composable(BloxRoutes.HOME) {
                            HomeScreen(
                                snapshot = snapshot,
                                timers = timers,
                                prefs = prefs,
                                activeAlarmFruits = activeAlarmFruits,
                                strings = strings,
                                autoRefreshSeconds = toolsConfig.autoRefreshSeconds,
                                onRefresh = { viewModel.refreshNow() },
                                onStopAlarm = { viewModel.dismissAlarm() },
                                onSendAlertEmail = ::launchEmailAlert,
                                onShareStock = { shareIntent(viewModel.buildShareStockIntent(), strings.shareStock) },
                                onSelectFruit = { selectedFruit = it },
                                onToggleFavorite = { viewModel.toggleFavorite(it) },
                                onToggleAlert = { viewModel.toggleAlertFruit(it) },
                                onNavigateRoute = ::navigateTo
                            )
                        }
                        composable(BloxRoutes.CURRENT_STOCK) {
                            CurrentStockScreen(
                                snapshot = snapshot,
                                prefs = prefs,
                                strings = strings,
                                onRefresh = { viewModel.refreshNow() },
                                onSelectFruit = { selectedFruit = it },
                                onToggleFavorite = { viewModel.toggleFavorite(it) },
                                onToggleAlert = { viewModel.toggleAlertFruit(it) },
                                onConfigureApi = { navigateTo(BloxRoutes.SETTINGS) },
                                onOpenFruityBlox = { navigateTo(BloxRoutes.FRUITYBLOX_WEB) },
                                onShareStock = { shareIntent(viewModel.buildShareStockIntent(), strings.shareStock) }
                            )
                        }
                        composable(BloxRoutes.FRUITYBLOX_WEB) {
                            FruityBloxWebScreen(
                                initialUrl = com.example.data.remote.BloxFruitsApiClient.FRUITYBLOX_STOCK_URL,
                                strings = strings,
                                onSyncPageText = { rawText, isManual ->
                                    viewModel.syncStockFromWebPageText(rawText, isManual)
                                },
                                onNavigateBack = { navigateTo(BloxRoutes.HOME) }
                            )
                        }
                        composable(BloxRoutes.ALL_FRUITS) {
                            AllFruitsScreen(
                                fruits = filteredFruits,
                                totalCatalogCount = snapshot.allFruits.size,
                                filterState = filterState,
                                prefs = prefs,
                                strings = strings,
                                onQueryChange = { viewModel.updateSearchQuery(it) },
                                onRaritySelect = { viewModel.updateRarityFilter(it) },
                                onTypeSelect = { viewModel.updateTypeFilter(it) },
                                onMaxPriceSelect = { viewModel.updateMaxPriceFilter(it) },
                                onOnlyAvailableChange = { viewModel.updateOnlyAvailable(it) },
                                onSortChange = { viewModel.updateSortOption(it) },
                                onResetFilters = { viewModel.resetCatalogFilters() },
                                onSelectFruit = { selectedFruit = it },
                                onToggleFavorite = { viewModel.toggleFavorite(it) },
                                onToggleAlert = { viewModel.toggleAlertFruit(it) }
                            )
                        }
                        composable(BloxRoutes.TRADING_VALUES) {
                            TradingValuesScreen(
                                snapshot = snapshot,
                                prefs = prefs,
                                comparedIds = comparedIds,
                                strings = strings,
                                onToggleCompare = { viewModel.toggleCompareFruit(it) },
                                onClearCompare = { viewModel.clearCompareFruits() },
                                onSaveCustomValue = { fruit, value, demand, trend ->
                                    viewModel.saveCustomTradeValue(fruit, value, demand, trend)
                                },
                                onNavigateSettings = { navigateTo(BloxRoutes.SETTINGS) }
                            )
                        }
                        composable(BloxRoutes.CALCULATOR) {
                            val fallbackFruits = remember { viewModel.canonicalFallbackFruits() }
                            TradeCalculatorScreen(
                                allFruits = snapshot.allFruits,
                                fallbackFruits = fallbackFruits,
                                tradeOffer = tradeOffer,
                                strings = strings,
                                onAddPlayerOne = { viewModel.addFruitToPlayerOne(it) },
                                onRemovePlayerOne = { viewModel.removeFruitFromPlayerOne(it) },
                                onAddPlayerTwo = { viewModel.addFruitToPlayerTwo(it) },
                                onRemovePlayerTwo = { viewModel.removeFruitFromPlayerTwo(it) },
                                onClearAll = { viewModel.clearTradeOffer() },
                                onSwapSides = { viewModel.swapTradeSides() },
                                onPublishTrade = { offered, wanted ->
                                    viewModel.publishTradePost(
                                        offeredFruits = offered,
                                        wantedFruits = wanted,
                                        note = ""
                                    )
                                    navigateTo(BloxRoutes.COMMUNITY_TRADES)
                                }
                            )
                        }
                        composable(BloxRoutes.COMMUNITY_TRADES) {
                            val fallbackFruits = remember { viewModel.canonicalFallbackFruits() }
                            CommunityTradesScreen(
                                allFruits = snapshot.allFruits,
                                fallbackFruits = fallbackFruits,
                                robloxUsername = toolsConfig.robloxUsername,
                                currentUserId = currentUserId,
                                postsState = openTradePostsState,
                                chatsState = userChatsState,
                                activeChat = activeChat,
                                activeMessagesState = activeChatMessagesState,
                                strings = strings,
                                onPublishTrade = { offered, wanted, note ->
                                    viewModel.publishTradePost(offered, wanted, note)
                                },
                                onClosePost = { viewModel.closeTradePost(it) },
                                onDeletePost = { viewModel.deleteTradePost(it) },
                                onOpenChatForPost = { viewModel.openPrivateChatForPost(it) },
                                onOpenExistingChat = { viewModel.openExistingChat(it) },
                                onCloseActiveChat = { viewModel.closeActiveChat() },
                                onSendChatMessage = { viewModel.sendActiveChatMessage(it) }
                            )
                        }
                        composable(BloxRoutes.BLOX_TOOLS) {
                            BloxToolsScreen(
                                timers = timers,
                                toolsConfig = toolsConfig,
                                strings = strings,
                                onUpdateGachaLevel = { viewModel.updateGachaLevel(it) },
                                onStartTimer = { key, mins, lbl ->
                                    viewModel.startToolTimer(key, mins, lbl)
                                },
                                onClearTimer = { viewModel.clearToolTimer(it) },
                                onToggleChecklist = { viewModel.toggleChecklistItem(it) },
                                onCopyCode = { code ->
                                    viewModel.postUiMessage(
                                        if (strings.isSpanish) "Código copiado: $code" else "Copied code: $code"
                                    )
                                }
                            )
                        }
                        composable(BloxRoutes.FAVORITES) {
                            FavoritesScreen(
                                allFruits = snapshot.allFruits,
                                prefs = prefs,
                                strings = strings,
                                onSelectFruit = { selectedFruit = it },
                                onToggleFavorite = { viewModel.toggleFavorite(it) },
                                onToggleAlert = { viewModel.toggleAlertFruit(it) },
                                onEnableAlertsForFavorites = { viewModel.enableAlertsForAllFavorites() },
                                onClearAllAlerts = { viewModel.clearAllAlerts() },
                                onShareFavorites = { shareIntent(viewModel.buildShareFavoritesIntent(), strings.navFavorites) }
                            )
                        }
                        composable(BloxRoutes.HISTORY) {
                            HistoryScreen(
                                historyState = historyState,
                                strings = strings
                            )
                        }
                        composable(BloxRoutes.SETTINGS) {
                            SettingsScreen(
                                prefs = prefs,
                                userEmail = userEmail,
                                userName = userName,
                                strings = strings,
                                autoRefreshSeconds = toolsConfig.autoRefreshSeconds,
                                vibrationEnabled = toolsConfig.vibrationEnabled,
                                vibrationPattern = toolsConfig.vibrationPattern,
                                timerAlertsEnabled = toolsConfig.timerAlertsEnabled,
                                robloxUsername = toolsConfig.robloxUsername,
                                apiTestResult = apiTestResult,
                                isTestingApi = isTestingApi,
                                onTestApiUrl = { viewModel.testApiConnection(it) },
                                onUpdateAutoRefresh = { viewModel.updateAutoRefreshSeconds(it) },
                                onUpdateVibration = { enabled, pattern ->
                                    viewModel.updateVibrationSettings(enabled, pattern)
                                },
                                onTestVibration = { viewModel.testVibration() },
                                onUpdateTimerAlerts = { viewModel.updateTimerAlertsEnabled(it) },
                                onUpdateRobloxUsername = { viewModel.updateRobloxUsername(it) },
                                onPermissionNotice = { viewModel.postUiMessage(it) },
                                onAlertPresetRarity = { viewModel.enableAlertsForRarity(it) },
                                onClearAllAlerts = { viewModel.clearAllAlerts() },
                                onSavePreferences = { viewModel.savePreferences(it) },
                                onTestAlarm = { viewModel.testAlarm() },
                                onSendTestEmail = {
                                    val target = snapshot.normalFruits.ifEmpty { snapshot.allFruits.take(3) }
                                    launchEmailAlert(target)
                                },
                                onSignOut = {
                                    viewModel.dismissAlarm()
                                    signOutUser(credentialManager, scope)
                                }
                            )
                        }
                    }
                }
            }
        }

        if (isExpanded) {
            PermanentNavigationDrawer(
                drawerContent = {
                    PermanentDrawerSheet(
                        modifier = Modifier.width(260.dp),
                        drawerContainerColor = MidnightSurface
                    ) {
                        drawerContent()
                    }
                },
                content = scaffoldBody
            )
        } else {
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(
                        modifier = Modifier.width(280.dp),
                        drawerContainerColor = MidnightSurface
                    ) {
                        drawerContent()
                    }
                },
                content = scaffoldBody
            )
        }
    }

    selectedFruit?.let { fruit ->
        val isFav = prefs.favoriteFruits.any { it.equals(fruit.name, ignoreCase = true) }
        val isAlert = prefs.alertFruits.any { it.equals(fruit.name, ignoreCase = true) }
        FruitDetailBottomSheet(
            fruit = fruit,
            isFavorite = isFav,
            isAlertActive = isAlert,
            strings = strings,
            onToggleFavorite = { viewModel.toggleFavorite(fruit.name) },
            onToggleAlert = { viewModel.toggleAlertFruit(fruit.name) },
            onDismiss = { selectedFruit = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BloxScaffoldContent(
    isExpanded: Boolean,
    currentRoute: String,
    sections: List<NavSection>,
    bottomSections: List<NavSection>,
    snapshotStatus: StockConnectionStatus,
    strings: AppStrings,
    snackbarHostState: SnackbarHostState,
    onOpenDrawer: () -> Unit,
    onRefresh: () -> Unit,
    onNavigate: (String) -> Unit,
    content: @Composable (androidx.compose.foundation.layout.PaddingValues) -> Unit
) {
    val activeTitle = sections.firstOrNull { it.route == currentRoute }?.label ?: strings.appTitle
    val statusDotColor = when (snapshotStatus) {
        StockConnectionStatus.LIVE -> StockEmerald
        StockConnectionStatus.CONNECTING, StockConnectionStatus.RETRYING -> OceanCyan
        StockConnectionStatus.STALE -> WarningAmber
        StockConnectionStatus.ERROR -> OutOfStockCrimson
    }

    Scaffold(
        containerColor = ObsidianBg,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(statusDotColor)
                        )
                        Text(
                            text = activeTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    if (!isExpanded) {
                        IconButton(
                            onClick = onOpenDrawer,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("open_drawer_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "Menu",
                                tint = TreasureGold
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = onRefresh,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("topbar_refresh_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = strings.refreshNow,
                            tint = TreasureGold
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MidnightSurface
                )
            )
        },
        bottomBar = {
            if (!isExpanded) {
                NavigationBar(
                    containerColor = MidnightSurface,
                    windowInsets = WindowInsets.navigationBars
                ) {
                    bottomSections.forEach { item ->
                        val selected = currentRoute == item.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = { onNavigate(item.route) },
                            icon = {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.label
                                )
                            },
                            label = {
                                Text(
                                    text = item.label,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = TreasureGold,
                                selectedTextColor = TreasureGold,
                                indicatorColor = AbyssalCard,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary
                            ),
                            modifier = Modifier.testTag("bottom_nav_${item.route}")
                        )
                    }
                }
            }
        },
        content = content
    )
}
