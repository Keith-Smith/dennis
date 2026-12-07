package com.example.familychorehub.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = HearthPrimary,
    onPrimary = HearthOnPrimary,
    primaryContainer = HearthPrimaryContainer,
    onPrimaryContainer = HearthOnPrimaryContainer,
    secondary = HearthSecondary,
    onSecondary = HearthOnPrimary,
    secondaryContainer = HearthSecondaryContainer,
    onSecondaryContainer = HearthOnSecondaryContainer,
    tertiary = HearthTertiary,
    onTertiary = HearthOnPrimary,
    tertiaryContainer = HearthTertiaryContainer,
    onTertiaryContainer = HearthOnTertiaryContainer,
    background = HearthBackground,
    onBackground = HearthOnBackground,
    surface = HearthSurface,
    onSurface = HearthOnSurface,
    surfaceVariant = HearthSurfaceVariant,
    onSurfaceVariant = HearthOnSurfaceVariant,
    outline = HearthOutline,
    outlineVariant = HearthOutlineVariant,
)

@Composable
fun FamilyChoreHubTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}
