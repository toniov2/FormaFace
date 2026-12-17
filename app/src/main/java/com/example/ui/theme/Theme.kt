package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.model.MaterialPalettes

val ExpressiveShapes =
  Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
  )

@Composable
fun WatchStudioTheme(
  paletteId: String = MaterialPalettes.presets.first().id,
  useDynamicColor: Boolean = false,
  darkTheme: Boolean = true,
  content: @Composable () -> Unit,
) {
  val context = LocalContext.current
  val preset = MaterialPalettes.findById(paletteId)

  val targetScheme: ColorScheme =
    when {
      useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }
      darkTheme ->
        darkColorScheme(
          primary = preset.primary,
          onPrimary = preset.onPrimary,
          primaryContainer = preset.primaryContainer,
          onPrimaryContainer = preset.onPrimaryContainer,
          secondary = preset.secondary,
          onSecondary = Color(0xFF10201C),
          secondaryContainer = preset.secondaryContainer,
          onSecondaryContainer = preset.onSurface,
          tertiary = preset.tertiary,
          onTertiary = Color(0xFF280B16),
          tertiaryContainer = preset.tertiaryContainer,
          onTertiaryContainer = preset.onSurface,
          background = preset.background,
          onBackground = preset.onSurface,
          surface = preset.background,
          onSurface = preset.onSurface,
          surfaceVariant = preset.surfaceContainer,
          onSurfaceVariant = preset.onSurface.copy(alpha = 0.78f),
          surfaceContainerLow = preset.surfaceContainer.copy(alpha = 0.75f),
          surfaceContainer = preset.surfaceContainer,
          surfaceContainerHigh = preset.surfaceContainer.copy(alpha = 1f),
          outline = preset.primary.copy(alpha = 0.28f),
        )
      else ->
        lightColorScheme(
          primary = IndigoPrimaryContainer,
          onPrimary = Color.White,
          primaryContainer = IndigoOnPrimaryContainer,
          onPrimaryContainer = IndigoOnPrimary,
          secondary = MintSecondaryContainer,
          onSecondary = Color.White,
          tertiary = CoralTertiaryContainer,
          background = StudioBackgroundLight,
          surface = StudioSurfaceLight,
          surfaceVariant = StudioSurfaceContainerLight,
          outline = StudioOutlineLight,
        )
    }

  val animatedScheme = targetScheme

  MaterialTheme(
    colorScheme = animatedScheme,
    typography = Typography,
    shapes = ExpressiveShapes,
    content = content,
  )
}
