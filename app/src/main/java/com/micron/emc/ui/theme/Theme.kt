package com.micron.emc.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val BgDarkBlue = Color(0xFF080D1A)
val CardBg = Color(0xFF111827)
val BorderBlue = Color(0xFF1E3A8A)
val CyanNeon = Color(0xFF00E5FF)
val RedDanger = Color(0xFFE53935)
val GreenSafe = Color(0xFF4CAF50)
val OrangeWarning = Color(0xFFFF9800)
val PurpleRam = Color(0xFF9C27B0)
val TextGray = Color(0xFF9CA3AF)

private val DarkColorScheme = darkColorScheme(
    primary = CyanNeon,
    secondary = GreenSafe,
    tertiary = PurpleRam,
    background = BgDarkBlue,
    surface = CardBg,
    onPrimary = Color.Black,
    onBackground = Color.White,
    onSurface = Color.White
)

@Composable
fun EMCControlTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        content = content
    )
}
