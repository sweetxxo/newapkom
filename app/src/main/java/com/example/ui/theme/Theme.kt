package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
  primary = PrDarkPrimary,
  onPrimary = PrDarkOnPrimary,
  primaryContainer = PrDarkPrimaryContainer,
  onPrimaryContainer = PrDarkOnPrimaryContainer,
  secondary = PrDarkSecondary,
  onSecondary = PrDarkOnSecondary,
  secondaryContainer = PrDarkSecondaryContainer,
  onSecondaryContainer = PrDarkOnSecondaryContainer,
  tertiary = PrDarkTertiary,
  onTertiary = PrDarkOnTertiary,
  tertiaryContainer = PrDarkTertiaryContainer,
  onTertiaryContainer = PrDarkOnTertiaryContainer,
  error = PrDarkError,
  onError = PrDarkOnError,
  errorContainer = PrDarkErrorContainer,
  onErrorContainer = PrDarkOnErrorContainer,
  background = PrDarkBackground,
  onBackground = PrDarkOnBackground,
  surface = PrDarkSurface,
  onSurface = PrDarkOnSurface,
  surfaceVariant = PrDarkSurfaceVariant,
  onSurfaceVariant = PrDarkOnSurfaceVariant,
  outline = PrDarkOutline,
  outlineVariant = PrDarkOutlineVariant,
)

private val LightColorScheme = lightColorScheme(
  primary = PrPrimary,
  onPrimary = PrOnPrimary,
  primaryContainer = PrPrimaryContainer,
  onPrimaryContainer = PrOnPrimaryContainer,
  secondary = PrSecondary,
  onSecondary = PrOnSecondary,
  secondaryContainer = PrSecondaryContainer,
  onSecondaryContainer = PrOnSecondaryContainer,
  tertiary = PrTertiary,
  onTertiary = PrOnTertiary,
  tertiaryContainer = PrTertiaryContainer,
  onTertiaryContainer = PrOnTertiaryContainer,
  error = PrError,
  onError = PrOnError,
  errorContainer = PrErrorContainer,
  onErrorContainer = PrOnErrorContainer,
  background = PrBackground,
  onBackground = PrOnBackground,
  surface = PrSurface,
  onSurface = PrOnSurface,
  surfaceVariant = PrSurfaceVariant,
  onSurfaceVariant = PrOnSurfaceVariant,
  outline = PrOutline,
  outlineVariant = PrOutlineVariant,
)

val AppShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(14.dp),
  large = RoundedCornerShape(20.dp),
  extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun KontenPrTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    shapes = AppShapes,
    content = content,
  )
}
