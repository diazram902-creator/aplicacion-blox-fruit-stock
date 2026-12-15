package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.local.VibrationPatternOption
import com.example.data.model.FruitRarity
import com.example.data.model.UserPreferences
import com.example.data.remote.ApiEndpointTestResult
import com.example.data.remote.BloxFruitsApiClient
import com.example.i18n.AppStrings
import com.example.ui.theme.AbyssalBorder
import com.example.ui.theme.AbyssalCard
import com.example.ui.theme.MysticViolet
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OceanCyan
import com.example.ui.theme.OutOfStockCrimson
import com.example.ui.theme.OutOfStockCrimsonBg
import com.example.ui.theme.StockEmerald
import com.example.ui.theme.StockEmeraldBg
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TreasureGold

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    prefs: UserPreferences,
    userEmail: String,
    userName: String,
    strings: AppStrings,
    autoRefreshSeconds: Long = 60L,
    vibrationEnabled: Boolean = true,
    vibrationPattern: VibrationPatternOption = VibrationPatternOption.STANDARD,
    timerAlertsEnabled: Boolean = true,
    robloxUsername: String = "",
    apiTestResult: ApiEndpointTestResult? = null,
    isTestingApi: Boolean = false,
    onTestApiUrl: (String) -> Unit = {},
    onUpdateAutoRefresh: (Long) -> Unit = {},
    onUpdateVibration: (Boolean, VibrationPatternOption) -> Unit = { _, _ -> },
    onTestVibration: () -> Unit = {},
    onUpdateTimerAlerts: (Boolean) -> Unit = {},
    onUpdateRobloxUsername: (String) -> Unit = {},
    onPermissionNotice: (String) -> Unit = {},
    onAlertPresetRarity: (FruitRarity) -> Unit = {},
    onClearAllAlerts: () -> Unit = {},
    onSavePreferences: (UserPreferences) -> Unit,
    onTestAlarm: () -> Unit,
    onSendTestEmail: () -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    var language by remember(prefs.language) { mutableStateOf(prefs.language) }
    var notificationsEnabled by remember(prefs.notificationsEnabled) { mutableStateOf(prefs.notificationsEnabled) }
    var alarmSoundEnabled by remember(prefs.alarmSoundEnabled) { mutableStateOf(prefs.alarmSoundEnabled) }
    var notifyAllUpdates by remember(prefs.notifyAllUpdates) { mutableStateOf(prefs.notifyAllUpdates) }
    var alertEmail by remember(prefs.alertEmail) { mutableStateOf(prefs.alertEmail) }
    var normalInterval by remember(prefs.normalIntervalHours) { mutableStateOf(prefs.normalIntervalHours.toString()) }
    var mirageInterval by remember(prefs.mirageIntervalHours) { mutableStateOf(prefs.mirageIntervalHours.toString()) }
    var eventLabel by remember(prefs.eventLabel) { mutableStateOf(prefs.eventLabel) }
    var eventMinutesStr by remember { mutableStateOf("") }
    var tradingValuesUrl by remember(prefs.tradingValuesUrl) { mutableStateOf(prefs.tradingValuesUrl) }
    var stockApiUrl by remember(prefs.stockApiUrl) { mutableStateOf(prefs.stockApiUrl) }
    var allFruitsApiUrl by remember(prefs.allFruitsApiUrl) { mutableStateOf(prefs.allFruitsApiUrl) }
    var robloxDraft by remember(robloxUsername) { mutableStateOf(robloxUsername) }

    val buildUpdatedPrefs: (Long) -> UserPreferences = { targetEventMs ->
        prefs.copy(
            language = language,
            notificationsEnabled = notificationsEnabled,
            alarmSoundEnabled = alarmSoundEnabled,
            notifyAllUpdates = notifyAllUpdates,
            alertEmail = alertEmail.trim(),
            normalIntervalHours = (normalInterval.toLongOrNull() ?: 4L).coerceIn(1L, 24L),
            mirageIntervalHours = (mirageInterval.toLongOrNull() ?: 2L).coerceIn(1L, 24L),
            eventLabel = eventLabel.trim(),
            eventTargetEpochMs = targetEventMs,
            tradingValuesUrl = tradingValuesUrl.trim(),
            stockApiUrl = stockApiUrl.trim(),
            allFruitsApiUrl = allFruitsApiUrl.trim()
        )
    }

    val saveAllSettings = {
        val newEventTarget = eventMinutesStr.toLongOrNull()?.let { mins ->
            if (mins > 0L) System.currentTimeMillis() + mins * 60_000L else prefs.eventTargetEpochMs
        } ?: prefs.eventTargetEpochMs

        onSavePreferences(buildUpdatedPrefs(newEventTarget))
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        notificationsEnabled = granted
        onSavePreferences(buildUpdatedPrefs(prefs.eventTargetEpochMs).copy(notificationsEnabled = granted))
        if (!granted) {
            onPermissionNotice(
                if (strings.isSpanish) {
                    "Permiso de notificaciones denegado. Actívalo en Ajustes del sistema para recibir avisos."
                } else {
                    "Notification permission denied. Enable it in system Settings to receive alerts."
                }
            )
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("settings_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Language Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = AbyssalCard),
                border = BorderStroke(1.dp, AbyssalBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Language, contentDescription = null, tint = TreasureGold)
                        Text(
                            text = if (strings.isSpanish) "Idioma" else "Language",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilterChip(
                            selected = language == "es",
                            onClick = {
                                language = "es"
                                onSavePreferences(buildUpdatedPrefs(prefs.eventTargetEpochMs).copy(language = "es"))
                            },
                            label = { Text("Español") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = TreasureGold,
                                selectedLabelColor = ObsidianBg
                            ),
                            modifier = Modifier.testTag("lang_es_chip")
                        )
                        FilterChip(
                            selected = language == "en",
                            onClick = {
                                language = "en"
                                onSavePreferences(buildUpdatedPrefs(prefs.eventTargetEpochMs).copy(language = "en"))
                            },
                            label = { Text("English") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = TreasureGold,
                                selectedLabelColor = ObsidianBg
                            ),
                            modifier = Modifier.testTag("lang_en_chip")
                        )
                    }
                }
            }
        }

        // Notifications, Vibration, Alarm & Email Alert Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = AbyssalCard),
                border = BorderStroke(1.dp, AbyssalBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = MysticViolet)
                        Text(
                            text = if (strings.isSpanish) "Alarmas, Vibración y Notificaciones" else "Alarms, Vibration & Notifications",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                    }

                    SettingSwitchRow(
                        label = if (strings.isSpanish) "Activar notificaciones del dispositivo" else "Enable device notifications",
                        checked = notificationsEnabled,
                        onCheckedChange = { enabled ->
                            if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                val alreadyGranted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.POST_NOTIFICATIONS
                                ) == PackageManager.PERMISSION_GRANTED
                                if (alreadyGranted) {
                                    notificationsEnabled = true
                                    onSavePreferences(buildUpdatedPrefs(prefs.eventTargetEpochMs).copy(notificationsEnabled = true))
                                } else {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                            } else {
                                notificationsEnabled = enabled
                                onSavePreferences(buildUpdatedPrefs(prefs.eventTargetEpochMs).copy(notificationsEnabled = enabled))
                            }
                        }
                    )

                    SettingSwitchRow(
                        label = if (strings.isSpanish) "Vibración en notificaciones y alertas" else "Vibrate on notifications & alerts",
                        checked = vibrationEnabled,
                        onCheckedChange = { enabled ->
                            onUpdateVibration(enabled, vibrationPattern)
                        }
                    )

                    if (vibrationEnabled) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = if (strings.isSpanish) "Intensidad / patrón de vibración:" else "Vibration pattern:",
                                style = MaterialTheme.typography.labelMedium,
                                color = OceanCyan
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                VibrationPatternOption.entries.forEach { option ->
                                    val label = when (option) {
                                        VibrationPatternOption.SHORT -> if (strings.isSpanish) "Suave" else "Soft"
                                        VibrationPatternOption.STANDARD -> if (strings.isSpanish) "Estándar" else "Standard"
                                        VibrationPatternOption.INTENSE -> if (strings.isSpanish) "Intensa" else "Intense"
                                    }
                                    FilterChip(
                                        selected = vibrationPattern == option,
                                        onClick = { onUpdateVibration(true, option) },
                                        label = { Text(label) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = OceanCyan,
                                            selectedLabelColor = ObsidianBg
                                        ),
                                        modifier = Modifier.testTag("vibration_pattern_${option.id}")
                                    )
                                }
                            }
                        }
                    }

                    SettingSwitchRow(
                        label = if (strings.isSpanish) "Sonar alarma cuando aparezca fruta elegida" else "Play alarm when selected fruit is in stock",
                        checked = alarmSoundEnabled,
                        onCheckedChange = { enabled ->
                            alarmSoundEnabled = enabled
                            onSavePreferences(buildUpdatedPrefs(prefs.eventTargetEpochMs).copy(alarmSoundEnabled = enabled))
                        }
                    )

                    SettingSwitchRow(
                        label = if (strings.isSpanish) "Notificar en cada actualización de stock" else "Notify on every stock refresh",
                        checked = notifyAllUpdates,
                        onCheckedChange = { enabled ->
                            notifyAllUpdates = enabled
                            onSavePreferences(buildUpdatedPrefs(prefs.eventTargetEpochMs).copy(notifyAllUpdates = enabled))
                        }
                    )

                    SettingSwitchRow(
                        label = if (strings.isSpanish) "Avisar y vibrar cuando termine un Raid / Gacha" else "Notify & vibrate when Raid / Gacha timer ends",
                        checked = timerAlertsEnabled,
                        onCheckedChange = onUpdateTimerAlerts
                    )

                    OutlinedTextField(
                        value = alertEmail,
                        onValueChange = { alertEmail = it.take(120) },
                        label = {
                            Text(if (strings.isSpanish) "Correo destino para alertas" else "Target email for alerts")
                        },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = OceanCyan) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("alert_email_input")
                    )

                    Text(
                        text = if (strings.isSpanish) {
                            "Al detectar tu fruta o llegar un mensaje, el teléfono vibra, suena la alarma y puedes enviar el aviso por correo."
                        } else {
                            "When your selected fruit stocks or a trade message arrives, your device vibrates, plays an alert, and supports email dispatch."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onTestAlarm,
                            border = BorderStroke(1.dp, TreasureGold),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("test_alarm_button")
                        ) {
                            Text(
                                text = if (strings.isSpanish) "Probar alarma" else "Test Alarm",
                                color = TreasureGold
                            )
                        }
                        OutlinedButton(
                            onClick = onTestVibration,
                            border = BorderStroke(1.dp, MysticViolet),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("test_vibration_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Vibration,
                                contentDescription = null,
                                tint = MysticViolet,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (strings.isSpanish) "Vibrar" else "Vibrate",
                                color = MysticViolet
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = onSendTestEmail,
                        border = BorderStroke(1.dp, OceanCyan),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("test_email_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Email,
                            contentDescription = null,
                            tint = OceanCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (strings.isSpanish) "Enviar alerta de prueba por correo" else "Send test email alert",
                            color = OceanCyan
                        )
                    }

                    Text(
                        text = if (strings.isSpanish) {
                            "Atajos rápidos de alertas (${prefs.alertFruits.size} activas):"
                        } else {
                            "Quick alert presets (${prefs.alertFruits.size} active):"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = TreasureGold
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = false,
                            onClick = { onAlertPresetRarity(FruitRarity.MYTHICAL) },
                            label = { Text(if (strings.isSpanish) "+ Míticas" else "+ Mythicals") },
                            colors = FilterChipDefaults.filterChipColors(labelColor = TreasureGold)
                        )
                        FilterChip(
                            selected = false,
                            onClick = { onAlertPresetRarity(FruitRarity.LEGENDARY) },
                            label = { Text(if (strings.isSpanish) "+ Legendarias" else "+ Legendaries") },
                            colors = FilterChipDefaults.filterChipColors(labelColor = MysticViolet)
                        )
                        FilterChip(
                            selected = false,
                            onClick = { onAlertPresetRarity(FruitRarity.RARE) },
                            label = { Text(if (strings.isSpanish) "+ Raras" else "+ Rares") },
                            colors = FilterChipDefaults.filterChipColors(labelColor = OceanCyan)
                        )
                        if (prefs.alertFruits.isNotEmpty()) {
                            FilterChip(
                                selected = false,
                                onClick = onClearAllAlerts,
                                label = { Text(if (strings.isSpanish) "Limpiar alertas" else "Clear alerts") },
                                colors = FilterChipDefaults.filterChipColors(labelColor = OutOfStockCrimson)
                            )
                        }
                    }
                }
            }
        }

        // API Connection & Endpoints Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = AbyssalCard),
                border = BorderStroke(1.dp, OceanCyan.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.CloudSync, contentDescription = null, tint = OceanCyan)
                        Text(
                            text = if (strings.isSpanish) "Conexión API de Blox Fruits" else "Blox Fruits API Connection",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                    }

                    Text(
                        text = if (strings.isSpanish) {
                            "Fuente predeterminada: fruityblox.com/stock. También puedes cambiar a Render API o pegar otra URL compatible."
                        } else {
                            "Default source: fruityblox.com/stock. You can also switch to Render API or paste another compatible URL."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = stockApiUrl.isBlank() || stockApiUrl.contains("fruityblox.com", ignoreCase = true),
                            onClick = { stockApiUrl = "" },
                            label = { Text("FruityBlox") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = TreasureGold,
                                selectedLabelColor = ObsidianBg
                            ),
                            modifier = Modifier.testTag("preset_fruityblox_chip")
                        )
                        FilterChip(
                            selected = stockApiUrl.contains("blox-fruits-api.onrender.com", ignoreCase = true),
                            onClick = { stockApiUrl = BloxFruitsApiClient.STOCK_URL },
                            label = { Text("Render API") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = OceanCyan,
                                selectedLabelColor = ObsidianBg
                            ),
                            modifier = Modifier.testTag("preset_render_chip")
                        )
                    }

                    OutlinedTextField(
                        value = stockApiUrl,
                        onValueChange = { stockApiUrl = it.take(500) },
                        label = {
                            Text(if (strings.isSpanish) "URL de Stock (opcional)" else "Stock Source URL (optional)")
                        },
                        placeholder = { Text(BloxFruitsApiClient.FRUITYBLOX_STOCK_URL) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("stock_api_url_input")
                    )

                    OutlinedTextField(
                        value = allFruitsApiUrl,
                        onValueChange = { allFruitsApiUrl = it.take(500) },
                        label = {
                            Text(if (strings.isSpanish) "URL API Todas las Frutas (opcional)" else "All Fruits API URL (optional)")
                        },
                        placeholder = { Text(BloxFruitsApiClient.ALL_FRUITS_URL) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("all_fruits_api_url_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                onTestApiUrl(stockApiUrl.trim().ifBlank { BloxFruitsApiClient.FRUITYBLOX_STOCK_URL })
                            },
                            enabled = !isTestingApi,
                            border = BorderStroke(1.dp, OceanCyan),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("test_stock_api_button")
                        ) {
                            if (isTestingApi) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = OceanCyan
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            Text(
                                text = if (strings.isSpanish) "Probar Stock" else "Test Stock",
                                color = OceanCyan
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                onTestApiUrl(allFruitsApiUrl.trim().ifBlank { BloxFruitsApiClient.ALL_FRUITS_URL })
                            },
                            enabled = !isTestingApi,
                            border = BorderStroke(1.dp, MysticViolet),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("test_catalog_api_button")
                        ) {
                            Text(
                                text = if (strings.isSpanish) "Probar Frutas" else "Test Fruits",
                                color = MysticViolet
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                stockApiUrl = ""
                                allFruitsApiUrl = ""
                            },
                            border = BorderStroke(1.dp, AbyssalBorder),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("reset_api_defaults_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.RestartAlt,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (strings.isSpanish) "Restaurar" else "Reset",
                                color = TextSecondary
                            )
                        }
                        Button(
                            onClick = saveAllSettings,
                            colors = ButtonDefaults.buttonColors(containerColor = TreasureGold, contentColor = ObsidianBg),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("save_api_urls_button")
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (strings.isSpanish) "Aplicar API" else "Apply API")
                        }
                    }

                    if (apiTestResult != null) {
                        val bg = if (apiTestResult.isSuccess) StockEmeraldBg else OutOfStockCrimsonBg
                        val fg = if (apiTestResult.isSuccess) StockEmerald else OutOfStockCrimson
                        Surface(
                            color = bg,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, fg.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("api_test_result_box")
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = apiTestResult.url,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                                Text(
                                    text = apiTestResult.summary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = fg
                                )
                            }
                        }
                    }
                }
            }
        }

        // Timers & Trading Source Config Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = AbyssalCard),
                border = BorderStroke(1.dp, AbyssalBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Schedule, contentDescription = null, tint = OceanCyan)
                        Text(
                            text = if (strings.isSpanish) "Horarios y Fuente de Valores" else "Schedules & Values Source",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = normalInterval,
                            onValueChange = { normalInterval = it.filter { c -> c.isDigit() }.take(2) },
                            label = { Text(if (strings.isSpanish) "Normal (horas)" else "Normal (hours)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = mirageInterval,
                            onValueChange = { mirageInterval = it.filter { c -> c.isDigit() }.take(2) },
                            label = { Text(if (strings.isSpanish) "Avanzado (horas)" else "Advanced (hours)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Speed, contentDescription = null, tint = TreasureGold, modifier = Modifier.size(18.dp))
                        Text(
                            text = if (strings.isSpanish) "Frecuencia de actualización en vivo:" else "Live auto-refresh interval:",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(30L to "30s", 60L to "60s", 120L to "2m", 300L to "5m").forEach { (sec, lbl) ->
                            FilterChip(
                                selected = autoRefreshSeconds == sec,
                                onClick = { onUpdateAutoRefresh(sec) },
                                label = { Text(lbl) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = TreasureGold,
                                    selectedLabelColor = ObsidianBg
                                )
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = eventLabel,
                            onValueChange = { eventLabel = it.take(60) },
                            label = { Text(if (strings.isSpanish) "Nombre del evento" else "Event name") },
                            singleLine = true,
                            modifier = Modifier.weight(1.4f)
                        )
                        OutlinedTextField(
                            value = eventMinutesStr,
                            onValueChange = { eventMinutesStr = it.filter { c -> c.isDigit() }.take(4) },
                            label = { Text(if (strings.isSpanish) "En (min)" else "In (min)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            Triple("Factory Raid", "90", OceanCyan),
                            Triple("Pirate Raid", "75", MysticViolet),
                            Triple("Mirage / Full Moon", "45", TreasureGold),
                            Triple("Boss / Event", "30", StockEmerald)
                        ).forEach { (presetName, mins, color) ->
                            FilterChip(
                                selected = eventLabel == presetName && eventMinutesStr == mins,
                                onClick = {
                                    eventLabel = presetName
                                    eventMinutesStr = mins
                                },
                                label = { Text("$presetName (${mins}m)") },
                                colors = FilterChipDefaults.filterChipColors(labelColor = color)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = tradingValuesUrl,
                        onValueChange = { tradingValuesUrl = it.take(500) },
                        label = {
                            Text(if (strings.isSpanish) "URL JSON de Valores de Trading (opcional)" else "Trading Values JSON URL (optional)")
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = saveAllSettings,
                        colors = ButtonDefaults.buttonColors(containerColor = TreasureGold, contentColor = ObsidianBg),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("save_settings_button")
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (strings.isSpanish) "Guardar configuración" else "Save Settings")
                    }
                }
            }
        }

        // Account Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = AbyssalCard),
                border = BorderStroke(1.dp, AbyssalBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.AccountCircle, contentDescription = null, tint = TreasureGold)
                        Column {
                            Text(
                                text = userName.ifBlank { "Google User" },
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White
                            )
                            Text(
                                text = userEmail,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = robloxDraft,
                            onValueChange = { robloxDraft = it.trim().take(32) },
                            label = {
                                Text(if (strings.isSpanish) "Usuario de Roblox (para chats)" else "Roblox Username (for chats)")
                            },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = OceanCyan) },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("roblox_username_input")
                        )
                        OutlinedButton(
                            onClick = { onUpdateRobloxUsername(robloxDraft) },
                            border = BorderStroke(1.dp, OceanCyan),
                            modifier = Modifier.testTag("save_roblox_username_button")
                        ) {
                            Text(if (strings.isSpanish) "Guardar" else "Save", color = OceanCyan)
                        }
                    }

                    OutlinedButton(
                        onClick = onSignOut,
                        border = BorderStroke(1.dp, OutOfStockCrimson),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sign_out_button")
                    ) {
                        Icon(Icons.Default.Logout, contentDescription = null, tint = OutOfStockCrimson)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.signOut, color = OutOfStockCrimson)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White,
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ObsidianBg,
                checkedTrackColor = TreasureGold
            )
        )
    }
}
