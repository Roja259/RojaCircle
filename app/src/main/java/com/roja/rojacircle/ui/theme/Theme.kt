package com.roja.rojacircle.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// RojaCircle brand colours: friendly violet → pink, with a sky accent
// used for the live weather card.
val CircleViolet = Color(0xFF6C4CF1)
val CirclePink = Color(0xFFF15BB5)
val CircleSky = Color(0xFF3E9BDC)
val CircleDeep = Color(0xFF2B2340)

/** Gradient for the top bar, user bubbles, avatar and Send button. */
val CircleGradient = Brush.horizontalGradient(
    colors = listOf(CircleViolet, CirclePink)
)

/** Gradient for the live weather card. */
val WeatherGradient = Brush.linearGradient(
    colors = listOf(Color(0xFF3E7BDC), Color(0xFF6C4CF1))
)

private val LightColors = lightColorScheme(
    primary = CircleViolet,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE7DFFF),
    onPrimaryContainer = CircleDeep,
    secondary = CirclePink,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE0F1),
    onSecondaryContainer = CircleDeep,
    tertiary = CircleSky,
    background = Color(0xFFF6F2FF),
    onBackground = CircleDeep,
    surface = Color.White,
    onSurface = CircleDeep,
    surfaceVariant = Color(0xFFF0EBFF),
    onSurfaceVariant = Color(0xFF5A5170),
    outline = Color(0xFFD8CFF5)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFB9A7FF),
    onPrimary = Color(0xFF2B1660),
    primaryContainer = Color(0xFF3D2A7A),
    onPrimaryContainer = Color(0xFFE7DFFF),
    secondary = Color(0xFFFFA8D2),
    onSecondary = Color(0xFF5C1038),
    secondaryContainer = Color(0xFF6E2450),
    onSecondaryContainer = Color(0xFFFFE0F1),
    tertiary = Color(0xFF8FC7F2),
    background = Color(0xFF171221),
    onBackground = Color(0xFFF1EBFF),
    surface = Color(0xFF221A33),
    onSurface = Color(0xFFF1EBFF),
    surfaceVariant = Color(0xFF2E2445),
    onSurfaceVariant = Color(0xFFCFC4EA),
    outline = Color(0xFF4A3D6E)
)

private val CircleTypography = Typography(
    headlineSmall = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 21.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 21.sp
    ),
    bodyLarge = TextStyle(
        fontSize = 16.sp,
        lineHeight = 23.sp
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 18.sp
    )
)

@Composable
fun RojaCircleTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = CircleTypography,
        content = content
    )
}
