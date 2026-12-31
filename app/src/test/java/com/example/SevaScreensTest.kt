package com.example

import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import com.example.data.DailyThoughts
import com.example.data.FestivalKind
import com.example.data.Festivals
import com.example.data.Panchang
import com.example.reminders.ReminderSettings
import com.example.reminders.ReminderStore
import com.example.ui.AppNavigation
import com.example.ui.Screen
import com.example.ui.theme.MyApplicationTheme
import com.example.utils.Days
import com.example.utils.ParayanManager
import com.example.utils.ReadingPosition
import com.example.utils.SettingsManager
import com.example.utils.marathiTime
import com.example.utils.spokenText
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowTextToSpeech

/** The parayan plan, japa history, festivals, reminders and daily thought in the whole app. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h914dp-xhdpi")
class SevaScreensTest {
  @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()
  private val settings by lazy { SettingsManager.getInstance(rule.activity) }
  private val parayan by lazy { ParayanManager.getInstance(rule.activity) }
  private val list get() = rule.onNode(hasScrollToIndexAction())

  @Before
  fun reset() {
    settings.setReadingPosition(null)
    parayan.stop()
    ReminderStore.getInstance(rule.activity).save(ReminderSettings(festivals = false, today = false))
  }

  private fun openApp(route: String? = null) = rule.setContent { MyApplicationTheme { AppNavigation(route) } }

  private fun niche(name: String): SemanticsNodeInteraction {
    val node = hasContentDescription(name, substring = true)
    list.performScrollToNode(node)
    return rule.onNode(node)
  }

  @Test
  fun `reading a chapter to its end lights its lamp`() {
    openApp()
    niche("पारायण सुरू करा").performClick()
    list.performScrollToNode(hasText("७ दिवसांत"))
    rule.onNodeWithText("७ दिवसांत").performClick()
    rule.onNodeWithText("आज ३ अध्याय बाकी").assertIsDisplayed()
    rule.onNodeWithText("अध्याय १ वाचा").performClick()
    rule.waitForIdle()
    assertEquals(emptySet<Int>(), parayan.parayan.value!!.read)
    list.performScrollToNode(hasText("पुढील अध्याय"))
    rule.waitForIdle()
    assertEquals(setOf(0), parayan.parayan.value!!.read)
    rule.onNodeWithContentDescription("मागे जा").performClick()
    rule.onNodeWithText("आज २ अध्याय बाकी").assertIsDisplayed()
  }

  @Test
  fun `a chapter read from the printed book can be ticked`() {
    parayan.start(3)
    openApp(Screen.ParayanPlan.route)
    list.performScrollToNode(hasContentDescription("अध्याय २ वाचला"))
    rule.onNodeWithContentDescription("अध्याय २ वाचला").performClick().assertIsOn()
    assertEquals(setOf(1), parayan.parayan.value!!.read)
  }

  @Test
  fun `the thought opens its verse and keeps the saved place`() {
    val place = ReadingPosition(chapter = 2, item = 12)
    settings.setReadingPosition(place)
    parayan.start(1)
    openApp()
    val next = hasContentDescription("पुढील सुविचार")
    list.performScrollToNode(next)
    val source = rule.onNode(hasText("सारामृत, ", substring = true)).fetchSemanticsNode().config[SemanticsProperties.Text].first().text
    val thought = DailyThoughts.all(rule.activity).first { it.source == source }
    list.performScrollToNode(hasText("  पोथीत वाचा"))
    rule.onNodeWithText("  पोथीत वाचा").performClick()
    rule.onNode(hasText(thought.lines.last(), substring = true)).assertIsDisplayed()
    rule.waitForIdle()
    assertEquals(place, settings.readingPosition.value)
    assertEquals(emptySet<Int>(), parayan.parayan.value!!.read)
  }

  @Test
  fun `the thought is read aloud`() {
    ShadowTextToSpeech.addLanguageAvailability(Locale.forLanguageTag("mr-IN"))
    openApp()
    list.performScrollToNode(hasContentDescription("सुविचार ऐका"))
    fun shown() = rule.onNode(hasText("सारामृत, ", substring = true)).fetchSemanticsNode().config[SemanticsProperties.Text].first().text
    val first = shown()
    rule.onNodeWithContentDescription("सुविचार ऐका").performClick()
    rule.onNodeWithContentDescription("थांबवा").assertIsDisplayed().performClick()
    // The slider moves the voice, and it goes on from there.
    val slider = rule.onNodeWithContentDescription("सुविचार कुठपर्यंत ऐकला")
    slider.performSemanticsAction(SemanticsActions.SetProgress) { it(0.5f) }
    rule.waitForIdle()
    val place = slider.fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo].current
    assertEquals(0.5f, place, 0.2f)
    rule.onNodeWithContentDescription("सुविचार ऐका").performClick()
    rule.waitForIdle()
    assertEquals(place, slider.fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo].current, 0.001f)
    // Turning the page while listening reads the new one.
    rule.onNodeWithContentDescription("पुढील सुविचार").performClick()
    rule.waitForIdle()
    val thought = DailyThoughts.all(rule.activity).first { it.source == shown() }
    assertNotEquals(first, thought.source)
    val voice = shadowOf(ShadowTextToSpeech.getLastTextToSpeechInstance())
    rule.runOnUiThread { voice.onInitListener.onInit(TextToSpeech.SUCCESS) }
    rule.waitForIdle()
    assertEquals(listOf(spokenText(thought.lines.joinToString(" । "))), voice.spokenTextList)
    rule.onNodeWithContentDescription("सुविचार ऐका").assertIsDisplayed()
  }

  @Test
  fun `the thought is shared as a picture with its words`() {
    openApp()
    list.performScrollToNode(hasText("  पाठवा"))
    rule.onNodeWithText("  पाठवा").performClick()
    @Suppress("DEPRECATION")
    val shared = shadowOf(rule.activity).nextStartedActivity.getParcelableExtra<Intent>(Intent.EXTRA_INTENT)!!
    assertEquals("image/png", shared.type)
    val text = shared.getStringExtra(Intent.EXTRA_TEXT)!!
    assertTrue(text, DailyThoughts.all(rule.activity).any { it.lines.joinToString("\n") in text && it.source in text })
  }

  @Test
  fun `switching a bell on sets its alarm`() {
    openApp()
    niche("रोजची आठवण").performClick()
    rule.onNodeWithText("सकाळची घंटा").performClick()
    rule.waitForIdle()
    val alarms = rule.activity.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    assertEquals(1, shadowOf(alarms).scheduledAlarms.size)
  }

  @Test
  fun `the japa niche leads to the toran and on to the japamala`() {
    openApp()
    niche("जप नोंद").performClick()
    rule.onNodeWithText("जप तोरण").assertIsDisplayed()
    list.performScrollToNode(hasText("जप सुरू करा"))
    rule.onNodeWithText("जप सुरू करा").performClick()
    rule.onNodeWithText("डिजिटल जपमाळ").assertIsDisplayed()
  }

  @Test
  fun `a notification opens its page`() {
    openApp(Screen.Festivals.route)
    rule.onNodeWithText("उत्सव आणि पंचांग").assertIsDisplayed()
  }

  @Test
  fun `a sankashti shows when the moon rises in the chosen town`() {
    settings.setTown("पुणे")
    openApp(Screen.Festivals.route)
    // Once the calendar has run out there is nothing to look at.
    val day = Festivals.from(rule.activity, Days.of()).firstOrNull { it.kind == FestivalKind.SANKASHTI } ?: return
    val moon = hasContentDescription(Days.dayAndMonth(day.day), substring = true)
    if (rule.onAllNodes(moon).fetchSemanticsNodes().isEmpty()) rule.onNodeWithContentDescription("पुढील महिना").performClick()
    rule.onNode(moon).performClick()
    list.performScrollToNode(hasText("चंद्रोदय, पुणे"))
    val rise = marathiTime(day.moonriseIn(Panchang.get(rule.activity), "पुणे")!!)
    rule.onNode(hasText("चंद्रोदय, पुणे") and hasText(rise)).assertIsDisplayed()
    settings.setTown("नागपूर")
    rule.onNode(hasText("चंद्रोदय, नागपूर")).assertIsDisplayed()
    settings.setTown("पुणे")
  }

  @Test
  fun `an unknown page is ignored`() {
    openApp("charitra_reading/abc")
    rule.onNodeWithContentDescription("ॲप शेअर करा").assertIsDisplayed()
  }
}
