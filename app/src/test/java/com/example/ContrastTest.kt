package com.example

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import com.example.ui.components.SPOKEN_ALPHA
import com.example.ui.theme.DarkColorScheme
import com.example.ui.theme.DarkHeaderEnd
import com.example.ui.theme.DeepSaffron
import com.example.ui.theme.HeaderSaffron
import com.example.ui.theme.LightColorScheme
import org.junit.Assert.assertTrue
import org.junit.Test

/** Text must reach the 4.5:1 contrast that accessibility guidelines ask for. */
class ContrastTest {
  private fun contrast(a: Color, b: Color): Float {
    val (dark, light) = listOf(a.luminance(), b.luminance()).sorted()
    return (light + 0.05f) / (dark + 0.05f)
  }

  @Test
  fun `light theme text is readable`() = checkScheme(LightColorScheme)

  @Test
  fun `dark theme text is readable`() = checkScheme(DarkColorScheme)

  @Test
  fun `white is readable on the home header`() {
    listOf(DeepSaffron, HeaderSaffron, DarkHeaderEnd).forEach {
      assertTrue("$it", contrast(Color.White, it) >= 4.5f)
    }
  }

  private fun checkScheme(scheme: ColorScheme) {
    with(scheme) {
      val mark = primaryContainer.copy(alpha = SPOKEN_ALPHA)
      listOf(
        Triple("text being read aloud", onBackground, mark.compositeOver(background)),
        Triple("heading being read aloud", primary, mark.compositeOver(background)),
        Triple("question being read aloud", primary, mark.compositeOver(surfaceVariant)),
        Triple("answer being read aloud", onSurfaceVariant, mark.compositeOver(surfaceVariant)),
        Triple("primary on background", primary, background),
        Triple("primary on card", primary, surface),
        Triple("primary on pale card", primary, surfaceVariant),
        Triple("text on primary", onPrimary, primary),
        Triple("text on background", onBackground, background),
        Triple("text on card", onSurface, surface),
        Triple("secondary text on pale card", onSurfaceVariant, surfaceVariant),
        Triple("secondary text on card", onSurfaceVariant, surface),
        Triple("badge", onPrimaryContainer, primaryContainer),
        Triple("selected chip", onSecondaryContainer, secondaryContainer),
      ).forEach { (name, text, behind) ->
        val ratio = contrast(text, behind)
        assertTrue("$name is $ratio", ratio >= 4.5f)
      }
    }
  }
}
