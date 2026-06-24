package com.pictionary.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = PrimaryViolet,
    onPrimary = TextLight,
    primaryContainer = PrimaryVioletDark,
    onPrimaryContainer = TextLight,
    secondary = AccentCoral,
    onSecondary = TextLight,
    secondaryContainer = AccentMint,
    onSecondaryContainer = TextDark,
    tertiary = AccentYellow,
    onTertiary = TextDark,
    background = SurfaceLight,
    onBackground = TextDark,
    surface = SurfaceWhite,
    onSurface = TextDark,
    surfaceVariant = Color(0xFFE8EAF6),
    onSurfaceVariant = TextMuted,
)

@Composable
fun PictionaryTheme(
    content: @Composable () -> Unit
) {
    val colorScheme = LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
