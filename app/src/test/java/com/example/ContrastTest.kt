package com.example

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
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
  fun `text colours are readable on their backgrounds`() {
    with(LightColorScheme) {
      listOf(
        Triple("primary on background", primary, background),
        Triple("primary on card", primary, surface),
        Triple("primary on pale card", primary, surfaceVariant),
        Triple("white on primary", onPrimary, primary),
        Triple("white on header", onPrimary, HeaderSaffron),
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
