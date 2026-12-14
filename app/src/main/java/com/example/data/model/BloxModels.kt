package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class FruitRarity(
    val order: Int,
    val labelEs: String,
    val labelEn: String
) {
    COMMON(0, "Común", "Common"),
    UNCOMMON(1, "Poco común", "Uncommon"),
    RARE(2, "Rara", "Rare"),
    LEGENDARY(3, "Legendaria", "Legendary"),
    MYTHICAL(4, "Mítica", "Mythical");

    fun label(isSpanish: Boolean): String = if (isSpanish) labelEs else labelEn

    companion object {
        fun fromRaw(raw: String?): FruitRarity {
            val normalized = raw?.trim()?.lowercase() ?: return COMMON
            return when {
                normalized.contains("myth") || normalized.contains("mit") -> MYTHICAL
                normalized.contains("legend") -> LEGENDARY
                normalized.contains("rare") || normalized.contains("rara") -> RARE
                normalized.contains("uncommon") || normalized.contains("poco") -> UNCOMMON
                else -> COMMON
            }
        }
    }
}

data class BloxFruit(
    val id: String,
    val name: String,
    val rarity: FruitRarity,
    val beliPrice: Long,
    val robuxPrice: Long,
    val imageUrl: String?,
    val fruitType: String,
    val inNormalStock: Boolean,
    val inMirageStock: Boolean,
    val tradeValue: Long? = null,
    val demand: String? = null,
    val trend: String? = null,
    val valueUpdatedAt: String? = null
) {
    val isAvailableAnywhere: Boolean get() = inNormalStock || inMirageStock
}

enum class StockConnectionStatus {
    CONNECTING,
    LIVE,
    RETRYING,
    STALE,
    ERROR
}

data class StockSnapshot(
    val allFruits: List<BloxFruit> = emptyList(),
    val normalStockNames: Set<String> = emptySet(),
    val mirageStockNames: Set<String> = emptySet(),
    val status: StockConnectionStatus = StockConnectionStatus.CONNECTING,
    val lastSuccessEpochMs: Long? = null,
    val lastAttemptEpochMs: Long? = null,
    val errorMessage: String? = null,
    val apiStockTimestamp: String? = null,
    val tradingValuesUpdatedAt: String? = null
) {
    val normalFruits: List<BloxFruit>
        get() = allFruits.filter { it.inNormalStock }

    val mirageFruits: List<BloxFruit>
        get() = allFruits.filter { it.inMirageStock }
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class UserPreferences(
    @DocumentId val id: String = "",
    val userId: String = "",
    val language: String = "es",
    val notificationsEnabled: Boolean = true,
    val alarmSoundEnabled: Boolean = true,
    val notifyAllUpdates: Boolean = false,
    val alertEmail: String = "",
    val normalIntervalHours: Long = 4L,
    val mirageIntervalHours: Long = 2L,
    val eventLabel: String = "Full Moon / Sea Event",
    val eventTargetEpochMs: Long = 0L,
    val stockApiUrl: String = "",
    val allFruitsApiUrl: String = "",
    val tradingValuesUrl: String = "",
    val favoriteFruits: List<String> = emptyList(),
    val alertFruits: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StockHistoryEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val sourceStatus: String = "live",
    val normalFruits: List<String> = emptyList(),
    val mirageFruits: List<String> = emptyList(),
    val apiUpdatedAt: String = "",
    @ServerTimestamp val recordedAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CustomTradeValue(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fruitName: String = "",
    val tradeValue: Long = 0L,
    val demand: String = "Medium",
    val trend: String = "Stable",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class TradingExternalEntry(
    val fruitName: String,
    val tradeValue: Long,
    val demand: String?,
    val trend: String?,
    val updatedAt: String?
)

@Keep
@IgnoreExtraProperties
data class TradePost(
    @DocumentId val id: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val offeredFruits: List<String> = emptyList(),
    val wantedFruits: List<String> = emptyList(),
    val note: String = "",
    val status: String = "open",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TradeChat(
    @DocumentId val id: String = "",
    val participantUids: List<String> = emptyList(),
    val participantNames: Map<String, String> = emptyMap(),
    val lastMessage: String = "",
    val lastSenderUid: String = "",
    val tradeSummary: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TradeMessage(
    @DocumentId val id: String = "",
    val chatId: String = "",
    val senderUid: String = "",
    val senderName: String = "",
    val participantUids: List<String> = emptyList(),
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

