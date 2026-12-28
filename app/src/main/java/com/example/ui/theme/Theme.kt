package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = Saffron,
    secondary = Gold,
    tertiary = SaffronDark,
    background = DarkBackground,
    surface = DarkSurface,
    onPrimary = White,
    onSecondary = DarkBackground,
    onBackground = TextLight,
    onSurface = TextLight,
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
