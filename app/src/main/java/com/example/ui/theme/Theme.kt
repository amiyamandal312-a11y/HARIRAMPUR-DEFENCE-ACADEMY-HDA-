package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val SscLightColorScheme =
  lightColorScheme(
    primary = SscNavy,
    onPrimary = Color.White,
    primaryContainer = SscBlueLight,
    onPrimaryContainer = SscNavyDark,
    secondary = SscBlue,
    onSecondary = Color.White,
    secondaryContainer = SscBlueSurface,
    onSecondaryContainer = SscNavy,
    tertiary = StatusMarkedPurple,
    onTertiary = Color.White,
    tertiaryContainer = StatusMarkedPurpleSoft,
    onTertiaryContainer = StatusMarkedPurple,
    background = CanvasBackground,
    onBackground = TextPrimary,
    surface = SurfaceWhite,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceMuted,
    onSurfaceVariant = TextSecondary,
    outline = BorderSlate,
    error = StatusNotAnsweredRed,
    onError = Color.White,
    errorContainer = StatusNotAnsweredRedSoft,
    onErrorContainer = StatusNotAnsweredRed,
  )

@Composable
fun SscCbtTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = SscLightColorScheme,
    typography = AppTypography,
    content = content,
  )
}
