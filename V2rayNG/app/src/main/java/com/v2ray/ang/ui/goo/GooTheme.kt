package com.v2ray.ang.ui.goo

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * GOO VPN palette. One accent rule: gold is the only brand colour, green only ever
 * means "connected", red only ever means "failed".
 */
object GooColors {
    val Background = Color(0xFF0B1220)
    val Surface = Color(0xFF131C2E)
    val SurfaceHigh = Color(0xFF1A2540)
    val Outline = Color(0xFF212E46)
    val Gold = Color(0xFFF2C14E)
    val GoldDim = Color(0xFF6B5C34)
    val Green = Color(0xFF34D399)
    val GreenDeep = Color(0xFF0F2A2A)
    val Red = Color(0xFFF87171)
    val RedDeep = Color(0xFF22141A)
    val TextPrimary = Color(0xFFE8EDF6)
    val TextSecondary = Color(0xFF94A3B8)
    val TextDim = Color(0xFF64748B)
    val OnGold = Color(0xFF12161F)
}

private val GooDarkScheme = darkColorScheme(
    primary = GooColors.Gold,
    onPrimary = GooColors.OnGold,
    primaryContainer = GooColors.SurfaceHigh,
    onPrimaryContainer = GooColors.Gold,
    secondary = GooColors.TextSecondary,
    onSecondary = GooColors.Background,
    secondaryContainer = GooColors.SurfaceHigh,
    onSecondaryContainer = GooColors.TextPrimary,
    tertiary = GooColors.Green,
    onTertiary = GooColors.Background,
    background = GooColors.Background,
    onBackground = GooColors.TextPrimary,
    surface = GooColors.Background,
    onSurface = GooColors.TextPrimary,
    surfaceVariant = GooColors.Surface,
    onSurfaceVariant = GooColors.TextSecondary,
    surfaceContainer = GooColors.Surface,
    surfaceContainerHigh = GooColors.SurfaceHigh,
    surfaceContainerHighest = GooColors.SurfaceHigh,
    outline = GooColors.Outline,
    outlineVariant = GooColors.Outline,
    error = GooColors.Red,
    onError = GooColors.Background,
    scrim = Color(0xCC000000)
)

private val GooTypography = Typography(
    displaySmall = TextStyle(fontSize = 34.sp, lineHeight = 42.sp, fontWeight = FontWeight.Bold),
    headlineSmall = TextStyle(fontSize = 24.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold),
    titleLarge = TextStyle(fontSize = 22.sp, lineHeight = 30.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 17.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 16.sp),
    labelLarge = TextStyle(fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold),
    labelMedium = TextStyle(fontSize = 13.sp, lineHeight = 18.sp)
)

/**
 * Wraps the whole app. Dark is the only mode for now; the app forces the dark theme
 * preference on first run (see ThemeManager), and an AMOLED variant can slot in here
 * later as a third scheme without touching any screen.
 */
@Composable
fun GooTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = GooDarkScheme,
        typography = GooTypography,
        content = content
    )
}
