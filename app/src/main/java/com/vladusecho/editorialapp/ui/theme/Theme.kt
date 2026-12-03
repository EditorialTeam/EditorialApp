package com.vladusecho.editorialapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val EditorialLightColorScheme = lightColorScheme(
    primary = EditorialBlack,
    onPrimary = EditorialWhite,
    secondary = EditorialSurfaceVariant,
    onSecondary = EditorialBlack,
    background = EditorialWhite,
    onBackground = EditorialTextPrimary,
    surface = EditorialWhite,
    onSurface = EditorialTextPrimary,
    surfaceVariant = EditorialSurfaceVariant,
    onSurfaceVariant = EditorialTextSecondary,
    outline = EditorialBorder,
    outlineVariant = EditorialBorder,
    error = EditorialError,
    onError = EditorialWhite,
    errorContainer = EditorialErrorSurface,
    onErrorContainer = EditorialError
)

@Composable
fun EditorialAppTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = EditorialLightColorScheme,
        typography = Typography,
        content = content
    )
}
