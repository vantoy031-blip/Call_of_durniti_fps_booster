package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.example.model.AppLanguage

private val GamingDarkColorScheme = darkColorScheme(
  primary = NeonCyan,
  onPrimary = ObsidianVoid,
  primaryContainer = ColorContainerCyan,
  onPrimaryContainer = NeonCyan,
  secondary = ElectricBlue,
  onSecondary = TextPrimary,
  secondaryContainer = ElectricBlueDeep,
  onSecondaryContainer = TextPrimary,
  tertiary = StatusOptimal,
  onTertiary = ObsidianVoid,
  background = ObsidianVoid,
  onBackground = TextPrimary,
  surface = ObsidianSurface,
  onSurface = TextPrimary,
  surfaceVariant = ObsidianCard,
  onSurfaceVariant = TextSecondary,
  surfaceContainerLowest = ObsidianVoid,
  surfaceContainerLow = ObsidianSurface,
  surfaceContainer = ObsidianCard,
  surfaceContainerHigh = ObsidianCardElevated,
  surfaceContainerHighest = ObsidianCardElevated,
  outline = ObsidianBorder,
  outlineVariant = ObsidianBorder,
  error = StatusCritical,
  onError = TextPrimary,
  errorContainer = StatusCriticalBg,
  onErrorContainer = StatusCritical,
)

private val ColorContainerCyan
  get() = androidx.compose.ui.graphics.Color(0xFF0A2B36)

val GamingShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(22.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun CodFpsOptimizerTheme(
  language: AppLanguage = AppLanguage.ENGLISH,
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = GamingDarkColorScheme,
    typography = buildGamingTypography(language),
    shapes = GamingShapes,
    content = content,
  )
}
