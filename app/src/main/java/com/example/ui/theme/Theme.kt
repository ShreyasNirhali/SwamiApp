package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext

internal val DarkColorScheme = darkColorScheme(
    primary = LightSaffron,
    onPrimary = DarkBackground,
    primaryContainer = DarkHeaderEnd,
    onPrimaryContainer = TextLight,
    secondary = SoftGold,
    onSecondary = DarkBackground,
    secondaryContainer = DarkHeaderEnd,
    onSecondaryContainer = TextLight,
    tertiary = SaffronDark,
    background = DarkBackground,
    onBackground = TextLight,
    surface = DarkSurface,
    onSurface = TextLight,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = MutedSand,
    surfaceContainerLowest = DarkBackground,
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkSurface,
    surfaceContainerHigh = DarkSurfaceVariant,
    surfaceContainerHighest = DarkSurfaceVariant,
    outline = SandOutline,
    outlineVariant = MediumBrown,
)

internal val LightColorScheme = lightColorScheme(
    primary = DeepSaffron,
    primaryContainer = SoftGold,
    onPrimaryContainer = DarkBrown,
    secondary = SoftGold,
    secondaryContainer = SoftGold,
    onSecondaryContainer = DarkBrown,
    tertiary = SaffronDark,
    background = WarmIvory,
    surface = LightSurface,
    onPrimary = White,
    onSecondary = DarkBrown,
    onBackground = DarkBrown,
    onSurface = DarkBrown,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = MediumBrown,
    surfaceContainerLowest = WarmIvory,
    surfaceContainerLow = PaleIvory,
    surfaceContainer = PaleIvory,
    surfaceContainerHigh = LightSurfaceVariant,
    surfaceContainerHighest = LightSurfaceVariant,
    outline = SandOutline,
    outlineVariant = SandOutlineLight,
)

/** Behind the white text of a coloured header. */
fun headerBrush(darkTheme: Boolean): Brush = Brush.horizontalGradient(
    if (darkTheme) listOf(DarkHeaderStart, DarkHeaderEnd) else listOf(DeepSaffron, HeaderSaffron)
)

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = false,
  // Dynamic color is available on Android 12+
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }

      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
