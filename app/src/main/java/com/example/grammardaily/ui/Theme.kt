package com.example.grammardaily.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Calm teaching palette: green = "you can do it", amber = celebrate, teal = support.
private val LightColors = lightColorScheme(
    primary = Color(0xFF226B4F),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFA9F2CC),
    onPrimaryContainer = Color(0xFF003824),
    secondary = Color(0xFF3D6A56),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFC0EBD2),
    onSecondaryContainer = Color(0xFF002114),
    tertiary = Color(0xFF8A5A00),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFDEA6),
    onTertiaryContainer = Color(0xFF2C1700),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
    background = Color(0xFFF6FBF4),
    onBackground = Color(0xFF171D1A),
    surface = Color(0xFFF6FBF4),
    onSurface = Color(0xFF171D1A),
    surfaceVariant = Color(0xFFDCE5DD),
    onSurfaceVariant = Color(0xFF414944),
    outline = Color(0xFF717973)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8AD5AC),
    onPrimary = Color(0xFF003824),
    primaryContainer = Color(0xFF005235),
    onPrimaryContainer = Color(0xFFA9F2CC),
    secondary = Color(0xFFA5CFB8),
    onSecondary = Color(0xFF10271C),
    secondaryContainer = Color(0xFF293E32),
    onSecondaryContainer = Color(0xFFC0EBD2),
    tertiary = Color(0xFFF7BD48),
    onTertiary = Color(0xFF452B00),
    tertiaryContainer = Color(0xFF643F00),
    onTertiaryContainer = Color(0xFFFFDEA6),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF0F1512),
    onBackground = Color(0xFFDEE4DE),
    surface = Color(0xFF0F1512),
    onSurface = Color(0xFFDEE4DE),
    surfaceVariant = Color(0xFF414944),
    onSurfaceVariant = Color(0xFFC1C9C2),
    outline = Color(0xFF8B938C)
)

@Composable
fun GrammarDailyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
