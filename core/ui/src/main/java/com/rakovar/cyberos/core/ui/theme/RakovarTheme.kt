package com.rakovar.cyberos.core.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val RakovarBlack = Color(0xFF0A0B0E)
val RakovarGraphite = Color(0xFF14161C)
val RakovarSurfaceElevated = Color(0xFF1E212B)
val RakovarRed = Color(0xFFE52535)
val RakovarRedDark = Color(0xFFB71C28)
val RakovarTextPrimary = Color(0xFFF3F4F6)
val RakovarTextMuted = Color(0xFF9CA3AF)
val RakovarGreen = Color(0xFF22C55E)
val RakovarAmber = Color(0xFFF59E0B)

private val DarkColors = darkColorScheme(
    primary = RakovarRed,
    onPrimary = Color.White,
    secondary = Color(0xFF38BDF8),
    background = RakovarBlack,
    onBackground = RakovarTextPrimary,
    surface = RakovarGraphite,
    onSurface = RakovarTextPrimary,
    surfaceVariant = RakovarSurfaceElevated,
    onSurfaceVariant = RakovarTextMuted,
    error = Color(0xFFEF4444)
)

private val LightColors = lightColorScheme(
    primary = RakovarRedDark,
    onPrimary = Color.White,
    secondary = Color(0xFF0284C7),
    background = Color(0xFFF4F5F7),
    onBackground = Color(0xFF111827),
    surface = Color.White,
    onSurface = Color(0xFF111827),
    surfaceVariant = Color(0xFFE5E7EB),
    onSurfaceVariant = Color(0xFF4B5563)
)

@Composable
fun RakovarTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
