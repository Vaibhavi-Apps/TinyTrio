package com.tinytrio.games.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val NightColors = darkColorScheme(
    primary = NightArcade.Indigo,
    onPrimary = NightArcade.Text,
    primaryContainer = NightArcade.IndigoDk,
    onPrimaryContainer = NightArcade.Text,
    secondary = NightArcade.Coral,
    onSecondary = NightArcade.Text,
    secondaryContainer = NightArcade.CoralDk,
    onSecondaryContainer = NightArcade.Text,
    tertiary = NightArcade.Teal,
    onTertiary = NightArcade.Text,
    tertiaryContainer = NightArcade.TealDk,
    onTertiaryContainer = NightArcade.Text,
    error = NightArcade.Coral,
    onError = NightArcade.Text,
    errorContainer = NightArcade.CoralDk,
    onErrorContainer = NightArcade.Text,
    background = NightArcade.Bg,
    onBackground = NightArcade.Text,
    surface = NightArcade.Bg,
    onSurface = NightArcade.Text,
    surfaceVariant = NightArcade.Surface,
    onSurfaceVariant = NightArcade.Muted,
    surfaceContainerLowest = NightArcade.BgDeep,
    surfaceContainerLow = NightArcade.Surface,
    surfaceContainer = NightArcade.Surface,
    surfaceContainerHigh = NightArcade.Surface2,
    surfaceContainerHighest = NightArcade.Surface2,
    outline = NightArcade.Muted,
    outlineVariant = NightArcade.Line,
)

/** Always dark, never dynamic colour: the "Night Arcade" look is the brand. */
@Composable
fun TinyTrioTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = NightColors, typography = Typography, content = content)
}
