package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val PulseWireDarkColorScheme = darkColorScheme(
  primary = PulsePrimary,
  onPrimary = PulseOnPrimary,
  primaryContainer = PulsePrimaryContainer,
  onPrimaryContainer = PulseOnPrimaryContainer,
  inversePrimary = PulseInversePrimary,
  secondary = PulseSecondary,
  onSecondary = PulseOnSecondary,
  secondaryContainer = PulseSecondaryContainer,
  onSecondaryContainer = PulseOnSecondaryContainer,
  tertiary = PulseTertiary,
  onTertiary = PulseOnTertiary,
  tertiaryContainer = PulseTertiaryContainer,
  onTertiaryContainer = PulseOnTertiaryContainer,
  background = PulseSurfaceContainerLowest,
  onBackground = PulseOnSurface,
  surface = PulseSurface,
  onSurface = PulseOnSurface,
  surfaceVariant = PulseSurfaceVariant,
  onSurfaceVariant = PulseOnSurfaceVariant,
  surfaceDim = PulseSurfaceDim,
  surfaceBright = PulseSurfaceBright,
  surfaceContainerLowest = PulseSurfaceContainerLowest,
  surfaceContainerLow = PulseSurfaceContainerLow,
  surfaceContainer = PulseSurfaceContainer,
  surfaceContainerHigh = PulseSurfaceContainerHigh,
  surfaceContainerHighest = PulseSurfaceContainerHighest,
  outline = PulseOutline,
  outlineVariant = PulseOutlineVariant,
  error = PulseError,
  onError = PulseOnError,
  errorContainer = PulseErrorContainer,
  onErrorContainer = PulseOnErrorContainer,
)

val PulseWireShapes = Shapes(
  extraSmall = RoundedCornerShape(4.dp),
  small = RoundedCornerShape(6.dp),
  medium = RoundedCornerShape(10.dp),
  large = RoundedCornerShape(14.dp),
  extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun PulseWireTheme(
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = PulseWireDarkColorScheme,
    typography = PulseWireTypography,
    shapes = PulseWireShapes,
    content = content,
  )
}
