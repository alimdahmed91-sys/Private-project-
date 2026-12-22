package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val BanglaLifeColorScheme = darkColorScheme(
  primary = BengalEmerald,
  onPrimary = BengalEmeraldDark,
  primaryContainer = ForestElevated,
  onPrimaryContainer = BengalEmeraldSoft,
  secondary = ShonarAmber,
  onSecondary = ShonarAmberDark,
  secondaryContainer = ColorTokens.AmberContainer,
  onSecondaryContainer = ShonarAmberSoft,
  tertiary = PadmaSky,
  onTertiary = PadmaSkyDark,
  error = CrimsonSun,
  onError = IvoryText,
  background = DeepJungleNight,
  onBackground = IvoryText,
  surface = ForestSurface,
  onSurface = IvoryText,
  surfaceVariant = ForestSurfaceVariant,
  onSurfaceVariant = SageMutedText,
  outline = ForestOutline,
  outlineVariant = ForestElevated,
)

private object ColorTokens {
  val AmberContainer = androidx.compose.ui.graphics.Color(0xFF3B2606)
}

val BanglaLifeShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(22.dp),
)

@Composable
fun BanglaLifeTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = BanglaLifeColorScheme,
    typography = AppTypography,
    shapes = BanglaLifeShapes,
    content = content,
  )
}
