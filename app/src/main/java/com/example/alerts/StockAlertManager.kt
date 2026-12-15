package com.example.alerts

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.Build
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import com.example.MainActivity
import com.example.R
import com.example.data.local.VibrationPatternOption
import com.example.data.model.BloxFruit

class StockAlertManager(private val context: Context) {
    companion object {
        const val CHANNEL_ID = "blox_stock_alerts_v2"
        const val CHANNEL_ID_TIMERS = "blox_timer_alerts_v1"
        private const val NOTIF_ID_FRUIT_MATCH = 1001
        private const val NOTIF_ID_STOCK_UPDATE = 1002
        private const val NOTIF_ID_TIMER_READY = 1003
        private const val NOTIF_ID_PRIVATE_CHAT = 1004
    }

    private var activeRingtone: Ringtone? = null

    init {
        ensureNotificationChannels()
    }

    private fun ensureNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return

            val stockChannel = NotificationChannel(
                CHANNEL_ID,
                "Blox Fruits Stock Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alerts & vibration when selected Blox Fruits appear in stock"
                enableVibration(true)
                vibrationPattern = longArrayOf(0L, 300L, 140L, 350L)
                enableLights(true)
            }
            manager.createNotificationChannel(stockChannel)

            val timersChannel = NotificationChannel(
                CHANNEL_ID_TIMERS,
                "Raids, Gacha & Trade Chat",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Vibration & notifications for Raid/Gacha cooldowns and private trade chats"
                enableVibration(true)
                vibrationPattern = longArrayOf(0L, 220L, 120L, 260L)
                enableLights(true)
            }
            manager.createNotificationChannel(timersChannel)
        }
    }

    fun hasNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun triggerFruitMatchAlert(
        matchedFruits: List<BloxFruit>,
        notificationsEnabled: Boolean,
        alarmSoundEnabled: Boolean,
        vibrationEnabled: Boolean = true,
        vibrationPattern: VibrationPatternOption = VibrationPatternOption.STANDARD,
        isSpanish: Boolean
    ) {
        if (matchedFruits.isEmpty()) return

        val names = matchedFruits.joinToString(", ") { it.name }
        val title = if (isSpanish) {
            "¡Fruta en Stock! $names"
        } else {
            "Fruit in Stock! $names"
        }
        val body = if (isSpanish) {
            "Disponible ahora en Blox Fruits Dealer. Toca para ver precios."
        } else {
            "Available now in Blox Fruits Dealer. Tap to view prices."
        }

        if (notificationsEnabled && hasNotificationPermission()) {
            postNotification(
                channelId = CHANNEL_ID,
                id = NOTIF_ID_FRUIT_MATCH,
                title = title,
                body = body,
                vibrationEnabled = vibrationEnabled,
                pattern = patternForAlarm(vibrationPattern)
            )
        }
        if (alarmSoundEnabled) {
            playAlarmSound()
        }
        if (vibrationEnabled && (notificationsEnabled || alarmSoundEnabled)) {
            vibratePattern(patternForAlarm(vibrationPattern), isAlarm = alarmSoundEnabled)
        }
    }

    fun triggerStockUpdateNotification(
        normalCount: Int,
        mirageCount: Int,
        vibrationEnabled: Boolean = true,
        vibrationPattern: VibrationPatternOption = VibrationPatternOption.STANDARD,
        isSpanish: Boolean
    ) {
        val title = if (isSpanish) "Stock de Blox Fruits actualizado" else "Blox Fruits Stock Updated"
        val body = if (isSpanish) {
            "Normal: $normalCount frutas • Avanzado/Mirage: $mirageCount frutas"
        } else {
            "Normal: $normalCount fruits • Advanced/Mirage: $mirageCount fruits"
        }
        val pattern = patternForNotification(vibrationPattern)
        if (hasNotificationPermission()) {
            postNotification(
                channelId = CHANNEL_ID,
                id = NOTIF_ID_STOCK_UPDATE,
                title = title,
                body = body,
                vibrationEnabled = vibrationEnabled,
                pattern = pattern
            )
        }
        if (vibrationEnabled) {
            vibratePattern(pattern, isAlarm = false)
        }
    }

    fun triggerToolTimerNotification(
        timerLabel: String,
        notificationsEnabled: Boolean,
        vibrationEnabled: Boolean,
        vibrationPattern: VibrationPatternOption,
        isSpanish: Boolean
    ) {
        val title = if (isSpanish) {
            "⏰ ¡Tiempo completado! $timerLabel"
        } else {
            "⏰ Timer Ready! $timerLabel"
        }
        val body = if (isSpanish) {
            "Tu temporizador de $timerLabel ha llegado a 00:00:00."
        } else {
            "Your $timerLabel countdown has reached 00:00:00."
        }
        val pattern = patternForNotification(vibrationPattern)
        if (notificationsEnabled && hasNotificationPermission()) {
            postNotification(
                channelId = CHANNEL_ID_TIMERS,
                id = NOTIF_ID_TIMER_READY,
                title = title,
                body = body,
                vibrationEnabled = vibrationEnabled,
                pattern = pattern
            )
        }
        if (vibrationEnabled && notificationsEnabled) {
            vibratePattern(pattern, isAlarm = false)
        }
    }

    fun triggerPrivateChatNotification(
        senderName: String,
        messagePreview: String,
        notificationsEnabled: Boolean,
        vibrationEnabled: Boolean,
        vibrationPattern: VibrationPatternOption,
        isSpanish: Boolean
    ) {
        val title = if (isSpanish) {
            "💬 Nuevo mensaje de $senderName"
        } else {
            "💬 New message from $senderName"
        }
        val body = messagePreview.take(120)
        val pattern = patternForNotification(vibrationPattern)
        if (notificationsEnabled && hasNotificationPermission()) {
            postNotification(
                channelId = CHANNEL_ID_TIMERS,
                id = NOTIF_ID_PRIVATE_CHAT,
                title = title,
                body = body,
                vibrationEnabled = vibrationEnabled,
                pattern = pattern
            )
        }
        if (vibrationEnabled && notificationsEnabled) {
            vibratePattern(pattern, isAlarm = false)
        }
    }

    fun testVibration(patternOption: VibrationPatternOption) {
        vibratePattern(patternForAlarm(patternOption), isAlarm = false)
    }

    @SuppressLint("MissingPermission")
    private fun postNotification(
        channelId: String,
        id: Int,
        title: String,
        body: String,
        vibrationEnabled: Boolean,
        pattern: LongArray
    ) {
        if (!hasNotificationPermission()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setDefaults(NotificationCompat.DEFAULT_LIGHTS)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        if (vibrationEnabled) {
            builder.setVibrate(pattern)
        } else {
            builder.setVibrate(longArrayOf(0L))
        }

        try {
            NotificationManagerCompat.from(context).notify(id, builder.build())
        } catch (_: SecurityException) {
            // Permission may be revoked concurrently by user
        }
    }

    private fun playAlarmSound() {
        stopAlarm()
        runCatching {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                ?: return
            val ringtone = RingtoneManager.getRingtone(context, uri) ?: return
            ringtone.audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            ringtone.play()
            activeRingtone = ringtone
        }
    }

    fun vibratePattern(pattern: LongArray, isAlarm: Boolean) {
        runCatching {
            val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (vibrator == null || !vibrator.hasVibrator()) return

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val effect = VibrationEffect.createWaveform(pattern, -1)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    val attrs = VibrationAttributes.Builder()
                        .setUsage(
                            if (isAlarm) VibrationAttributes.USAGE_ALARM
                            else VibrationAttributes.USAGE_NOTIFICATION
                        )
                        .build()
                    vibrator.vibrate(effect, attrs)
                } else {
                    @Suppress("DEPRECATION")
                    val audioAttrs = AudioAttributes.Builder()
                        .setUsage(
                            if (isAlarm) AudioAttributes.USAGE_ALARM
                            else AudioAttributes.USAGE_NOTIFICATION
                        )
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(effect, audioAttrs)
                }
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(pattern, -1)
            }
        }
    }

    private fun patternForNotification(option: VibrationPatternOption): LongArray = when (option) {
        VibrationPatternOption.SHORT -> longArrayOf(0L, 160L)
        VibrationPatternOption.STANDARD -> longArrayOf(0L, 240L, 120L, 280L)
        VibrationPatternOption.INTENSE -> longArrayOf(0L, 350L, 120L, 350L, 120L, 420L)
    }

    private fun patternForAlarm(option: VibrationPatternOption): LongArray = when (option) {
        VibrationPatternOption.SHORT -> longArrayOf(0L, 240L, 120L, 240L)
        VibrationPatternOption.STANDARD -> longArrayOf(0L, 350L, 140L, 350L, 140L, 420L)
        VibrationPatternOption.INTENSE -> longArrayOf(0L, 450L, 120L, 450L, 120L, 550L, 120L, 550L)
    }

    fun stopAlarm() {
        runCatching {
            activeRingtone?.stop()
            activeRingtone = null
        }
    }

    fun buildAlertEmailIntent(
        targetEmail: String,
        fruits: List<BloxFruit>,
        timestampLabel: String,
        isSpanish: Boolean
    ): Intent {
        val fruitLines = fruits.joinToString("\n") { fruit ->
            val dealer = buildList {
                if (fruit.inNormalStock) add("Blox Fruit Dealer")
                if (fruit.inMirageStock) add("Advanced Fruit Dealer")
            }.joinToString(" & ").ifBlank { "Stock" }
            "• ${fruit.name} (${fruit.rarity.label(isSpanish)}) — $${fruit.beliPrice} Beli / R$${fruit.robuxPrice} [$dealer]"
        }
        val subject = if (isSpanish) {
            "Alerta BLOX FRUITS STOCK: Frutas disponibles"
        } else {
            "BLOX FRUITS STOCK Alert: Fruits Available"
        }
        val body = if (isSpanish) {
            "Actualización de stock ($timestampLabel):\n\n$fruitLines\n\nEnviado desde BLOX FRUITS STOCK."
        } else {
            "Stock update ($timestampLabel):\n\n$fruitLines\n\nSent from BLOX FRUITS STOCK."
        }
        return Intent(Intent.ACTION_SENDTO).apply {
            data = "mailto:".toUri()
            putExtra(Intent.EXTRA_EMAIL, arrayOf(targetEmail.trim()))
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
        }
    }
}
