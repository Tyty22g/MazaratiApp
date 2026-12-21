package com.mazarati.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val EmeraldPrimary = Color(0xFF2E9E5B)
val EmeraldDeep = Color(0xFF0D3B2E)
val EmeraldSecondary = Color(0xFF145240)
val GoldAccent = Color(0xFFD4AF37)
val CreamBackground = Color(0xFFF5F6F4)
val CardSurfaceLight = Color(0xFFFFFFFF)
val DarkBackground = Color(0xFF121614)
val DarkSurface = Color(0xFF1B211E)
val DarkSurfaceVariant = Color(0xFF242B27)

private val LightColors = lightColorScheme(
    primary = EmeraldDeep,
    onPrimary = Color.White,
    secondary = GoldAccent,
    onSecondary = EmeraldDeep,
    tertiary = EmeraldPrimary,
    background = CreamBackground,
    onBackground = Color(0xFF181C19),
    surface = CardSurfaceLight,
    onSurface = Color(0xFF181C19),
    surfaceVariant = Color(0xFFE7EBE8),
    onSurfaceVariant = Color(0xFF5A635E)
)

private val DarkColors = darkColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    secondary = GoldAccent,
    onSecondary = Color(0xFF121614),
    tertiary = EmeraldSecondary,
    background = DarkBackground,
    onBackground = Color(0xFFF2F4F2),
    surface = DarkSurface,
    onSurface = Color(0xFFF2F4F2),
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Color(0xFFA0ACA5)
)

@Composable
fun MazaratiTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
