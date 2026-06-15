package com.usbflasher.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// ─── Color Palette ────────────────────────────────────────────────────────────

val FlasherBlue    = Color(0xFF2979FF)
val FlasherCyan    = Color(0xFF00E5FF)
val FlasherGreen   = Color(0xFF00E676)
val FlasherRed     = Color(0xFFFF1744)
val FlasherOrange  = Color(0xFFFF6D00)
val FlasherYellow  = Color(0xFFFFD600)

val DarkBackground = Color(0xFF0A0E1A)
val DarkSurface    = Color(0xFF111827)
val DarkCard       = Color(0xFF1A2235)
val DarkBorder     = Color(0xFF1E2D40)

private val DarkColorScheme = darkColorScheme(
    primary          = FlasherBlue,
    onPrimary        = Color.White,
    primaryContainer = Color(0xFF0D47A1),
    secondary        = FlasherCyan,
    onSecondary      = Color(0xFF003D4C),
    tertiary         = FlasherGreen,
    background       = DarkBackground,
    onBackground     = Color(0xFFE8EAF0),
    surface          = DarkSurface,
    onSurface        = Color(0xFFCDD5E0),
    surfaceVariant   = DarkCard,
    onSurfaceVariant = Color(0xFF8A9BB5),
    error            = FlasherRed,
    outline          = DarkBorder
)

@Composable
fun USBFlasherTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography(),
        content = content
    )
}

// ─── OS Category Colors ───────────────────────────────────────────────────────

fun categoryColor(category: String): Color = when (category) {
    "WINDOWS"      -> Color(0xFF0078D4)   // Windows blue
    "LINUX"        -> FlasherOrange       // Linux orange
    "RASPBERRY_PI" -> Color(0xFFC51A4A)   // RPi red
    else           -> FlasherBlue
}
