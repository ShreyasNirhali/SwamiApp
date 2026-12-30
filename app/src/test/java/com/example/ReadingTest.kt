package com.example

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToNode
import com.example.ui.AppNavigation
import com.example.ui.theme.MyApplicationTheme
import com.example.utils.ReadingPosition
import com.example.utils.SettingsManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Runs the whole app, starting from the home screen. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h914dp-xhdpi")
class ReadingTest {
  @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()
  private val settings by lazy { SettingsManager.getInstance(rule.activity) }
  private val list get() = rule.onNode(hasScrollToIndexAction())

  @Before
  fun openApp() {
    settings.setReadingPosition(null)
    settings.setDarkMode(false)
    rule.setContent { MyApplicationTheme { AppNavigation() } }
  }

  private fun openChapter(number: String) {
    // How far down the card is depends on the length of the suvichar that is on.
    list.performScrollToNode(hasText("श्री स्वामी चरित्र सारामृत"))
    rule.onNodeWithText("श्री स्वामी चरित्र सारामृत").performClick()
    list.performScrollToNode(hasText("अध्याय $number"))
    rule.onNodeWithText("अध्याय $number").performClick()
    rule.waitForIdle()
  }

  private fun goBack() {
    rule.onNodeWithContentDescription("मागे जा").performClick()
    rule.waitForIdle()
  }

  @Test
  fun `continue reading returns to the same verse`() {
    rule.onNodeWithText("वाचन सुरू ठेवा").assertDoesNotExist()
    openChapter("३")
    list.performScrollToIndex(12)
    rule.waitForIdle()
    assertEquals(ReadingPosition(chapter = 2, item = 12), settings.readingPosition.value)
    goBack()
    goBack()
    rule.onNodeWithText("वाचन सुरू ठेवा").performClick()
    rule.onNode(hasText("॥१२॥", substring = true)).assertIsDisplayed()
  }

  @Test
  fun `opening another chapter does not lose the saved place`() {
    settings.setReadingPosition(ReadingPosition(chapter = 2, item = 12))
    openChapter("५")
    assertEquals(ReadingPosition(chapter = 2, item = 12), settings.readingPosition.value)
  }

  @Test
  fun `the end of a chapter leads to the next one`() {
    openChapter("१")
    list.performScrollToNode(hasText("पुढील अध्याय"))
    rule.onNodeWithText("मागील अध्याय").assertDoesNotExist()
    rule.waitForIdle()
    assertEquals(ReadingPosition(chapter = 1, item = 0), settings.readingPosition.value)
    rule.onNodeWithText("पुढील अध्याय").performClick()
    rule.onNodeWithText("अध्याय २").assertIsDisplayed()
    goBack()
    rule.onNodeWithText("एकूण २१ अध्याय").assertIsDisplayed()
  }

  @Test
  fun `finishing the last chapter clears the saved place`() {
    settings.setReadingPosition(ReadingPosition(chapter = 20, item = 5))
    rule.onNodeWithText("वाचन सुरू ठेवा").performClick()
    list.performScrollToNode(hasText("मागील अध्याय"))
    rule.onNodeWithText("पुढील अध्याय").assertDoesNotExist()
    rule.waitForIdle()
    assertNull(settings.readingPosition.value)
  }

  @Test
  fun `the home button switches dark mode`() {
    rule.onNodeWithContentDescription("रात्र वाचन सुरू करा").performClick()
    assertTrue(settings.darkMode.value)
    rule.onNodeWithContentDescription("रात्र वाचन बंद करा").assertIsDisplayed()
  }
}
