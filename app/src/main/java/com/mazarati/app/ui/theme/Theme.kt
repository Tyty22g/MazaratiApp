package com.mazarati.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val EmeraldPrimary = Color(0xFF0D3B2E)
val EmeraldSecondary = Color(0xFF145240)
val GoldAccent = Color(0xFFD4AF37)
val CreamBackground = Color(0xFFF7F5EE)
val CardSurface = Color(0xFFFFFFFF)
val TextPrimary = Color(0xFF1A1C1A)
val TextSecondary = Color(0xFF5A635E)

private val LightColors = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    secondary = GoldAccent,
    onSecondary = EmeraldPrimary,
    tertiary = EmeraldSecondary,
    background = CreamBackground,
    onBackground = TextPrimary,
    surface = CardSurface,
    onSurface = TextPrimary,
    surfaceVariant = Color(0xFFEAE6D8),
    onSurfaceVariant = TextSecondary
)

private val DarkColors = darkColorScheme(
    primary = GoldAccent,
    onPrimary = EmeraldPrimary,
    secondary = EmeraldSecondary,
    onSecondary = Color.White,
    background = Color(0xFF0B1914),
    onBackground = Color(0xFFF0EDE4),
    surface = Color(0xFF12261F),
    onSurface = Color(0xFFF0EDE4),
    surfaceVariant = Color(0xFF1A352C),
    onSurfaceVariant = Color(0xFFB5C2BC)
)

@Composable
fun MazaratiTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
