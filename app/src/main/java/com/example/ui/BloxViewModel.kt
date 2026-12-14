package com.example.ui

import android.content.Intent
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.alerts.StockAlertManager
import com.example.data.BloxStockRepository
import com.example.data.firebase.CommunityTradeRepository
import com.example.data.firebase.UserPreferencesRepository
import com.example.data.local.LocalToolsConfig
import com.example.data.local.LocalToolsStore
import com.example.data.model.BloxFruit
import com.example.data.model.CustomTradeValue
import com.example.data.model.FruitRarity
import com.example.data.model.StockConnectionStatus
import com.example.data.model.StockHistoryEntry
import com.example.data.model.StockSnapshot
import com.example.data.model.TradeChat
import com.example.data.model.TradeMessage
import com.example.data.model.TradePost
import com.example.data.model.UiState
import com.example.data.model.UserPreferences
import com.example.data.remote.ApiEndpointTestResult
import com.example.data.remote.normalizeFruitKey
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class CountdownTimers(
    val normalRemainingSec: Long = 0L,
    val mirageRemainingSec: Long = 0L,
    val eventRemainingSec: Long = 0L,
    val gachaRemainingSec: Long = 0L,
    val factoryRemainingSec: Long = 0L,
    val pirateRaidRemainingSec: Long = 0L,
    val customToolRemainingSec: Long = 0L
)

enum class FruitSortOption {
    RARITY_DESC,
    PRICE_ASC,
    PRICE_DESC,
    NAME_ASC
}

data class CatalogFilterState(
    val query: String = "",
    val selectedRarity: FruitRarity? = null,
    val selectedType: String? = null,
    val maxPriceBeli: Long? = null,
    val onlyAvailable: Boolean = false,
    val sortOption: FruitSortOption = FruitSortOption.RARITY_DESC
)

data class TradeOfferState(
    val playerOneFruits: List<BloxFruit> = emptyList(),
    val playerTwoFruits: List<BloxFruit> = emptyList()
)

