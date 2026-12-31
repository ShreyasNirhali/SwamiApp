package com.example

import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.utils.JapaManager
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
  fun `the logo opens an email to us`() {
    show { AboutUsScreen(it) }
    rule.onNodeWithContentDescription("SPSN Technologies Logo").performScrollTo().performClick()
    val email = shadowOf(rule.activity).nextStartedActivity
    assertEquals(Intent.ACTION_SENDTO, email.action)
    assertTrue(email.dataString!!.startsWith("mailto:spsntechnologies@gmail.com?subject="))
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

  private fun assertWholeSwamiPicture() {
    show { HomeScreen(it) }
    val picture = rule.activity.getDrawable(R.drawable.swami_custom)!!
    val shown = rule.onNodeWithContentDescription("श्री स्वामी समर्थ").assertIsDisplayed().fetchSemanticsNode()
    assertEquals(
      picture.intrinsicWidth.toFloat() / picture.intrinsicHeight,
      shown.size.width.toFloat() / shown.size.height,
      0.01f
    )
    assertEquals(shown.size.height.toFloat(), shown.boundsInRoot.height, 1f)
  }

  @Test fun `home shows the whole Swami picture on a phone`() = assertWholeSwamiPicture()

  @Test
  @Config(qualifiers = "w800dp-h1280dp-xhdpi")
  fun `home shows the whole Swami picture on an upright tablet`() = assertWholeSwamiPicture()

  @Test
  @Config(qualifiers = "w1280dp-h800dp-land-xhdpi")
  fun `home shows the whole Swami picture on a sideways tablet`() = assertWholeSwamiPicture()

  @Test
  fun `japa count survives recreating the screen`() {
    val restoration = StateRestorationTester(rule)
    restoration.setContent { MyApplicationTheme { JapamalaScreen(rememberNavController()) } }
    fun mala(count: String) = rule.onNode(hasClickAction() and hasText(count) and hasText("/ १०८"))
    listOf("०", "१", "२").forEach { mala(it).performClick() }
    mala("३").assertIsDisplayed()
    restoration.emulateSavedInstanceStateRestore()
    mala("३").assertIsDisplayed()
  }

  @Test
  fun `a mantra can be chosen for the japa`() {
    show { JapamalaScreen(it) }
    rule.onNodeWithText("मंत्र बदला").performClick()
    rule.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("॥ श्री शनिदेव मंत्र ॥"))
    rule.onNodeWithText("॥ श्री शनिदेव मंत्र ॥").performClick()
    rule.onNodeWithText("जपासाठी आपला आवडता मंत्र निवडा").assertDoesNotExist()
    rule.onNodeWithText("ॐ प्रां प्रीं प्रौं सः शनैश्चराय नमः ॥", substring = true).assertIsDisplayed()
  }

  /** The dialog for typing is left out: Robolectric never settles with a text field in a dialog. */
  @Test
  fun `an own mantra is shown for the japa`() {
    JapaManager.getInstance(rule.activity).setCustomMantra("ॐ नमः शिवाय")
    show { JapamalaScreen(it) }
    rule.onNodeWithText("॥ माझा मंत्र ॥", substring = true).assertIsDisplayed()
    rule.onNodeWithText("ॐ नमः शिवाय", substring = true).assertIsDisplayed()
  }
}
