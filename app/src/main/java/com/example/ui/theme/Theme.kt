package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val CyberDarkColorScheme =
  darkColorScheme(
    primary = CyberNeonCyan,
    onPrimary = CyberVoid,
    primaryContainer = CyberSurfaceElevated,
    onPrimaryContainer = CyberNeonCyan,
    secondary = CyberNeonEmerald,
    onSecondary = CyberVoid,
    secondaryContainer = CyberSurfaceElevated,
    onSecondaryContainer = CyberNeonEmerald,
    tertiary = CyberNeonMagenta,
    onTertiary = CyberTextPrimary,
    background = CyberVoid,
    onBackground = CyberTextPrimary,
    surface = CyberSurface,
    onSurface = CyberTextPrimary,
    surfaceVariant = CyberSurfaceElevated,
    onSurfaceVariant = CyberTextSecondary,
    outline = CyberCardBorder,
    error = CyberNeonPink,
    onError = CyberTextPrimary,
  )

private val CyberShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
  )

@Composable
fun RsRownokTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = CyberDarkColorScheme,
    typography = Typography,
    shapes = CyberShapes,
    content = content,
  )
}