@OptIn(ExperimentalCoroutinesApi::class)
class BloxViewModel(
    private val stockRepository: BloxStockRepository,
    private val prefsRepository: UserPreferencesRepository,
    private val communityRepo: CommunityTradeRepository,
    private val toolsStore: LocalToolsStore,
    private val alertManager: StockAlertManager,
    private val currentUserId: String,
    private val userEmail: String,
    private val userDisplayName: String = ""
) : ViewModel() {

    companion object {
        private const val TAG = "BloxViewModel"
        private const val AUTO_REFRESH_MS = 60_000L
        private const val STOP_TIMEOUT_MS = 5000L
    }

    val stockSnapshot: StateFlow<StockSnapshot> = stockRepository.snapshot

    val preferencesState: StateFlow<UiState<UserPreferences>> =
        prefsRepository.observePreferences(currentUserId)
            .map<UserPreferences, UiState<UserPreferences>> { prefs ->
                val resolved = if (prefs.alertEmail.isBlank() && userEmail.isNotBlank()) {
                    prefs.copy(alertEmail = userEmail)
                } else {
                    prefs
                }
                UiState.Success(resolved)
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing preferences", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load preferences"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val preferences: StateFlow<UserPreferences> = preferencesState
        .map { state ->
            when (state) {
                is UiState.Success -> state.data
                else -> UserPreferences(userId = currentUserId, alertEmail = userEmail)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UserPreferences(userId = currentUserId, alertEmail = userEmail)
        )

    val stockHistoryState: StateFlow<UiState<List<StockHistoryEntry>>> =
        prefsRepository.observeStockHistory(currentUserId)
            .map<List<StockHistoryEntry>, UiState<List<StockHistoryEntry>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing stock history", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load history"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val customValues: StateFlow<List<CustomTradeValue>> =
        prefsRepository.observeCustomValues(currentUserId)
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                Log.w(TAG, "Error observing custom trade values", error)
                emit(emptyList())
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = emptyList()
            )

    private val _timers = MutableStateFlow(CountdownTimers())
    val timers: StateFlow<CountdownTimers> = _timers.asStateFlow()

    private val _toolsConfig = MutableStateFlow(toolsStore.load())
    val toolsConfig: StateFlow<LocalToolsConfig> = _toolsConfig.asStateFlow()

    private val _filterState = MutableStateFlow(CatalogFilterState())
    val filterState: StateFlow<CatalogFilterState> = _filterState.asStateFlow()

    private val _tradeOffer = MutableStateFlow(TradeOfferState())
    val tradeOffer: StateFlow<TradeOfferState> = _tradeOffer.asStateFlow()

    private val _comparedFruitIds = MutableStateFlow<Set<String>>(emptySet())
    val comparedFruitIds: StateFlow<Set<String>> = _comparedFruitIds.asStateFlow()

    private val _activeAlarmFruits = MutableStateFlow<List<BloxFruit>>(emptyList())
    val activeAlarmFruits: StateFlow<List<BloxFruit>> = _activeAlarmFruits.asStateFlow()

    private val _uiMessage = MutableStateFlow<String?>(null)
    val uiMessage: StateFlow<String?> = _uiMessage.asStateFlow()

    private val _apiTestResult = MutableStateFlow<ApiEndpointTestResult?>(null)
    val apiTestResult: StateFlow<ApiEndpointTestResult?> = _apiTestResult.asStateFlow()

    private val _isTestingApi = MutableStateFlow(false)
    val isTestingApi: StateFlow<Boolean> = _isTestingApi.asStateFlow()

    val openTradePostsState: StateFlow<UiState<List<TradePost>>> =
        communityRepo.observeOpenTradePosts()
            .map<List<TradePost>, UiState<List<TradePost>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing public trade posts", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load community trades"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val userChatsState: StateFlow<UiState<List<TradeChat>>> =
        communityRepo.observeUserChats(currentUserId)
            .map<List<TradeChat>, UiState<List<TradeChat>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing private chats", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load private chats"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    private val _activeChat = MutableStateFlow<TradeChat?>(null)
    val activeChat: StateFlow<TradeChat?> = _activeChat.asStateFlow()

    val activeChatMessagesState: StateFlow<UiState<List<TradeMessage>>> =
        _activeChat
            .flatMapLatest { chat ->
                if (chat == null) {
                    flowOf<UiState<List<TradeMessage>>>(UiState.Success(emptyList()))
                } else {
                    communityRepo.observeChatMessages(chat.id, currentUserId)
                        .map<List<TradeMessage>, UiState<List<TradeMessage>>> { UiState.Success(it) }
                        .catch { error ->
                            val firestoreError = generateSequence(error) { it.cause }
                                .filterIsInstance<FirebaseFirestoreException>()
                                .firstOrNull()
                            if (firestoreError == null && error is CancellationException) throw error
                            val rootError = firestoreError ?: error
                            Log.w(TAG, "Error observing chat messages", rootError)
                            emit(UiState.Error(rootError.message ?: "Failed to load messages"))
                        }
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Success(emptyList())
            )

    private var lastRecordedSignature: String? = null
    private var lastAlertSignature: String? = null

    val filteredFruits: StateFlow<List<BloxFruit>> =
        combine(stockSnapshot, _filterState) { snapshot, filter ->
            val q = filter.query.trim().lowercase()
            snapshot.allFruits
                .asSequence()
                .filter { fruit ->
                    q.isBlank() || fruit.name.lowercase().contains(q)
                }
                .filter { fruit ->
                    filter.selectedRarity == null || fruit.rarity == filter.selectedRarity
                }
                .filter { fruit ->
                    filter.selectedType == null || fruit.fruitType.equals(filter.selectedType, ignoreCase = true)
                }
                .filter { fruit ->
                    filter.maxPriceBeli == null || fruit.beliPrice <= filter.maxPriceBeli
                }
                .filter { fruit ->
                    !filter.onlyAvailable || fruit.isAvailableAnywhere
                }
                .let { seq ->
                    when (filter.sortOption) {
                        FruitSortOption.RARITY_DESC -> seq.sortedWith(
                            compareByDescending<BloxFruit> { it.rarity.order }
                                .thenByDescending { it.beliPrice }
                        )
                        FruitSortOption.PRICE_ASC -> seq.sortedBy { it.beliPrice }
                        FruitSortOption.PRICE_DESC -> seq.sortedByDescending { it.beliPrice }
                        FruitSortOption.NAME_ASC -> seq.sortedBy { it.name.lowercase() }
                    }
                }
                .toList()
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = emptyList()
        )

    init {
        startCountdownTicker()
        startAutoRefreshLoop()
        observeCustomValuesForOverlay()
        observeInitialCustomApiUrls()
    }

    private fun observeInitialCustomApiUrls() {
        viewModelScope.launch {
            val loadedPrefs = preferencesState
                .filterIsInstance<UiState.Success<UserPreferences>>()
                .first()
                .data
            if (
                loadedPrefs.stockApiUrl.isNotBlank() ||
                loadedPrefs.allFruitsApiUrl.isNotBlank() ||
                loadedPrefs.tradingValuesUrl.isNotBlank()
            ) {
                refreshNow(overridePrefs = loadedPrefs)
            }
        }
    }

    private fun observeCustomValuesForOverlay() {
        viewModelScope.launch {
            customValues.collect { overrides ->
                stockRepository.applyLocalTradingOverrides(overrides)
            }
        }
    }

    private fun startCountdownTicker() {
        viewModelScope.launch {
            while (isActive) {
                val nowMs = System.currentTimeMillis()
                val prefs = preferences.value
                val tools = _toolsConfig.value
                val normalPeriodSec = prefs.normalIntervalHours.coerceIn(1L, 24L) * 3600L
                val miragePeriodSec = prefs.mirageIntervalHours.coerceIn(1L, 24L) * 3600L
                val nowSec = nowMs / 1000L

                val normalRem = normalPeriodSec - (nowSec % normalPeriodSec)
                val mirageRem = miragePeriodSec - (nowSec % miragePeriodSec)
                val eventRem = if (prefs.eventTargetEpochMs > nowMs) {
                    (prefs.eventTargetEpochMs - nowMs) / 1000L
                } else {
                    0L
                }

                fun remSec(endMs: Long): Long = if (endMs > nowMs) (endMs - nowMs) / 1000L else 0L

                _timers.value = CountdownTimers(
                    normalRemainingSec = normalRem,
                    mirageRemainingSec = mirageRem,
                    eventRemainingSec = eventRem,
                    gachaRemainingSec = remSec(tools.gachaCooldownEndMs),
                    factoryRemainingSec = remSec(tools.factoryCooldownEndMs),
                    pirateRaidRemainingSec = remSec(tools.pirateRaidCooldownEndMs),
                    customToolRemainingSec = remSec(tools.customTimerEndMs)
                )
                delay(1000L)
            }
        }
    }

    private fun startAutoRefreshLoop() {
        viewModelScope.launch {
            while (isActive) {
                refreshNow()
                val intervalMs = (_toolsConfig.value.autoRefreshSeconds.coerceIn(15L, 600L)) * 1000L
                delay(intervalMs)
            }
        }
    }

    fun refreshNow(overridePrefs: UserPreferences? = null) {
        viewModelScope.launch {
            val prefs = overridePrefs ?: preferences.value
            val overrides = customValues.value
            val snap = stockRepository.refreshStockAndCatalog(
                stockApiUrl = prefs.stockApiUrl,
                allFruitsApiUrl = prefs.allFruitsApiUrl,
                customValuesUrl = prefs.tradingValuesUrl,
                customOverrides = overrides
            )
            if (snap.status == StockConnectionStatus.LIVE) {
                handleNewLiveSnapshot(snap, prefs)
            }
        }
    }

    fun testApiConnection(url: String) {
        viewModelScope.launch {
            _isTestingApi.value = true
            try {
                _apiTestResult.value = stockRepository.testEndpoint(url)
            } finally {
                _isTestingApi.value = false
            }
        }
    }

    fun clearApiTestResult() {
        _apiTestResult.value = null
    }

    fun syncStockFromWebPageText(rawJsResult: String, isManual: Boolean = false) {
        viewModelScope.launch {
            val prefs = preferences.value
            val isEs = prefs.language != "en"
            val decoded = runCatching {
                val trimmed = rawJsResult.trim()
                if (trimmed.startsWith("\"") && trimmed.endsWith("\"")) {
                    org.json.JSONTokener(trimmed).nextValue() as? String ?: trimmed
                } else {
                    trimmed
                }
            }.getOrDefault(rawJsResult)

            val result = stockRepository.importStockTextFromWeb(
                rawPageText = decoded,
                allFruitsApiUrl = prefs.allFruitsApiUrl,
                customOverrides = customValues.value
            )
            result.onSuccess { snap ->
                handleNewLiveSnapshot(snap, prefs)
                if (isManual) {
                    _uiMessage.value = if (isEs) {
                        "Stock sincronizado desde FruityBlox (${snap.normalFruits.size} Normal, ${snap.mirageFruits.size} Mirage)"
                    } else {
                        "Stock synced from FruityBlox (${snap.normalFruits.size} Normal, ${snap.mirageFruits.size} Mirage)"
                    }
                }
            }.onFailure {
                if (isManual) {
                    _uiMessage.value = if (isEs) {
                        "Aún no se detectaron frutas en la página. Espera a que cargue e inténtalo de nuevo."
                    } else {
                        "No fruits detected on page yet. Wait for it to load and try again."
                    }
                }
            }
        }
    }

    private suspend fun handleNewLiveSnapshot(snap: StockSnapshot, prefs: UserPreferences) {
        val signature = (snap.normalStockNames.sorted() + "|" + snap.mirageStockNames.sorted()).joinToString(",")
        val isChangedStock = signature != lastRecordedSignature

        if (isChangedStock && (snap.normalStockNames.isNotEmpty() || snap.mirageStockNames.isNotEmpty())) {
            lastRecordedSignature = signature
            prefsRepository.recordStockHistory(currentUserId, snap)
            if (prefs.notificationsEnabled && prefs.notifyAllUpdates) {
                alertManager.triggerStockUpdateNotification(
                    normalCount = snap.normalFruits.size,
                    mirageCount = snap.mirageFruits.size,
                    isSpanish = prefs.language != "en"
                )
            }
        }

        val alertKeys = prefs.alertFruits.map { normalizeFruitKey(it) }.toSet()
        val matched = snap.allFruits.filter { fruit ->
            fruit.isAvailableAnywhere && normalizeFruitKey(fruit.name) in alertKeys
        }

        if (matched.isNotEmpty()) {
            val alertSig = "$signature::${matched.joinToString(",") { it.id }}"
            if (alertSig != lastAlertSignature) {
                lastAlertSignature = alertSig
                _activeAlarmFruits.value = matched
                alertManager.triggerFruitMatchAlert(
                    matchedFruits = matched,
                    notificationsEnabled = prefs.notificationsEnabled,
                    alarmSoundEnabled = prefs.alarmSoundEnabled,
                    isSpanish = prefs.language != "en"
                )
            }
        }
    }

    fun dismissAlarm() {
        alertManager.stopAlarm()
        _activeAlarmFruits.value = emptyList()
    }

    fun testAlarm() {
        val prefs = preferences.value
        val sampleFruits = stockSnapshot.value.normalFruits.take(1).ifEmpty {
            stockSnapshot.value.allFruits.take(1)
        }
        if (sampleFruits.isNotEmpty()) {
            _activeAlarmFruits.value = sampleFruits
        }
        alertManager.triggerFruitMatchAlert(
            matchedFruits = sampleFruits,
            notificationsEnabled = prefs.notificationsEnabled,
            alarmSoundEnabled = true,
            isSpanish = prefs.language != "en"
        )
    }

    fun buildAlertEmailIntent(fruits: List<BloxFruit>): Intent? {
        val prefs = preferences.value
        val target = prefs.alertEmail.trim()
        if (target.isBlank()) {
            _uiMessage.value = if (prefs.language == "en") {
                "Configure a target email in Settings first."
            } else {
                "Configura un correo destino en Configuración primero."
            }
            return null
        }
        val ts = stockSnapshot.value.lastSuccessEpochMs?.let {
            SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()).format(Date(it))
        } ?: SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()).format(Date())
        return alertManager.buildAlertEmailIntent(
            targetEmail = target,
            fruits = fruits,
            timestampLabel = ts,
            isSpanish = prefs.language != "en"
        )
    }

    fun updateSearchQuery(query: String) {
        _filterState.update { it.copy(query = query) }
    }

    fun updateRarityFilter(rarity: FruitRarity?) {
        _filterState.update { it.copy(selectedRarity = rarity) }
    }

    fun updateTypeFilter(fruitType: String?) {
        _filterState.update { it.copy(selectedType = fruitType) }
    }

    fun updateMaxPriceFilter(maxBeli: Long?) {
        _filterState.update { it.copy(maxPriceBeli = maxBeli) }
    }

    fun updateOnlyAvailable(onlyAvailable: Boolean) {
        _filterState.update { it.copy(onlyAvailable = onlyAvailable) }
    }

    fun updateSortOption(option: FruitSortOption) {
        _filterState.update { it.copy(sortOption = option) }
    }

    fun resetCatalogFilters() {
        _filterState.value = CatalogFilterState()
    }

    fun toggleFavorite(fruitName: String) {
        viewModelScope.launch {
            val prefs = preferences.value
            val current = prefs.favoriteFruits
            val updated = if (current.any { it.equals(fruitName, ignoreCase = true) }) {
                current.filterNot { it.equals(fruitName, ignoreCase = true) }
            } else {
                current + fruitName
            }
            val result = prefsRepository.savePreferences(
                currentUserId,
                prefs.copy(favoriteFruits = updated)
            )
            if (result.isFailure) {
                _uiMessage.value = result.exceptionOrNull()?.localizedMessage ?: "Error saving favorite"
            }
        }
    }

    fun toggleAlertFruit(fruitName: String) {
        viewModelScope.launch {
            val prefs = preferences.value
            val current = prefs.alertFruits
            val updated = if (current.any { it.equals(fruitName, ignoreCase = true) }) {
                current.filterNot { it.equals(fruitName, ignoreCase = true) }
            } else {
                current + fruitName
            }
            val result = prefsRepository.savePreferences(
                currentUserId,
                prefs.copy(alertFruits = updated)
            )
            if (result.isFailure) {
                _uiMessage.value = result.exceptionOrNull()?.localizedMessage ?: "Error saving alert"
            }
        }
    }

    fun savePreferences(updated: UserPreferences) {
        viewModelScope.launch {
            val previous = preferences.value
            val result = prefsRepository.savePreferences(currentUserId, updated)
            val isEs = updated.language != "en"
            _uiMessage.value = if (result.isSuccess) {
                if (isEs) "Configuración guardada" else "Settings saved"
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Error"
            }
            val apiUrlsChanged = updated.stockApiUrl != previous.stockApiUrl ||
                updated.allFruitsApiUrl != previous.allFruitsApiUrl ||
                updated.tradingValuesUrl != previous.tradingValuesUrl
            if (apiUrlsChanged) {
                refreshNow(overridePrefs = updated)
            }
        }
    }

    fun saveCustomTradeValue(
        fruit: BloxFruit,
        tradeValue: Long,
        demand: String,
        trend: String
    ) {
        viewModelScope.launch {
            val result = prefsRepository.saveCustomTradeValue(
                userId = currentUserId,
                fruitKey = fruit.id.ifBlank { normalizeFruitKey(fruit.name) },
                fruitName = fruit.name,
                tradeValue = tradeValue,
                demand = demand,
                trend = trend
            )
            val isEs = preferences.value.language != "en"
            _uiMessage.value = if (result.isSuccess) {
                if (isEs) "Valor de trading guardado" else "Trading value saved"
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Error"
            }
        }
    }

    fun addFruitToPlayerOne(fruit: BloxFruit) {
        _tradeOffer.update {
            if (it.playerOneFruits.size >= 4) it else it.copy(playerOneFruits = it.playerOneFruits + fruit)
        }
    }

    fun removeFruitFromPlayerOne(index: Int) {
        _tradeOffer.update { state ->
            val list = state.playerOneFruits.toMutableList()
            if (index in list.indices) list.removeAt(index)
            state.copy(playerOneFruits = list)
        }
    }

    fun addFruitToPlayerTwo(fruit: BloxFruit) {
        _tradeOffer.update {
            if (it.playerTwoFruits.size >= 4) it else it.copy(playerTwoFruits = it.playerTwoFruits + fruit)
        }
    }

    fun removeFruitFromPlayerTwo(index: Int) {
        _tradeOffer.update { state ->
            val list = state.playerTwoFruits.toMutableList()
            if (index in list.indices) list.removeAt(index)
            state.copy(playerTwoFruits = list)
        }
    }

    fun clearTradeOffer() {
        _tradeOffer.value = TradeOfferState()
    }

    fun swapTradeSides() {
        _tradeOffer.update {
            TradeOfferState(
                playerOneFruits = it.playerTwoFruits,
                playerTwoFruits = it.playerOneFruits
            )
        }
    }

    fun toggleCompareFruit(fruitId: String) {
        _comparedFruitIds.update { current ->
            if (fruitId in current) current - fruitId else (current + fruitId)
        }
    }

    fun clearCompareFruits() {
        _comparedFruitIds.value = emptySet()
    }

    fun clearMessage() {
        _uiMessage.value = null
    }

    private fun resolvedTraderName(): String {
        return userDisplayName.trim()
            .ifBlank { userEmail.substringBefore("@").trim() }
            .take(50)
            .ifBlank { "Pirate" }
    }

    fun publishTradePost(
        offeredFruits: List<String>,
        wantedFruits: List<String>,
        note: String
    ) {
        viewModelScope.launch {
            val isEs = preferences.value.language != "en"
            val result = communityRepo.publishTradePost(
                authorName = resolvedTraderName(),
                offeredFruits = offeredFruits,
                wantedFruits = wantedFruits,
                note = note
            )
            _uiMessage.value = if (result.isSuccess) {
                if (isEs) "Trade publicado para toda la comunidad" else "Trade published to global board"
            } else {
                result.exceptionOrNull()?.localizedMessage
                    ?: if (isEs) "No se pudo publicar el trade" else "Could not publish trade"
            }
        }
    }

    fun closeTradePost(postId: String) {
        viewModelScope.launch {
            val isEs = preferences.value.language != "en"
            val result = communityRepo.closeTradePost(postId)
            _uiMessage.value = if (result.isSuccess) {
                if (isEs) "Trade marcado como cerrado" else "Trade marked as closed"
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Error"
            }
        }
    }

    fun deleteTradePost(postId: String) {
        viewModelScope.launch {
            val isEs = preferences.value.language != "en"
            val result = communityRepo.deleteTradePost(postId)
            _uiMessage.value = if (result.isSuccess) {
                if (isEs) "Publicación eliminada" else "Trade post deleted"
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Error"
            }
        }
    }

    fun openPrivateChatForPost(post: TradePost) {
        viewModelScope.launch {
            val isEs = preferences.value.language != "en"
            if (post.authorUid.isBlank() || post.authorUid == currentUserId) {
                _uiMessage.value = if (isEs) {
                    "Este trade es tuyo."
                } else {
                    "This is your own trade post."
                }
                return@launch
            }
            val myName = resolvedTraderName()
            val otherName = post.authorName.ifBlank { "Trader" }
            val tradeSummary = "${post.offeredFruits.joinToString(" + ")} ⇄ ${post.wantedFruits.joinToString(" + ")}"
                .take(180)
            val result = communityRepo.openOrCreatePrivateChat(
                myName = myName,
                otherUid = post.authorUid,
                otherName = otherName,
                tradeSummary = tradeSummary
            )
            result.onSuccess { chatId ->
                val existingFromState = (userChatsState.value as? UiState.Success)
                    ?.data
                    ?.firstOrNull { it.id == chatId }
                _activeChat.value = existingFromState?.copy(
                    tradeSummary = tradeSummary.ifBlank { existingFromState.tradeSummary }
                ) ?: TradeChat(
                    id = chatId,
                    participantUids = listOf(currentUserId, post.authorUid).sorted(),
                    participantNames = mapOf(currentUserId to myName, post.authorUid to otherName),
                    lastMessage = "",
                    lastSenderUid = currentUserId,
                    tradeSummary = tradeSummary
                )
            }.onFailure { err ->
                _uiMessage.value = err.localizedMessage
                    ?: if (isEs) "No se pudo abrir el chat privado" else "Could not open private chat"
            }
        }
    }

    fun openExistingChat(chat: TradeChat) {
        _activeChat.value = chat
    }

    fun closeActiveChat() {
        _activeChat.value = null
    }

    fun sendActiveChatMessage(text: String) {
        val chat = _activeChat.value ?: return
        val cleanText = text.trim()
        if (cleanText.isBlank()) return
        val otherUid = chat.participantUids.firstOrNull { it != currentUserId } ?: return
        val myName = resolvedTraderName()
        val otherName = chat.participantNames[otherUid].orEmpty().ifBlank { "Trader" }

        viewModelScope.launch {
            val isEs = preferences.value.language != "en"
            val result = communityRepo.sendPrivateMessage(
                chatId = chat.id,
                otherUid = otherUid,
                myName = myName,
                otherName = otherName,
                text = cleanText,
                tradeSummary = chat.tradeSummary
            )
            if (result.isFailure) {
                _uiMessage.value = result.exceptionOrNull()?.localizedMessage
                    ?: if (isEs) "No se pudo enviar el mensaje" else "Failed to send message"
            }
        }
    }

    fun enableAlertsForRarity(rarity: FruitRarity) {
        viewModelScope.launch {
            val prefs = preferences.value
            val isEs = prefs.language != "en"
            val namesToAdd = stockSnapshot.value.allFruits
                .filter { it.rarity == rarity }
                .map { it.name }
            if (namesToAdd.isEmpty()) return@launch

            val existingLower = prefs.alertFruits.map { it.lowercase() }.toSet()
            val merged = prefs.alertFruits + namesToAdd.filter { it.lowercase() !in existingLower }
            val result = prefsRepository.savePreferences(currentUserId, prefs.copy(alertFruits = merged))
            _uiMessage.value = if (result.isSuccess) {
                if (isEs) {
                    "Alertas activadas para frutas ${rarity.label(true)} (${namesToAdd.size})"
                } else {
                    "Enabled alerts for ${rarity.label(false)} fruits (${namesToAdd.size})"
                }
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Error"
            }
        }
    }

    fun enableAlertsForAllFavorites() {
        viewModelScope.launch {
            val prefs = preferences.value
            val isEs = prefs.language != "en"
            if (prefs.favoriteFruits.isEmpty()) {
                _uiMessage.value = if (isEs) "No tienes favoritos todavía" else "No favorites saved yet"
                return@launch
            }
            val existingLower = prefs.alertFruits.map { it.lowercase() }.toSet()
            val merged = prefs.alertFruits + prefs.favoriteFruits.filter { it.lowercase() !in existingLower }
            val result = prefsRepository.savePreferences(currentUserId, prefs.copy(alertFruits = merged))
            _uiMessage.value = if (result.isSuccess) {
                if (isEs) "Alertas activadas para todos tus favoritos" else "Alerts enabled for all favorites"
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Error"
            }
        }
    }

    fun clearAllAlerts() {
        viewModelScope.launch {
            val prefs = preferences.value
            val isEs = prefs.language != "en"
            val result = prefsRepository.savePreferences(currentUserId, prefs.copy(alertFruits = emptyList()))
            _uiMessage.value = if (result.isSuccess) {
                if (isEs) "Todas las alertas eliminadas" else "All fruit alerts cleared"
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Error"
            }
        }
    }

    fun updateAutoRefreshSeconds(seconds: Long) {
        val safe = seconds.coerceIn(15L, 600L)
        toolsStore.saveAutoRefreshSeconds(safe)
        _toolsConfig.update { it.copy(autoRefreshSeconds = safe) }
        val isEs = preferences.value.language != "en"
        _uiMessage.value = if (isEs) "Auto-actualización ajustada a ${safe}s" else "Auto-refresh set to ${safe}s"
    }

    fun updateGachaLevel(level: Int) {
        val safe = level.coerceIn(50, 2600)
        toolsStore.saveGachaLevel(safe)
        _toolsConfig.update { it.copy(gachaLevel = safe) }
    }

    fun startToolTimer(timerKey: String, durationMinutes: Long, customLabel: String = "") {
        val endMs = System.currentTimeMillis() + durationMinutes.coerceAtLeast(1L) * 60_000L
        toolsStore.saveTimerEnd(timerKey, endMs, customLabel.ifBlank { null })
        _toolsConfig.update { current ->
            when (timerKey) {
                LocalToolsStore.TIMER_GACHA -> current.copy(gachaCooldownEndMs = endMs)
                LocalToolsStore.TIMER_FACTORY -> current.copy(factoryCooldownEndMs = endMs)
                LocalToolsStore.TIMER_PIRATE -> current.copy(pirateRaidCooldownEndMs = endMs)
                LocalToolsStore.TIMER_CUSTOM -> current.copy(
                    customTimerEndMs = endMs,
                    customTimerLabel = customLabel.ifBlank { current.customTimerLabel }
                )
                else -> current
            }
        }
    }

    fun clearToolTimer(timerKey: String) {
        toolsStore.saveTimerEnd(timerKey, 0L)
        _toolsConfig.update { current ->
            when (timerKey) {
                LocalToolsStore.TIMER_GACHA -> current.copy(gachaCooldownEndMs = 0L)
                LocalToolsStore.TIMER_FACTORY -> current.copy(factoryCooldownEndMs = 0L)
                LocalToolsStore.TIMER_PIRATE -> current.copy(pirateRaidCooldownEndMs = 0L)
                LocalToolsStore.TIMER_CUSTOM -> current.copy(customTimerEndMs = 0L)
                else -> current
            }
        }
    }

    fun toggleChecklistItem(itemId: String) {
        _toolsConfig.update { current ->
            val next = if (itemId in current.completedChecklistIds) {
                current.completedChecklistIds - itemId
            } else {
                current.completedChecklistIds + itemId
            }
            toolsStore.saveChecklistIds(next)
            current.copy(completedChecklistIds = next)
        }
    }

    fun buildShareStockIntent(): Intent {
        val snap = stockSnapshot.value
        val isEs = preferences.value.language != "en"
        val ts = snap.lastSuccessEpochMs?.let {
            SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(it))
        } ?: "—"

        val normalLine = if (snap.normalFruits.isEmpty()) {
            if (isEs) "Sin frutas" else "None"
        } else {
            snap.normalFruits.joinToString(", ") { it.name }
        }
        val mirageLine = if (snap.mirageFruits.isEmpty()) {
            if (isEs) "Sin frutas" else "None"
        } else {
            snap.mirageFruits.joinToString(", ") { it.name }
        }

        val text = if (isEs) {
            """
            🏴‍☠️ *BLOX FRUITS STOCK* ($ts)
            🟢 *Normal Dealer (${snap.normalFruits.size}):* $normalLine
            🟣 *Mirage Dealer (${snap.mirageFruits.size}):* $mirageLine
            """.trimIndent()
        } else {
            """
            🏴‍☠️ *BLOX FRUITS STOCK* ($ts)
            🟢 *Normal Dealer (${snap.normalFruits.size}):* $normalLine
            🟣 *Mirage Dealer (${snap.mirageFruits.size}):* $mirageLine
            """.trimIndent()
        }

        return Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
    }

    fun buildShareFavoritesIntent(): Intent {
        val prefs = preferences.value
        val snap = stockSnapshot.value
        val isEs = prefs.language != "en"
        val favs = prefs.favoriteFruits
        val inStockFavs = snap.allFruits.filter { f ->
            f.isAvailableAnywhere && favs.any { it.equals(f.name, ignoreCase = true) }
        }.map { it.name }

        val text = if (isEs) {
            "⭐ Mis frutas favoritas en Blox Fruits: ${favs.joinToString(", ").ifBlank { "Ninguna" }}\n" +
                "🔥 En stock ahora: ${inStockFavs.joinToString(", ").ifBlank { "Ninguna" }}"
        } else {
            "⭐ My favorite Blox Fruits: ${favs.joinToString(", ").ifBlank { "None" }}\n" +
                "🔥 In stock now: ${inStockFavs.joinToString(", ").ifBlank { "None" }}"
        }

        return Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
    }
}
