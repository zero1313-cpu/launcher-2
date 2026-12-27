package com.karal.terminalos.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.karal.terminalos.data.TerminalTheme

data class TerminalColors(
    val bg: Color,
    val bgAlt: Color,
    val primary: Color,
    val primaryDim: Color,
    val secondary: Color,
    val text: Color,
    val textDim: Color,
    val error: Color,
    val border: Color,
    val cursor: Color
)

fun terminalColorsFor(theme: TerminalTheme): TerminalColors = when (theme) {
    TerminalTheme.GREEN -> TerminalColors(
        bg = Color(0xFF050805),
        bgAlt = Color(0xFF0A120A),
        primary = Color(0xFF00FF66),
        primaryDim = Color(0xFF00AA44),
        secondary = Color(0xFF66FFAA),
        text = Color(0xFFB8FFCC),
        textDim = Color(0xFF5A8A66),
        error = Color(0xFFFF5555),
        border = Color(0xFF1A3A22),
        cursor = Color(0xFF00FF66)
    )
    TerminalTheme.AMBER -> TerminalColors(
        bg = Color(0xFF0A0700),
        bgAlt = Color(0xFF141000),
        primary = Color(0xFFFFB000),
        primaryDim = Color(0xFFCC8800),
        secondary = Color(0xFFFFD070),
        text = Color(0xFFFFE6A8),
        textDim = Color(0xFF8A7040),
        error = Color(0xFFFF5555),
        border = Color(0xFF3A2A10),
        cursor = Color(0xFFFFB000)
    )
    TerminalTheme.WHITE -> TerminalColors(
        bg = Color(0xFF050505),
        bgAlt = Color(0xFF101010),
        primary = Color(0xFFF0F0F0),
        primaryDim = Color(0xFFBBBBBB),
        secondary = Color(0xFFFFFFFF),
        text = Color(0xFFE0E0E0),
        textDim = Color(0xFF888888),
        error = Color(0xFFFF6666),
        border = Color(0xFF333333),
        cursor = Color(0xFFF0F0F0)
    )
    TerminalTheme.BLUE -> TerminalColors(
        bg = Color(0xFF04080D),
        bgAlt = Color(0xFF09121A),
        primary = Color(0xFF00AEEF),
        primaryDim = Color(0xFF0080B3),
        secondary = Color(0xFF7DD3FC),
        text = Color(0xFFCFEFFF),
        textDim = Color(0xFF5A7A8A),
        error = Color(0xFFFF5555),
        border = Color(0xFF163040),
        cursor = Color(0xFF00AEEF)
    )
}

val LocalTerminalColors = staticCompositionLocalOf { terminalColorsFor(TerminalTheme.GREEN) }

fun terminalColorScheme(c: TerminalColors): ColorScheme = darkColorScheme(
    primary = c.primary,
    onPrimary = c.bg,
    secondary = c.secondary,
    onSecondary = c.bg,
    background = c.bg,
    onBackground = c.text,
    surface = c.bgAlt,
    onSurface = c.text,
    error = c.error,
    onError = c.bg,
    outline = c.border
)

@Composable
fun KaralTerminalTheme(
    theme: TerminalTheme,
    fontScale: Float = 1f,
    content: @Composable () -> Unit
) {
    val colors = terminalColorsFor(theme)
    CompositionLocalProvider(LocalTerminalColors provides colors) {
        androidx.compose.material3.MaterialTheme(
            colorScheme = terminalColorScheme(colors),
            typography = terminalTypography(fontScale),
            content = content
        )
    }
}

fun terminalTypography(scale: Float): androidx.compose.material3.Typography {
    val mono = FontFamily.Monospace
    fun style(size: Float, weight: FontWeight = FontWeight.Normal, lh: Float = size * 1.35f) = TextStyle(
        fontFamily = mono,
        fontWeight = weight,
        fontSize = (size * scale).sp,
        lineHeight = (lh * scale).sp
    )
    return androidx.compose.material3.Typography(
        bodyLarge = style(16f),
        bodyMedium = style(14f),
        bodySmall = style(12f),
        titleLarge = style(22f, FontWeight.Bold),
        titleMedium = style(18f, FontWeight.Bold),
        titleSmall = style(16f, FontWeight.Bold),
        labelLarge = style(14f, FontWeight.Medium),
        labelMedium = style(12f, FontWeight.Medium),
        labelSmall = style(10f),
        headlineSmall = style(20f, FontWeight.Bold)
    )
}

object T {
    val colors: TerminalColors
        @Composable get() = LocalTerminalColors.current
}
