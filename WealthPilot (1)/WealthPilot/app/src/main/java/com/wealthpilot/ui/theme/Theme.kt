package com.wealthpilot.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// ── Palette ───────────────────────────────────────────────────────────────────

val PrimaryGreen   = Color(0xFF00C853)
val PrimaryDark    = Color(0xFF0D1B2A)
val SurfaceDark    = Color(0xFF1A2B3C)
val CardDark       = Color(0xFF1E3448)
val AccentBlue     = Color(0xFF2979FF)
val ProfitGreen    = Color(0xFF00E676)
val LossRed        = Color(0xFFFF5252)
val GoldYellow     = Color(0xFFFFD600)
val TextPrimary    = Color(0xFFECF0F1)
val TextSecondary  = Color(0xFF90A4AE)

private val DarkColorScheme = darkColorScheme(
    primary          = PrimaryGreen,
    onPrimary        = Color.Black,
    secondary        = AccentBlue,
    onSecondary      = Color.White,
    background       = PrimaryDark,
    onBackground     = TextPrimary,
    surface          = SurfaceDark,
    onSurface        = TextPrimary,
    surfaceVariant   = CardDark,
    onSurfaceVariant = TextSecondary,
    error            = LossRed,
    onError          = Color.White
)

@Composable
fun WealthPilotTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography  = Typography(),
        content     = content
    )
}
