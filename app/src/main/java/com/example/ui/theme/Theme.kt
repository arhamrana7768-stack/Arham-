package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val StudioLightColorScheme =
  lightColorScheme(
    primary = StudioBlue,
    onPrimary = Color.White,
    primaryContainer = StudioSky,
    onPrimaryContainer = StudioDeepBlue,
    secondary = WhatsAppGreen,
    onSecondary = Color.White,
    secondaryContainer = WhatsAppGreenSoft,
    onSecondaryContainer = WhatsAppGreen,
    background = StudioCanvas,
    onBackground = StudioInk,
    surface = StudioSurface,
    onSurface = StudioInk,
    surfaceVariant = StudioSurfaceAlt,
    onSurfaceVariant = StudioMuted,
    outline = StudioBorder,
    outlineVariant = StudioBorder,
    error = StatusDanger,
    onError = Color.White,
    errorContainer = StatusDangerSoft,
    onErrorContainer = StatusDanger,
  )

@Composable
fun RanaRaheelStudioTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = StudioLightColorScheme,
    typography = Typography,
    content = content,
  )
}
