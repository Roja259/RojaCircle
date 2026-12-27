package com.roja.rojacircle.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val CirclePurple = Color(0xFF6C4CF1)
private val CirclePink = Color(0xFFF15BB5)

private val LightColors = lightColorScheme(
    primary = CirclePurple,
    onPrimary = Color.White,
    secondary = CirclePink,
    surfaceVariant = Color(0xFFF0EBFF),
    onSurfaceVariant = Color(0xFF2B2340)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFB9A7FF),
    onPrimary = Color(0xFF2B1660),
    secondary = Color(0xFFFFA8D2),
    surfaceVariant = Color(0xFF2A2438),
    onSurfaceVariant = Color(0xFFE6E0FF)
)

@Composable
fun RojaCircleTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
