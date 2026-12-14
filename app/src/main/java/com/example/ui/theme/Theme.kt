package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val BloxDarkColorScheme = darkColorScheme(
    primary = TreasureGold,
    onPrimary = ObsidianBg,
    primaryContainer = TreasureGoldMuted,
    onPrimaryContainer = TreasureGoldBright,
    secondary = MysticViolet,
    onSecondary = TextPrimary,
    secondaryContainer = MysticVioletDeep,
    onSecondaryContainer = Color(0xFFE5D4FF),
    tertiary = OceanCyan,
    onTertiary = ObsidianBg,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = MidnightSurface,
    onSurface = TextPrimary,
    surfaceVariant = AbyssalCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = MidnightSurface,
    surfaceContainer = AbyssalCard,
    surfaceContainerHigh = AbyssalCardElevated,
    outline = AbyssalBorder,
    outlineVariant = Color(0xFF1D284C),
    error = OutOfStockCrimson,
    onError = TextPrimary,
    errorContainer = OutOfStockCrimsonBg,
    onErrorContainer = Color(0xFFFCA5A5)
)

val BloxShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun BloxFruitsStockTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = BloxDarkColorScheme,
        typography = BloxTypography,
        shapes = BloxShapes,
        content = content
    )
}
