package com.example.data

import com.example.data.model.BloxFruit
import com.example.data.model.CustomTradeValue
import com.example.data.model.FruitRarity
import com.example.data.model.StockConnectionStatus
import com.example.data.model.StockSnapshot
import com.example.data.model.TradingExternalEntry
import com.example.data.remote.ApiEndpointTestResult
import com.example.data.remote.BloxFruitsApiClient
import com.example.data.remote.ParsedFruitInfo
import com.example.data.remote.RawStockData
import com.example.data.remote.normalizeFruitKey
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class BloxStockRepository(
    private val apiClient: BloxFruitsApiClient = BloxFruitsApiClient()
) {
    private val _snapshot = MutableStateFlow(StockSnapshot())
    val snapshot: StateFlow<StockSnapshot> = _snapshot.asStateFlow()

    private var cachedCatalog: List<BloxFruit> = emptyList()
    private var cachedWikiImages: Map<String, String> = emptyMap()
    private var externalTradingMap: Map<String, TradingExternalEntry> = emptyMap()
    private var externalTradingUpdatedAt: String? = null

    suspend fun refreshStockAndCatalog(
        stockApiUrl: String = "",
        allFruitsApiUrl: String = "",
        customValuesUrl: String = "",
        customOverrides: List<CustomTradeValue> = emptyList()
    ): StockSnapshot {
        val current = _snapshot.value
        val hasValidHistory = current.allFruits.isNotEmpty() && current.lastSuccessEpochMs != null

        _snapshot.update {
            it.copy(
                status = if (hasValidHistory) StockConnectionStatus.RETRYING else StockConnectionStatus.CONNECTING,
                lastAttemptEpochMs = System.currentTimeMillis()
            )
        }

        return try {
            coroutineScope {
                val allFruitsDeferred = async {
                    runCatching { apiClient.fetchAllFruits(allFruitsApiUrl) }
                }
                val wikiImagesDeferred = if (cachedWikiImages.isEmpty()) {
                    async { runCatching { apiClient.fetchWikiFruitImages() }.getOrNull() }
                } else null
                val stockDeferred = async {
                    runCatching {
                        apiClient.fetchCurrentStock(
                            customUrl = stockApiUrl,
                            knownFruitNames = cachedCatalog.map { it.name }
                        )
                    }
                }
                val externalDeferred = if (customValuesUrl.isNotBlank()) {
                    async { runCatching { apiClient.fetchCustomTradingValues(customValuesUrl) } }
                } else null

                val stockResult = stockDeferred.await()
                val allFruitsResult = allFruitsDeferred.await()
                val fetchedAll = allFruitsResult.getOrNull()
                if (!fetchedAll.isNullOrEmpty()) {
                    cachedCatalog = fetchedAll
                }

                if (wikiImagesDeferred != null) {
                    val fetchedImages = wikiImagesDeferred.await()
                    if (!fetchedImages.isNullOrEmpty()) {
                        cachedWikiImages = fetchedImages
                    }
                }

                val stockData = stockResult.getOrElse { stockError ->
                    if (cachedCatalog.isNotEmpty() && current.allFruits.isEmpty()) {
                        // Surface catalog + wiki images even if stock failed on initial load
                        val catalogWithImages = cachedCatalog.map { fruit ->
                            val key = normalizeFruitKey(fruit.name)
                            val resolvedImage = cachedWikiImages[key]
                                ?: fruit.imageUrl?.takeIf { it.isNotBlank() }
                                ?: apiClient.buildWikiSpecialFilePathUrl(fruit.name)
                            fruit.copy(imageUrl = resolvedImage)
                        }
                        val catalogOnly = applyTradingValues(
                            catalogWithImages,
                            customOverrides.associateBy { normalizeFruitKey(it.fruitName) }
                        )
                        _snapshot.value = current.copy(
                            allFruits = catalogOnly,
                            status = StockConnectionStatus.STALE,
                            lastAttemptEpochMs = System.currentTimeMillis(),
                            errorMessage = stockError.localizedMessage ?: stockError.message
                        )
                    }
                    throw stockError
                }

                if (externalDeferred != null) {
                    val entries = externalDeferred.await().getOrNull()
                    if (!entries.isNullOrEmpty()) {
                        externalTradingMap = entries.associateBy { normalizeFruitKey(it.fruitName) }
                        externalTradingUpdatedAt = entries.firstNotNullOfOrNull { it.updatedAt }
                            ?: formatNow()
                    }
                }

                val newSnapshot = buildMergedSnapshot(stockData, customOverrides)
                _snapshot.value = newSnapshot
                newSnapshot
            }
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            val now = System.currentTimeMillis()
            val preserved = _snapshot.value
            val fallbackStatus = if (preserved.allFruits.isNotEmpty() && preserved.lastSuccessEpochMs != null) {
                StockConnectionStatus.STALE
            } else {
                StockConnectionStatus.ERROR
            }
            val updated = preserved.copy(
                status = fallbackStatus,
                lastAttemptEpochMs = now,
                errorMessage = e.localizedMessage ?: e.message ?: "Connection failed"
            )
            _snapshot.value = updated
            updated
        }
    }

    fun applyLocalTradingOverrides(customOverrides: List<CustomTradeValue>) {
        val overrideMap = customOverrides.associateBy { normalizeFruitKey(it.fruitName) }
        _snapshot.update { current ->
            current.copy(
                allFruits = applyTradingValues(current.allFruits, overrideMap)
            )
        }
    }

    private fun applyTradingValues(
        fruits: List<BloxFruit>,
        overrideMap: Map<String, CustomTradeValue>
    ): List<BloxFruit> {
        return fruits.map { fruit ->
            val key = normalizeFruitKey(fruit.name)
            val ext = externalTradingMap[key]
            val userOverride = overrideMap[key]
            when {
                userOverride != null -> fruit.copy(
                    tradeValue = userOverride.tradeValue,
                    demand = userOverride.demand,
                    trend = userOverride.trend,
                    valueUpdatedAt = userOverride.updatedAt?.toDate()?.let {
                        SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(it)
                    } ?: "Custom"
                )
                ext != null -> fruit.copy(
                    tradeValue = ext.tradeValue,
                    demand = ext.demand ?: fruit.demand,
                    trend = ext.trend ?: fruit.trend,
                    valueUpdatedAt = ext.updatedAt ?: externalTradingUpdatedAt
                )
                else -> fruit
            }
        }
    }

    suspend fun importStockTextFromWeb(
        rawPageText: String,
        allFruitsApiUrl: String = "",
        customOverrides: List<CustomTradeValue> = emptyList()
    ): Result<StockSnapshot> {
        return runCatching {
            if (cachedCatalog.isEmpty()) {
                val fetched = runCatching { apiClient.fetchAllFruits(allFruitsApiUrl) }.getOrNull()
                if (!fetched.isNullOrEmpty()) {
                    cachedCatalog = fetched
                }
            }
            if (cachedWikiImages.isEmpty()) {
                val fetchedImages = runCatching { apiClient.fetchWikiFruitImages() }.getOrNull()
                if (!fetchedImages.isNullOrEmpty()) {
                    cachedWikiImages = fetchedImages
                }
            }
            val parsed = apiClient.parseStockFromHtmlOrText(
                raw = rawPageText,
                knownFruitNames = cachedCatalog.map { it.name }
            )
            val snap = buildMergedSnapshot(parsed, customOverrides)
            _snapshot.value = snap
            snap
        }
    }

    private fun buildMergedSnapshot(
        stockData: RawStockData,
        customOverrides: List<CustomTradeValue>
    ): StockSnapshot {
        val normalMap = stockData.normalFruits.associateBy { normalizeFruitKey(it.name) }
        val mirageMap = stockData.mirageFruits.associateBy { normalizeFruitKey(it.name) }

        val mergedMap = LinkedHashMap<String, BloxFruit>()

        for (fruit in cachedCatalog) {
            val key = normalizeFruitKey(fruit.name)
            val normalMatch = normalMap[key]
            val mirageMatch = mirageMap[key]
            val resolvedImage = cachedWikiImages[key]
                ?: fruit.imageUrl?.takeIf { it.isNotBlank() }
                ?: normalMatch?.imageUrl?.takeIf { it.isNotBlank() }
                ?: mirageMatch?.imageUrl?.takeIf { it.isNotBlank() }
                ?: apiClient.buildWikiSpecialFilePathUrl(fruit.name)
            mergedMap[key] = fruit.copy(
                inNormalStock = normalMatch != null,
                inMirageStock = mirageMatch != null,
                beliPrice = fruit.beliPrice.takeIf { it > 0 }
                    ?: normalMatch?.beliPrice
                    ?: mirageMatch?.beliPrice
                    ?: 0L,
                robuxPrice = fruit.robuxPrice.takeIf { it > 0 }
                    ?: normalMatch?.robuxPrice
                    ?: mirageMatch?.robuxPrice
                    ?: 0L,
                imageUrl = resolvedImage,
                rarity = if (fruit.rarity != FruitRarity.COMMON) fruit.rarity
                else normalMatch?.rarity ?: mirageMatch?.rarity ?: FruitRarity.COMMON
            )
        }

        fun addStockOnlyIfMissing(info: ParsedFruitInfo, isNormal: Boolean, isMirage: Boolean) {
            val key = normalizeFruitKey(info.name)
            val existing = mergedMap[key]
            if (existing == null) {
                val resolvedImage = cachedWikiImages[key]
                    ?: info.imageUrl?.takeIf { it.isNotBlank() }
                    ?: apiClient.buildWikiSpecialFilePathUrl(info.name)
                mergedMap[key] = BloxFruit(
                    id = key,
                    name = info.name,
                    rarity = info.rarity ?: FruitRarity.COMMON,
                    beliPrice = info.beliPrice ?: 0L,
                    robuxPrice = info.robuxPrice ?: 0L,
                    imageUrl = resolvedImage,
                    fruitType = info.fruitType ?: "Natural",
                    inNormalStock = isNormal,
                    inMirageStock = isMirage,
                    tradeValue = info.tradeValue,
                    demand = info.demand,
                    trend = info.trend,
                    valueUpdatedAt = info.valueUpdatedAt
                )
            } else {
                mergedMap[key] = existing.copy(
                    inNormalStock = existing.inNormalStock || isNormal,
                    inMirageStock = existing.inMirageStock || isMirage
                )
            }
        }

        stockData.normalFruits.forEach { addStockOnlyIfMissing(it, isNormal = true, isMirage = false) }
        stockData.mirageFruits.forEach { addStockOnlyIfMissing(it, isNormal = false, isMirage = true) }

        val overrideMap = customOverrides.associateBy { normalizeFruitKey(it.fruitName) }
        val finalList = applyTradingValues(mergedMap.values.toList(), overrideMap)
            .sortedWith(compareByDescending<BloxFruit> { it.rarity.order }.thenByDescending { it.beliPrice })

        val now = System.currentTimeMillis()
        return StockSnapshot(
            allFruits = finalList,
            normalStockNames = normalMap.keys,
            mirageStockNames = mirageMap.keys,
            status = StockConnectionStatus.LIVE,
            lastSuccessEpochMs = now,
            lastAttemptEpochMs = now,
            errorMessage = null,
            apiStockTimestamp = stockData.apiTimestamp ?: formatNow(),
            tradingValuesUpdatedAt = externalTradingUpdatedAt
                ?: finalList.firstNotNullOfOrNull { it.valueUpdatedAt }
        )
    }

    suspend fun testEndpoint(url: String): ApiEndpointTestResult {
        return apiClient.testEndpoint(url)
    }

    fun canonicalFallbackFruits(): List<BloxFruit> {
        return BloxFruitsApiClient.canonicalFruitNames().map { name ->
            val key = normalizeFruitKey(name)
            BloxFruit(
                id = key,
                name = name,
                rarity = FruitRarity.COMMON,
                beliPrice = 0L,
                robuxPrice = 0L,
                imageUrl = cachedWikiImages[key] ?: apiClient.buildWikiSpecialFilePathUrl(name),
                fruitType = "Natural",
                inNormalStock = false,
                inMirageStock = false
            )
        }
    }

    private fun formatNow(): String {
        return SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()).format(Date())
    }
}
