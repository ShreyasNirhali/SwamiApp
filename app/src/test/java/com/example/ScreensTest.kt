package com.example

import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h914dp-xhdpi")
class ScreensTest {
  @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

  private fun show(screen: @Composable (NavController) -> Unit) {
    rule.setContent { MyApplicationTheme { screen(rememberNavController()) } }
    rule.onRoot().assertIsDisplayed()
  }

  @Test fun charitraList() = show { CharitraSaramrutScreen(it) }
  @Test fun charitraReading() = show { CharitraReadingScreen(it, 0) }
  @Test fun aartiList() = show { AartiSangrahScreen(it) }
  @Test fun aartiReading() = show { AartiReadingScreen(it, 1) }
  @Test fun stotraList() = show { StotraMantraSangrahScreen(it) }
  @Test fun stotraReading() = show { StotraReadingScreen(it, 0) }
  @Test fun parayan() = show { ParayanPaddhatiScreen(it) }
  @Test fun falshruti() = show { FalshrutiScreen(it) }
  @Test fun swamiInformation() = show { SwaminVishayiMahitiScreen(it) }

  @Test
  fun `about us opens and shows the logo`() {
    show { AboutUsScreen(it) }
    rule.onNodeWithContentDescription("SPSN Technologies Logo").performScrollTo().assertIsDisplayed()
  }

  @Test
  fun `home share button shares the Play Store link`() {
    show { HomeScreen(it) }
    rule.onNodeWithContentDescription("ॲप शेअर करा").performClick()
    val chooser = shadowOf(rule.activity).nextStartedActivity
    assertEquals(Intent.ACTION_CHOOSER, chooser.action)
    @Suppress("DEPRECATION")
    val shared = chooser.getParcelableExtra<Intent>(Intent.EXTRA_INTENT)!!
    assertTrue(
      shared.getStringExtra(Intent.EXTRA_TEXT)!!
        .contains("play.google.com/store/apps/details?id=${rule.activity.packageName}")
    )
  }

  @Test
  fun `japa count survives recreating the screen`() {
    val restoration = StateRestorationTester(rule)
    restoration.setContent { MyApplicationTheme { JapamalaScreen(rememberNavController()) } }
    listOf("०", "१", "२").forEach { rule.onNode(hasClickAction() and hasText(it)).performClick() }
    rule.onNodeWithText("३").assertIsDisplayed()
    restoration.emulateSavedInstanceStateRestore()
    rule.onNodeWithText("३").assertIsDisplayed()
  }
}
