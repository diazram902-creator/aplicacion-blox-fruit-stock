package com.example.data.remote

import android.util.Log
import com.example.data.model.BloxFruit
import com.example.data.model.FruitRarity
import com.example.data.model.TradingExternalEntry
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.logging.HttpLoggingInterceptor
import org.json.JSONArray
import org.json.JSONObject
import org.json.JSONTokener
import java.io.IOException
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class RawStockData(
    val normalFruits: List<ParsedFruitInfo>,
    val mirageFruits: List<ParsedFruitInfo>,
    val apiTimestamp: String?
)

data class ParsedFruitInfo(
    val name: String,
    val rarity: FruitRarity?,
    val beliPrice: Long?,
    val robuxPrice: Long?,
    val imageUrl: String?,
    val fruitType: String?,
    val tradeValue: Long?,
    val demand: String?,
    val trend: String?,
    val valueUpdatedAt: String?
)

data class ApiEndpointTestResult(
    val url: String,
    val isSuccess: Boolean,
    val httpCode: Int?,
    val summary: String
)

class BloxFruitsApiClient(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(65, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .callTimeout(75, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .addInterceptor(
            HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }
        )
        .build()
) {
    companion object {
        const val FRUITYBLOX_STOCK_URL = "https://fruityblox.com/stock"
        const val STOCK_URL = "https://blox-fruits-api.onrender.com/api/bloxfruits/stock"
        const val ALL_FRUITS_URL = "https://blox-fruits-api.onrender.com/api/bloxfruits"
        const val WIKI_API_URL = "https://blox-fruits.fandom.com/api.php"
        private const val TAG = "BloxFruitsApiClient"
        private const val BROWSER_USER_AGENT =
            "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"

        private val CANONICAL_FRUIT_NAMES = listOf(
            "Dragon (West)", "Dragon (East)", "Dragon",
            "Kitsune", "Yeti", "Leopard", "Gas", "Spirit", "Control", "Venom",
            "Shadow", "Dough", "T-Rex", "Mammoth", "Gravity", "Blizzard",
            "Pain", "Rumble", "Portal", "Phoenix", "Sound", "Spider",
            "Love", "Buddha", "Quake", "Creation", "Magma", "Ghost",
            "Barrier", "Rubber", "Light", "Diamond", "Dark", "Sand",
            "Ice", "Eagle", "Falcon", "Flame", "Spike", "Smoke",
            "Bomb", "Spring", "Blade", "Chop", "Spin", "Rocket"
        )
        fun canonicalFruitNames(): List<String> = CANONICAL_FRUIT_NAMES
    }

    suspend fun fetchAllFruits(customUrl: String = ""): List<BloxFruit> = withContext(Dispatchers.IO) {
        val targetUrl = customUrl.trim().ifBlank { ALL_FRUITS_URL }
        validateHttpUrl(targetUrl)
        val rawBody = fetchWithRetry(targetUrl)
        parseAllFruitsJson(rawBody)
    }

    suspend fun fetchCurrentStock(
        customUrl: String = "",
        knownFruitNames: List<String> = emptyList()
    ): RawStockData = withContext(Dispatchers.IO) {
        val trimmedCustom = customUrl.trim()
        if (trimmedCustom.isNotBlank()) {
            validateHttpUrl(trimmedCustom)
            return@withContext fetchAndParseStockUrl(trimmedCustom, knownFruitNames)
        }

        // Primary: FruityBlox; Fallback: Render Blox Fruits API if FruityBlox requires JS/Cloudflare
        try {
            fetchAndParseStockUrl(FRUITYBLOX_STOCK_URL, knownFruitNames)
        } catch (primaryError: Exception) {
            if (primaryError is CancellationException) throw primaryError
            Log.w(TAG, "FruityBlox direct fetch failed (${primaryError.message}); falling back to Render API")
            fetchAndParseStockUrl(STOCK_URL, knownFruitNames)
        }
    }

    private suspend fun fetchAndParseStockUrl(
        targetUrl: String,
        knownFruitNames: List<String>
    ): RawStockData {
        val rawBody = fetchWithRetry(targetUrl)
        val trimmed = rawBody.trimStart()
        return if (trimmed.startsWith("{") || trimmed.startsWith("[") || trimmed.startsWith("\"")) {
            parseStockJson(rawBody)
        } else {
            parseStockFromHtmlOrText(rawBody, knownFruitNames)
        }
    }

    suspend fun fetchCustomTradingValues(url: String): List<TradingExternalEntry> = withContext(Dispatchers.IO) {
        val targetUrl = url.trim()
        validateHttpUrl(targetUrl)
        val rawBody = fetchWithRetry(targetUrl, maxAttempts = 2)
        parseTradingValuesJson(rawBody)
    }

    suspend fun fetchWikiFruitImages(
        knownFruitNames: List<String> = emptyList(),
        maxPages: Int = 4
    ): Map<String, String> = withContext(Dispatchers.IO) {
        val bestByFruit = HashMap<String, Pair<Int, String>>()
        val candidates = (knownFruitNames + CANONICAL_FRUIT_NAMES)
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinctBy { normalizeFruitKey(it) }

        var continueToken: String? = null
        var page = 0
        while (page < maxPages) {
            val baseUrl = "$WIKI_API_URL?action=query&generator=images&titles=Blox_Fruits&gimlimit=max&prop=imageinfo&iiprop=url&format=json"
            val url = if (continueToken != null) {
                "$baseUrl&gimcontinue=${URLEncoder.encode(continueToken, "UTF-8")}"
            } else {
                baseUrl
            }
            val rawBody = fetchWithRetry(url, maxAttempts = 2)
            val root = JSONObject(rawBody)
            val pagesObj = root.optJSONObject("query")?.optJSONObject("pages")
            if (pagesObj != null) {
                val keys = pagesObj.keys()
                while (keys.hasNext()) {
                    val pageKey = keys.next()
                    val pageObj = pagesObj.optJSONObject(pageKey) ?: continue
                    val title = pageObj.optString("title", "")
                    val infoArr = pageObj.optJSONArray("imageinfo") ?: continue
                    val imageUrl = infoArr.optJSONObject(0)?.optString("url", "")?.trim().orEmpty()
                    if (title.isBlank() || imageUrl.isBlank()) continue

                    val matched = extractWikiFruitMatchAndScore(title, candidates) ?: continue
                    val fruitKey = matched.first
                    val score = matched.second
                    val existing = bestByFruit[fruitKey]
                    if (existing == null || score > existing.first) {
                        bestByFruit[fruitKey] = score to cleanFandomCdnUrl(imageUrl)
                    }
                }
            }

            val nextToken = root.optJSONObject("continue")?.optString("gimcontinue", "")?.trim()
            if (nextToken.isNullOrBlank()) break
            continueToken = nextToken
            page++
        }

        bestByFruit.mapValues { it.value.second }
    }

    internal fun buildWikiSpecialFilePathUrl(fruitName: String): String {
        val trimmed = fruitName.trim()
        val fileStem = when (normalizeFruitKey(trimmed)) {
            "dragon", "dragoneast" -> "Dragon_(East)_Fruit.png"
            "dragonwest" -> "Dragon_(West)_Fruit.png"
            "trex" -> "T-Rex_Fruit.png"
            else -> {
                val base = trimmed
                    .replace("Fruit", "", ignoreCase = true)
                    .trim()
                    .replace(Regex("""\s+"""), "_")
                "${base}_Fruit.png"
            }
        }
        return "https://blox-fruits.fandom.com/wiki/Special:FilePath/${URLEncoder.encode(fileStem, "UTF-8").replace("+", "_")}"
    }

    internal fun cleanFandomCdnUrl(url: String): String {
        val trimmed = url.trim()
        return when {
            trimmed.startsWith("//") -> "https:$trimmed"
            trimmed.startsWith("http://") -> trimmed.replaceFirst("http://", "https://")
            else -> trimmed
        }
    }

    internal fun extractWikiFruitMatchAndScore(
        fileTitle: String,
        candidateFruitNames: List<String> = CANONICAL_FRUIT_NAMES
    ): Pair<String, Int>? {
        val cleanTitle = fileTitle.removePrefix("File:").removePrefix("file:").trim()
        val lower = cleanTitle.lowercase()
        val allowedExt = lower.endsWith(".png") ||
            lower.endsWith(".webp") ||
            lower.endsWith(".jpg") ||
            lower.endsWith(".jpeg")
        if (!allowedExt) return null

        val stem = cleanTitle.substringBeforeLast(".").trim()
        val stemLower = stem.lowercase()
        val stemNormalized = stemLower.replace("_", " ").replace(Regex("""\s+"""), " ").trim()

        val blockedTokens = listOf(
            "awakened", "showcase", "banner", "background", "wallpaper",
            "ability", "combo", "mastery", "old", "rework", "title", "badge"
        )
        if (blockedTokens.any { stemNormalized.contains(it) }) return null
        if (Regex("""\b[zxcvf]\b""").containsMatchIn(stemNormalized)) return null

        // Special handling for Dragon East/West variants
        if (stemNormalized.contains("dragon (east)") || stemNormalized.contains("dragon east")) {
            val score = if (stemNormalized.contains("fruit")) 100 else 88
            return "dragon" to score
        }
        if (stemNormalized.contains("dragon (west)") || stemNormalized.contains("dragon west")) {
            val score = if (stemNormalized.contains("fruit")) 98 else 86
            return "dragonwest" to score
        }

        for (fruitName in candidateFruitNames.sortedByDescending { it.length }) {
            val fLower = fruitName.lowercase()
            val fCompact = normalizeFruitKey(fruitName)
            val stemCompact = stemLower.replace(Regex("[^a-z0-9]"), "")

            val score = when {
                stemNormalized == "$fLower fruit" || stemCompact == "${fCompact}fruit" -> 100
                stemNormalized == "$fLower fruit icon" || stemCompact == "${fCompact}fruiticon" -> 95
                stemNormalized == "$fLower icon" || stemCompact == "${fCompact}icon" -> 90
                stemNormalized == "fruit $fLower" || stemCompact == "fruit${fCompact}" -> 88
                stemNormalized == fLower || stemCompact == fCompact -> 84
                else -> 0
            }
            if (score > 0) {
                return fCompact to score
            }
        }
        return null
    }

    suspend fun testEndpoint(url: String): ApiEndpointTestResult = withContext(Dispatchers.IO) {
        val targetUrl = url.trim()
        try {
            validateHttpUrl(targetUrl)
            val request = Request.Builder()
                .url(targetUrl)
                .header("Accept", "application/json, text/html, */*")
                .header("Accept-Language", "en-US,en;q=0.9,es;q=0.8")
                .header("User-Agent", BROWSER_USER_AGENT)
                .build()
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    return@withContext ApiEndpointTestResult(
                        url = targetUrl,
                        isSuccess = false,
                        httpCode = response.code,
                        summary = "HTTP ${response.code} (${response.message})"
                    )
                }
                val parsedPreview = runCatching {
                    val trimmed = body.trimStart()
                    val data = if (trimmed.startsWith("{") || trimmed.startsWith("[")) {
                        parseStockJson(body)
                    } else {
                        parseStockFromHtmlOrText(body)
                    }
                    "Normal: ${data.normalFruits.size}, Mirage: ${data.mirageFruits.size}"
                }.getOrNull()
                val preview = parsedPreview ?: body.replace("\n", " ").take(120)
                ApiEndpointTestResult(
                    url = targetUrl,
                    isSuccess = true,
                    httpCode = response.code,
                    summary = "HTTP ${response.code} OK • $preview"
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            ApiEndpointTestResult(
                url = targetUrl,
                isSuccess = false,
                httpCode = null,
                summary = e.localizedMessage ?: e.message ?: "Connection failed"
            )
        }
    }

    private fun validateHttpUrl(url: String) {
        require(url.startsWith("https://") || url.startsWith("http://")) {
            "Invalid URL scheme: must start with https:// or http://"
        }
    }

    private class NonRetryableHttpException(message: String) : IOException(message)

    private suspend fun fetchWithRetry(url: String, maxAttempts: Int = 3): String {
        var lastError: Exception? = null
        for (attempt in 1..maxAttempts) {
            try {
                val request = Request.Builder()
                    .url(url)
                    .header("Accept", "application/json, text/html, application/xhtml+xml, */*")
                    .header("Accept-Language", "en-US,en;q=0.9,es;q=0.8")
                    .header("User-Agent", BROWSER_USER_AGENT)
                    .build()
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        val code = response.code
                        val msg = "HTTP $code: ${response.message}"
                        if (code in setOf(400, 401, 403, 404)) {
                            throw NonRetryableHttpException(msg)
                        }
                        throw IOException(msg)
                    }
                    val body = response.body?.string().orEmpty()
                    if (body.isBlank()) {
                        throw IOException("Empty response body from $url")
                    }
                    return body
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: NonRetryableHttpException) {
                lastError = e
                Log.w(TAG, "Non-retryable error for $url: ${e.message}")
                break
            } catch (e: Exception) {
                lastError = e
                Log.w(TAG, "Attempt $attempt/$maxAttempts failed for $url: ${e.message}")
                if (attempt < maxAttempts) {
                    delay(1500L * attempt)
                }
            }
        }
        throw lastError ?: IOException("Unknown error fetching $url")
    }

    internal fun unwrapJsonValue(raw: String): Any {
        var current: Any = JSONTokener(raw.trim()).nextValue()
        var depth = 0
        while (current is String && depth < 4) {
            val trimmed = current.trim()
            if (trimmed.startsWith("{") || trimmed.startsWith("[") || trimmed.startsWith("\"")) {
                current = JSONTokener(trimmed).nextValue()
                depth++
            } else {
                break
            }
        }
        return current
    }

    internal fun parseAllFruitsJson(raw: String): List<BloxFruit> {
        val root = unwrapJsonValue(raw)
        val parsedList = mutableListOf<ParsedFruitInfo>()
        when (root) {
            is JSONArray -> {
                for (i in 0 until root.length()) {
                    parseFruitElement(root.get(i), null)?.let { parsedList.add(it) }
                }
            }
            is JSONObject -> {
                val arrayCandidate = findFirstArray(
                    root,
                    listOf("fruits", "data", "bloxfruits", "items", "results", "result", "catalog", "allFruits")
                )
                if (arrayCandidate != null) {
                    for (i in 0 until arrayCandidate.length()) {
                        parseFruitElement(arrayCandidate.get(i), null)?.let { parsedList.add(it) }
                    }
                } else {
                    val keys = root.keys()
                    while (keys.hasNext()) {
                        val key = keys.next()
                        val value = root.opt(key)
                        if (value is JSONObject) {
                            parseFruitElement(value, key)?.let { parsedList.add(it) }
                        } else if (value is JSONArray) {
                            for (i in 0 until value.length()) {
                                parseFruitElement(value.get(i), key)?.let { parsedList.add(it) }
                            }
                        }
                    }
                }
            }
        }

        return parsedList
            .distinctBy { normalizeFruitKey(it.name) }
            .map { info ->
                BloxFruit(
                    id = normalizeFruitKey(info.name),
                    name = info.name.trim(),
                    rarity = info.rarity ?: FruitRarity.COMMON,
                    beliPrice = info.beliPrice ?: 0L,
                    robuxPrice = info.robuxPrice ?: 0L,
                    imageUrl = info.imageUrl,
                    fruitType = info.fruitType ?: "Natural",
                    inNormalStock = false,
                    inMirageStock = false,
                    tradeValue = info.tradeValue,
                    demand = info.demand,
                    trend = info.trend,
                    valueUpdatedAt = info.valueUpdatedAt
                )
            }
    }

    internal fun parseStockJson(raw: String): RawStockData {
        val root = unwrapJsonValue(raw)
        val normalList = mutableListOf<ParsedFruitInfo>()
        val mirageList = mutableListOf<ParsedFruitInfo>()
        var apiTimestamp: String? = null

        when (root) {
            is JSONObject -> {
                val container = unwrapContainerObject(root)

                apiTimestamp = firstNonBlankString(
                    container,
                    listOf("updatedAt", "updated_at", "lastUpdated", "last_updated", "timestamp", "time", "date")
                ) ?: firstNonBlankString(
                    root,
                    listOf("updatedAt", "updated_at", "lastUpdated", "last_updated", "timestamp", "time", "date")
                )

                val normalKeys = listOf(
                    "normalStock", "normal_stock", "normal", "normalDealer", "normal_dealer",
                    "Normal", "Normal Stock", "currentStock", "current_stock", "stock",
                    "bloxFruitDealer", "dealer", "standard"
                )
                val mirageKeys = listOf(
                    "mirageStock", "mirage_stock", "mirage", "advancedStock", "advanced_stock",
                    "advancedDealer", "advanced_dealer", "Mirage", "Mirage Stock",
                    "advancedFruitDealer", "advanced"
                )

                val normalArray = findFirstArray(container, normalKeys)
                if (normalArray != null) {
                    for (i in 0 until normalArray.length()) {
                        parseFruitElement(normalArray.get(i), null)?.let { normalList.add(it) }
                    }
                } else {
                    findObjectArray(container, normalKeys)?.let { normalList.addAll(it) }
                }

                val mirageArray = findFirstArray(container, mirageKeys)
                if (mirageArray != null) {
                    for (i in 0 until mirageArray.length()) {
                        parseFruitElement(mirageArray.get(i), null)?.let { mirageList.add(it) }
                    }
                } else {
                    findObjectArray(container, mirageKeys)?.let { mirageList.addAll(it) }
                }
            }
            is JSONArray -> {
                for (i in 0 until root.length()) {
                    val elem = root.opt(i)
                    if (elem is JSONObject && (
                            elem.has("normalStock") || elem.has("normal_stock") ||
                                elem.has("mirageStock") || elem.has("mirage_stock") ||
                                elem.has("normal") || elem.has("mirage")
                            )
                    ) {
                        val sub = parseStockJson(elem.toString())
                        normalList.addAll(sub.normalFruits)
                        mirageList.addAll(sub.mirageFruits)
                        if (apiTimestamp == null) apiTimestamp = sub.apiTimestamp
                    } else {
                        parseFruitElement(elem, null)?.let { info ->
                            val dealerType = (elem as? JSONObject)?.let { obj ->
                                firstNonBlankString(obj, listOf("dealer", "stockType", "type", "shop"))
                            }?.lowercase() ?: ""
                            if (dealerType.contains("mirage") || dealerType.contains("advanced")) {
                                mirageList.add(info)
                            } else {
                                normalList.add(info)
                            }
                        }
                    }
                }
            }
        }

        return RawStockData(
            normalFruits = normalList.distinctBy { normalizeFruitKey(it.name) },
            mirageFruits = mirageList.distinctBy { normalizeFruitKey(it.name) },
            apiTimestamp = apiTimestamp
        )
    }

    private fun unwrapContainerObject(root: JSONObject): JSONObject {
        for (wrapperKey in listOf("data", "result", "response", "payload")) {
            val child = root.opt(wrapperKey)
            if (child is JSONObject) return child
            if (child is String && child.trim().startsWith("{")) {
                val parsed = runCatching { JSONObject(child.trim()) }.getOrNull()
                if (parsed != null) return parsed
            }
        }
        return root
    }

    internal fun parseStockFromHtmlOrText(
        raw: String,
        knownFruitNames: List<String> = emptyList()
    ): RawStockData {
        // 1. Try __NEXT_DATA__ script JSON (Next.js Pages Router)
        extractNextDataJson(raw)?.let { nextJson ->
            val fromNext = extractStockFromAnyJsonTree(nextJson)
            if (fromNext.normalFruits.isNotEmpty() || fromNext.mirageFruits.isNotEmpty()) {
                return fromNext
            }
        }

        // 2. Try Next.js App Router RSC payload (__next_f.push)
        extractStockFromNextFlight(raw)?.let { fromFlight ->
            if (fromFlight.normalFruits.isNotEmpty() || fromFlight.mirageFruits.isNotEmpty()) {
                return fromFlight
            }
        }

        // 3. Parse structured HTML / rendered innerText sections
        val dictionary = (knownFruitNames + CANONICAL_FRUIT_NAMES)
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinctBy { normalizeFruitKey(it) }
            .sortedByDescending { it.length }

        val plainText = if (raw.contains("<")) htmlToLinesText(raw) else raw
        val fromText = parseStockFromPlainText(plainText, dictionary)
        if (fromText.normalFruits.isNotEmpty() || fromText.mirageFruits.isNotEmpty()) {
            return fromText
        }

        val lower = raw.lowercase()
        if (
            lower.contains("cf-challenge") ||
            lower.contains("just a moment") ||
            lower.contains("enable javascript and cookies") ||
            lower.contains("attention required! | cloudflare")
        ) {
            throw IOException("FruityBlox requiere verificación del navegador. Abre 'FruityBlox Live' para ver y sincronizar el stock.")
        }

        throw IOException("No se encontró stock en la página HTML. Abre 'FruityBlox Live' para verlo y sincronizarlo.")
    }

    private fun extractNextDataJson(html: String): JSONObject? {
        val regex = Regex(
            """<script[^>]*id=["']__NEXT_DATA__["'][^>]*>(.*?)</script>""",
            setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
        )
        val match = regex.find(html) ?: return null
        val jsonText = match.groupValues.getOrNull(1)?.trim() ?: return null
        return runCatching { JSONObject(jsonText) }.getOrNull()
    }

    private fun extractStockFromAnyJsonTree(node: Any?): RawStockData {
        val normalList = mutableListOf<ParsedFruitInfo>()
        val mirageList = mutableListOf<ParsedFruitInfo>()
        var timestamp: String? = null

        fun visit(current: Any?, depth: Int) {
            if (current == null || depth > 8) return
            when (current) {
                is JSONObject -> {
                    val hasStockKey = current.keys().asSequence().any { key ->
                        val k = key.lowercase()
                        k.contains("normalstock") || k == "normal" ||
                            k.contains("miragestock") || k == "mirage" ||
                            k.contains("advancedstock") || k == "currentstock"
                    }
                    if (hasStockKey) {
                        val candidate = parseStockJson(current.toString())
                        normalList.addAll(candidate.normalFruits)
                        mirageList.addAll(candidate.mirageFruits)
                        if (timestamp == null) timestamp = candidate.apiTimestamp
                    }
                    val keys = current.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        visit(current.opt(k), depth + 1)
                    }
                }
                is JSONArray -> {
                    for (i in 0 until current.length()) {
                        visit(current.opt(i), depth + 1)
                    }
                }
            }
        }

        visit(node, 0)
        return RawStockData(
            normalFruits = normalList.distinctBy { normalizeFruitKey(it.name) },
            mirageFruits = mirageList.distinctBy { normalizeFruitKey(it.name) },
            apiTimestamp = timestamp
        )
    }

    private fun extractStockFromNextFlight(html: String): RawStockData? {
        val scriptRegex = Regex(
            """self\.__next_f\.push\(\[\s*\d+\s*,\s*"(.*?)"\s*\]\)""",
            setOf(RegexOption.DOT_MATCHES_ALL)
        )
        val chunks = scriptRegex.findAll(html).map { m ->
            m.groupValues[1]
                .replace("""\"""", "\"")
                .replace("""\\n""", "\n")
                .replace("""\/""", "/")
                .replace("""\\""", "\\")
        }.joinToString("\n")

        if (chunks.isBlank()) return null
        val keyRegex = Regex("""\"(normalStock|normal_stock|mirageStock|mirage_stock|normal|mirage|currentStock)\"\s*:\s*\[(.*?)\]""", RegexOption.DOT_MATCHES_ALL)
        val combined = JSONObject()
        for (match in keyRegex.findAll(chunks)) {
            val key = match.groupValues[1]
            val arrStr = "[${match.groupValues[2]}]"
            val arr = runCatching { JSONArray(arrStr) }.getOrNull() ?: continue
            if (!combined.has(key)) {
                combined.put(key, arr)
            }
        }
        if (combined.length() == 0) return null
        return parseStockJson(combined.toString())
    }

    private fun htmlToLinesText(html: String): String {
        return html
            .replace(Regex("""<script\b[^>]*>.*?</script>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)), "\n")
            .replace(Regex("""<style\b[^>]*>.*?</style>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)), "\n")
            .replace(Regex("""<noscript\b[^>]*>.*?</noscript>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)), "\n")
            .replace(Regex("""<img[^>]*alt=["']([^"']+)["'][^>]*>""", RegexOption.IGNORE_CASE)) { m ->
                "\n${m.groupValues[1]}\n"
            }
            .replace(Regex("""<(br|/?p|/?div|/?li|/?section|/?article|/?h[1-6]|/?tr|/?td|/?th)\b[^>]*>""", RegexOption.IGNORE_CASE), "\n")
            .replace(Regex("""<[^>]+>"""), " ")
            .replace("&amp;", "&")
            .replace("&nbsp;", " ")
            .replace("&#39;", "'")
            .replace("&apos;", "'")
            .replace("&quot;", "\"")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
    }

    private fun parseStockFromPlainText(
        text: String,
        dictionary: List<String>
    ): RawStockData {
        val lines = text.lines()
            .map { it.replace(Regex("""\s+"""), " ").trim() }
            .filter { it.isNotBlank() }

        val normalFound = LinkedHashMap<String, ParsedFruitInfo>()
        val mirageFound = LinkedHashMap<String, ParsedFruitInfo>()

        var activeSection: String? = null // "normal" or "mirage"
        var linesInSection = 0

        for (i in lines.indices) {
            val line = lines[i]
            val lower = line.lowercase()

            // Stop active section on unrelated historical / footer headings
            if (
                lower.contains("previous stock") ||
                lower.contains("recent stock") ||
                lower.contains("stock history") ||
                lower.contains("past stock") ||
                lower.contains("frequently asked") ||
                lower == "faq" ||
                lower.contains("all blox fruits") ||
                lower.contains("value list") ||
                lower.contains("join our discord")
            ) {
                activeSection = null
                linesInSection = 0
                continue
            }

            val isMirageHeading = (
                lower.contains("mirage stock") ||
                    lower.contains("mirage island stock") ||
                    lower.contains("advanced fruit dealer") ||
                    lower.contains("advanced stock") ||
                    lower.contains("mirage dealer")
                ) && line.length <= 64

            val isNormalHeading = (
                lower.contains("normal stock") ||
                    lower.contains("blox fruit dealer") ||
                    lower.contains("normal dealer") ||
                    lower == "current stock" ||
                    lower == "current normal stock"
                ) && !lower.contains("mirage") && !lower.contains("advanced") && line.length <= 64

            if (isMirageHeading) {
                activeSection = "mirage"
                linesInSection = 0
                continue
            }
            if (isNormalHeading) {
                activeSection = "normal"
                linesInSection = 0
                continue
            }

            if (activeSection == null) continue
            linesInSection++
            if (linesInSection > 60) {
                activeSection = null
                continue
            }

            val matchedFruit = matchFruitLine(line, dictionary)
            if (matchedFruit != null) {
                val key = normalizeFruitKey(matchedFruit.name)
                val nextLinePrice = lines.getOrNull(i + 1)?.let { extractPriceFromLine(it) }
                val finalInfo = matchedFruit.copy(
                    beliPrice = matchedFruit.beliPrice ?: nextLinePrice?.first,
                    robuxPrice = matchedFruit.robuxPrice ?: nextLinePrice?.second
                )
                if (activeSection == "mirage") {
                    mirageFound.putIfAbsent(key, finalInfo)
                } else {
                    normalFound.putIfAbsent(key, finalInfo)
                }
            }
        }

        return RawStockData(
            normalFruits = normalFound.values.toList(),
            mirageFruits = mirageFound.values.toList(),
            apiTimestamp = null
        )
    }

    private fun matchFruitLine(line: String, dictionary: List<String>): ParsedFruitInfo? {
        if (line.length > 70) return null
        val cleanedLine = line
            .replace(Regex("""^\d+[.)]\s*"""), "")
            .replace(Regex("""^[•\-*]\s*"""), "")
            .trim()
        val lowerCleaned = cleanedLine.lowercase()

        val candidateFruit = dictionary.firstOrNull { fruitName ->
            val fLower = fruitName.lowercase()
            lowerCleaned == fLower ||
                lowerCleaned == "$fLower fruit" ||
                lowerCleaned.startsWith("$fLower ") ||
                lowerCleaned.startsWith("$fLower:") ||
                lowerCleaned.startsWith("$fLower -") ||
                lowerCleaned.startsWith("$fLower$")
        } ?: return null

        // Avoid matching prose sentences like "Light mode" or "Dark theme" unless followed by price/fruit
        val remainder = lowerCleaned.removePrefix(candidateFruit.lowercase()).trim()
        if (remainder.isNotBlank()) {
            val validRemainder = remainder.startsWith("fruit") ||
                remainder.contains("$") ||
                remainder.contains("beli") ||
                remainder.contains("robux") ||
                remainder.any { it.isDigit() } ||
                remainder.contains("common") ||
                remainder.contains("uncommon") ||
                remainder.contains("rare") ||
                remainder.contains("legendary") ||
                remainder.contains("mythical")
            if (!validRemainder) return null
        }

        val prices = extractPriceFromLine(cleanedLine)
        return ParsedFruitInfo(
            name = candidateFruit,
            rarity = null,
            beliPrice = prices?.first,
            robuxPrice = prices?.second,
            imageUrl = null,
            fruitType = null,
            tradeValue = null,
            demand = null,
            trend = null,
            valueUpdatedAt = null
        )
    }

    private fun extractPriceFromLine(line: String): Pair<Long?, Long?>? {
        val beliMatch = Regex("""\$\s*([0-9][0-9,\.]*[kmKM]?)""").find(line)
        val robuxMatch = Regex("""(?:R\$|Robux)\s*([0-9][0-9,\.]*[kmKM]?)""", RegexOption.IGNORE_CASE).find(line)
        val plainNum = if (beliMatch == null && robuxMatch == null && line.matches(Regex("""^[0-9][0-9,]{2,}$"""))) {
            parseNumericAny(line)
        } else null
        val beli = beliMatch?.groupValues?.getOrNull(1)?.let { parseNumericAny(it) } ?: plainNum
        val robux = robuxMatch?.groupValues?.getOrNull(1)?.let { parseNumericAny(it) }
        return if (beli != null || robux != null) beli to robux else null
    }

    internal fun parseTradingValuesJson(raw: String): List<TradingExternalEntry> {
        val root = unwrapJsonValue(raw)
        val entries = mutableListOf<TradingExternalEntry>()
        val globalUpdatedAt = (root as? JSONObject)?.let {
            firstNonBlankString(it, listOf("updatedAt", "updated_at", "date", "lastUpdated"))
        }

        when (root) {
            is JSONArray -> {
                for (i in 0 until root.length()) {
                    val obj = root.optJSONObject(i) ?: continue
                    val name = firstNonBlankString(obj, listOf("name", "fruit", "fruitName", "title")) ?: continue
                    val value = parseNumberValue(obj, listOf("tradeValue", "value", "tradingValue", "price")) ?: continue
                    entries.add(
                        TradingExternalEntry(
                            fruitName = name,
                            tradeValue = value,
                            demand = firstNonBlankString(obj, listOf("demand")),
                            trend = firstNonBlankString(obj, listOf("trend")),
                            updatedAt = firstNonBlankString(obj, listOf("updatedAt", "updated_at", "date")) ?: globalUpdatedAt
                        )
                    )
                }
            }
            is JSONObject -> {
                val arr = findFirstArray(root, listOf("values", "fruits", "data", "items"))
                if (arr != null) {
                    return parseTradingValuesJson(arr.toString()).map {
                        it.copy(updatedAt = it.updatedAt ?: globalUpdatedAt)
                    }
                }
                val keys = root.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val valueObj = root.optJSONObject(key)
                    if (valueObj != null) {
                        val tradeVal = parseNumberValue(valueObj, listOf("tradeValue", "value", "tradingValue")) ?: continue
                        entries.add(
                            TradingExternalEntry(
                                fruitName = firstNonBlankString(valueObj, listOf("name", "fruitName")) ?: key,
                                tradeValue = tradeVal,
                                demand = firstNonBlankString(valueObj, listOf("demand")),
                                trend = firstNonBlankString(valueObj, listOf("trend")),
                                updatedAt = firstNonBlankString(valueObj, listOf("updatedAt", "date")) ?: globalUpdatedAt
                            )
                        )
                    } else {
                        val numeric = parseNumericAny(root.opt(key))
                        if (numeric != null) {
                            entries.add(
                                TradingExternalEntry(
                                    fruitName = key,
                                    tradeValue = numeric,
                                    demand = null,
                                    trend = null,
                                    updatedAt = globalUpdatedAt
                                )
                            )
                        }
                    }
                }
            }
        }
        return entries
    }

    private fun findObjectArray(obj: JSONObject, candidateKeys: List<String>): List<ParsedFruitInfo>? {
        for (key in candidateKeys) {
            val child = obj.optJSONObject(key) ?: continue
            val subArr = findFirstArray(child, listOf("fruits", "items", "data", "stock", "list"))
            if (subArr != null) {
                val res = mutableListOf<ParsedFruitInfo>()
                for (i in 0 until subArr.length()) {
                    parseFruitElement(subArr.get(i), null)?.let { res.add(it) }
                }
                return res
            }
        }
        return null
    }

    private fun findFirstArray(obj: JSONObject, keys: List<String>): JSONArray? {
        for (key in keys) {
            val direct = obj.opt(key)
            if (direct is JSONArray) return direct
            if (direct is String && direct.trim().startsWith("[")) {
                return runCatching { JSONArray(direct.trim()) }.getOrNull()
            }
        }
        val objKeys = obj.keys()
        while (objKeys.hasNext()) {
            val k = objKeys.next()
            if (keys.any { it.equals(k, ignoreCase = true) }) {
                val v = obj.opt(k)
                if (v is JSONArray) return v
                if (v is String && v.trim().startsWith("[")) {
                    return runCatching { JSONArray(v.trim()) }.getOrNull()
                }
            }
        }
        return null
    }

    private fun parseFruitElement(element: Any?, fallbackName: String?): ParsedFruitInfo? {
        return when (element) {
            is String -> {
                val clean = element.trim()
                if (clean.isBlank()) null else ParsedFruitInfo(
                    name = clean,
                    rarity = null,
                    beliPrice = null,
                    robuxPrice = null,
                    imageUrl = null,
                    fruitType = null,
                    tradeValue = null,
                    demand = null,
                    trend = null,
                    valueUpdatedAt = null
                )
            }
            is JSONObject -> {
                val name = firstNonBlankString(
                    element,
                    listOf("name", "fruit", "fruitName", "fruit_name", "title", "displayName")
                ) ?: fallbackName ?: return null

                val rarityStr = firstNonBlankString(element, listOf("rarity", "tier", "grade", "category"))
                val typeStr = firstNonBlankString(element, listOf("type", "fruitType", "fruit_type", "element", "class"))
                val imageUrl = firstNonBlankString(element, listOf("image", "imageUrl", "image_url", "img", "icon", "thumbnail", "picture", "sprite"))
                    ?.let { cleanFandomCdnUrl(it) }
                val beli = parseNumberValue(element, listOf("beli", "beliPrice", "beli_price", "priceBeli", "price_beli", "price", "money", "cost"))
                val robux = parseNumberValue(element, listOf("robux", "robuxPrice", "robux_price", "priceRobux", "price_robux", "permanent", "perm", "permPrice"))
                val tradeValue = parseNumberValue(element, listOf("tradeValue", "trade_value", "tradingValue", "value"))
                val demand = firstNonBlankString(element, listOf("demand"))
                val trend = firstNonBlankString(element, listOf("trend"))
                val updated = firstNonBlankString(element, listOf("valueUpdatedAt", "updatedAt", "updated_at"))

                ParsedFruitInfo(
                    name = name,
                    rarity = rarityStr?.let { FruitRarity.fromRaw(it) },
                    beliPrice = beli,
                    robuxPrice = robux,
                    imageUrl = imageUrl,
                    fruitType = typeStr,
                    tradeValue = tradeValue,
                    demand = demand,
                    trend = trend,
                    valueUpdatedAt = updated
                )
            }
            else -> null
        }
    }

    private fun firstNonBlankString(obj: JSONObject, keys: List<String>): String? {
        for (key in keys) {
            if (!obj.has(key) || obj.isNull(key)) continue
            val value = obj.opt(key)
            if (value is String && value.isNotBlank() && value != "null") {
                return value.trim()
            }
        }
        return null
    }

    private fun parseNumberValue(obj: JSONObject, keys: List<String>): Long? {
        for (key in keys) {
            if (!obj.has(key) || obj.isNull(key)) continue
            val parsed = parseNumericAny(obj.opt(key))
            if (parsed != null) return parsed
        }
        return null
    }

    internal fun parseNumericAny(value: Any?): Long? {
        return when (value) {
            is Number -> value.toLong()
            is String -> {
                val cleaned = value.trim()
                    .replace("$", "")
                    .replace("R$", "")
                    .replace(",", "")
                    .replace(" ", "")
                    .lowercase()
                if (cleaned.isBlank()) return null
                when {
                    cleaned.endsWith("m") -> {
                        cleaned.removeSuffix("m").toDoubleOrNull()?.let { (it * 1_000_000).toLong() }
                    }
                    cleaned.endsWith("k") -> {
                        cleaned.removeSuffix("k").toDoubleOrNull()?.let { (it * 1_000).toLong() }
                    }
                    cleaned.contains(".") -> {
                        val numericStr = cleaned.filter { it.isDigit() || it == '.' }
                        numericStr.toDoubleOrNull()?.toLong()
                    }
                    else -> {
                        val digitsOnly = cleaned.filter { it.isDigit() }
                        digitsOnly.toLongOrNull()
                    }
                }
            }
            else -> null
        }
    }
}

fun normalizeFruitKey(name: String): String {
    return name.trim()
        .lowercase()
        .replace("fruit", "")
        .replace(Regex("[^a-z0-9]"), "")
}
