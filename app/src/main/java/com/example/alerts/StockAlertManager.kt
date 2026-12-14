package com.example.alerts

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.Ringtone
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.model.BloxFruit

class StockAlertManager(private val context: Context) {
    companion object {
        const val CHANNEL_ID = "blox_stock_alerts"
        private const val NOTIF_ID_FRUIT_MATCH = 1001
        private const val NOTIF_ID_STOCK_UPDATE = 1002
    }

    private var activeRingtone: Ringtone? = null

    init {
        ensureNotificationChannel()
    }

    private fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Blox Fruits Stock Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alerts when selected Blox Fruits appear in stock"
                enableVibration(true)
            }
            manager.createNotificationChannel(channel)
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
            postNotification(NOTIF_ID_FRUIT_MATCH, title, body)
        }
        if (alarmSoundEnabled) {
            playAlarmSoundAndVibrate()
        }
    }

    fun triggerStockUpdateNotification(
        normalCount: Int,
        mirageCount: Int,
        isSpanish: Boolean
    ) {
        if (!hasNotificationPermission()) return
        val title = if (isSpanish) "Stock de Blox Fruits actualizado" else "Blox Fruits Stock Updated"
        val body = if (isSpanish) {
            "Normal: $normalCount frutas • Avanzado/Mirage: $mirageCount frutas"
        } else {
            "Normal: $normalCount fruits • Advanced/Mirage: $mirageCount fruits"
        }
        postNotification(NOTIF_ID_STOCK_UPDATE, title, body)
    }

    private fun postNotification(id: Int, title: String, body: String) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        runCatching {
            NotificationManagerCompat.from(context).notify(id, builder.build())
        }
    }

    fun playAlarmSoundAndVibrate() {
        stopAlarm()
        runCatching {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val ringtone = RingtoneManager.getRingtone(context, uri)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                ringtone.audioAttributes = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            }
            ringtone.play()
            activeRingtone = ringtone
        }

        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                vm.defaultVibrator.vibrate(
                    VibrationEffect.createWaveform(longArrayOf(0, 350, 150, 350), -1)
                )
            } else {
                @Suppress("DEPRECATION")
                val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(
                        VibrationEffect.createWaveform(longArrayOf(0, 350, 150, 350), -1)
                    )
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(500)
                }
            }
        }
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
            data = Uri.parse("mailto:")
            putExtra(Intent.EXTRA_EMAIL, arrayOf(targetEmail.trim()))
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
        }
    }
}
