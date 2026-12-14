package com.example.data.local

import android.content.Context
import android.content.SharedPreferences

data class LocalToolsConfig(
    val autoRefreshSeconds: Long = 60L,
    val gachaLevel: Int = 1500,
    val gachaCooldownEndMs: Long = 0L,
    val factoryCooldownEndMs: Long = 0L,
    val pirateRaidCooldownEndMs: Long = 0L,
    val customTimerLabel: String = "Mirage / Full Moon",
    val customTimerEndMs: Long = 0L,
    val completedChecklistIds: Set<String> = emptySet()
)

class LocalToolsStore(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("blox_tools_prefs", Context.MODE_PRIVATE)

    fun load(): LocalToolsConfig {
        return LocalToolsConfig(
            autoRefreshSeconds = prefs.getLong(KEY_AUTO_REFRESH_SEC, 60L).coerceIn(15L, 600L),
            gachaLevel = prefs.getInt(KEY_GACHA_LEVEL, 1500).coerceIn(50, 2600),
            gachaCooldownEndMs = prefs.getLong(KEY_GACHA_END_MS, 0L),
            factoryCooldownEndMs = prefs.getLong(KEY_FACTORY_END_MS, 0L),
            pirateRaidCooldownEndMs = prefs.getLong(KEY_PIRATE_END_MS, 0L),
            customTimerLabel = prefs.getString(KEY_CUSTOM_LABEL, "Mirage / Full Moon").orEmpty()
                .ifBlank { "Mirage / Full Moon" },
            customTimerEndMs = prefs.getLong(KEY_CUSTOM_END_MS, 0L),
            completedChecklistIds = prefs.getStringSet(KEY_CHECKLIST, emptySet()).orEmpty().toSet()
        )
    }

    fun saveAutoRefreshSeconds(seconds: Long) {
        prefs.edit().putLong(KEY_AUTO_REFRESH_SEC, seconds.coerceIn(15L, 600L)).apply()
    }

    fun saveGachaLevel(level: Int) {
        prefs.edit().putInt(KEY_GACHA_LEVEL, level.coerceIn(50, 2600)).apply()
    }

    fun saveTimerEnd(timerKey: String, endEpochMs: Long, customLabel: String? = null) {
        prefs.edit().apply {
            when (timerKey) {
                TIMER_GACHA -> putLong(KEY_GACHA_END_MS, endEpochMs)
                TIMER_FACTORY -> putLong(KEY_FACTORY_END_MS, endEpochMs)
                TIMER_PIRATE -> putLong(KEY_PIRATE_END_MS, endEpochMs)
                TIMER_CUSTOM -> {
                    putLong(KEY_CUSTOM_END_MS, endEpochMs)
                    if (!customLabel.isNullOrBlank()) {
                        putString(KEY_CUSTOM_LABEL, customLabel.trim().take(48))
                    }
                }
            }
        }.apply()
    }

    fun saveChecklistIds(ids: Set<String>) {
        prefs.edit().putStringSet(KEY_CHECKLIST, ids).apply()
    }

    companion object {
        const val TIMER_GACHA = "gacha"
        const val TIMER_FACTORY = "factory"
        const val TIMER_PIRATE = "pirate"
        const val TIMER_CUSTOM = "custom"

        private const val KEY_AUTO_REFRESH_SEC = "auto_refresh_sec"
        private const val KEY_GACHA_LEVEL = "gacha_level"
        private const val KEY_GACHA_END_MS = "gacha_end_ms"
        private const val KEY_FACTORY_END_MS = "factory_end_ms"
        private const val KEY_PIRATE_END_MS = "pirate_end_ms"
        private const val KEY_CUSTOM_LABEL = "custom_timer_label"
        private const val KEY_CUSTOM_END_MS = "custom_timer_end_ms"
        private const val KEY_CHECKLIST = "completed_checklist_ids"
    }
}
