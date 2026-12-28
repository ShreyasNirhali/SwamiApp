package com.example

import android.content.Intent
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.lifecycle.Lifecycle
import androidx.navigation.compose.rememberNavController
import com.example.data.Texts
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.utils.ReadAloud
import com.example.utils.SettingsManager
import com.example.utils.paragraphs
import com.example.utils.spokenText
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotSame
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

/**
 * Listens to the reading pages. The simulated voice only starts speaking when a test calls
 * [voiceIsReady], and then says everything that is left without a pause.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h914dp-xhdpi")
class ListenTest {
  @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()
  private val marathi = Locale.forLanguageTag("mr-IN")
  private val voice get() = ShadowTextToSpeech.getLastTextToSpeechInstance()
  private val spoken get() = shadowOf(voice).spokenTextList

  @Before
  fun reset() {
    val settings = SettingsManager.getInstance(rule.activity)
    settings.setReadingPosition(null)
    settings.setSpeechSpeed(1f)
  }

  private fun openChapter(index: Int) = rule.setContent {
    MyApplicationTheme { CharitraReadingScreen(rememberNavController(), index) }
  }

  private fun press(button: String) {
    rule.onNodeWithContentDescription(button).performClick()
    rule.waitForIdle()
  }

  private fun listen() {
    rule.onNodeWithText("ऐका").performClick()
    rule.waitForIdle()
  }

  private fun voiceIsReady() {
    rule.runOnUiThread { shadowOf(voice).onInitListener.onInit(TextToSpeech.SUCCESS) }
    rule.waitForIdle()
  }

  private fun chapter(index: Int) = Texts.chapter(rule.activity, index)!!.stanzas.map(::spokenText)

  @Test
  fun `a chapter is read from start to end`() {
    ShadowTextToSpeech.addLanguageAvailability(marathi)
    openChapter(1)
    listen()
    voiceIsReady()
    assertEquals(chapter(1), spoken)
    rule.onNodeWithText("ऐका").assertIsDisplayed()
  }

  @Test
  fun `listening starts at the verse on the screen and follows the reading`() {
    ShadowTextToSpeech.addLanguageAvailability(marathi)
    openChapter(1)
    rule.onNode(hasScrollToIndexAction()).performScrollToIndex(12)
    rule.waitForIdle()
    listen()
    repeat(8) { press("पुढे") }
    rule.onNode(hasText("॥२०॥", substring = true)).assertIsDisplayed()
    press("मागे")
    voiceIsReady()
    assertEquals(chapter(1).drop(18), spoken)
  }

  @Test
  fun `pausing keeps the place`() {
    ShadowTextToSpeech.addLanguageAvailability(marathi)
    openChapter(1)
    listen()
    press("पुढे")
    press("थांबवा")
    voiceIsReady()
    assertTrue(spoken.isEmpty())
    press("पुढे ऐका")
    assertEquals(chapter(1).drop(1), spoken)
  }

  @Test
  fun `leaving the app pauses`() {
    ShadowTextToSpeech.addLanguageAvailability(marathi)
    openChapter(1)
    listen()
    rule.activityRule.scenario.moveToState(Lifecycle.State.CREATED)
    voiceIsReady()
    assertTrue(spoken.isEmpty())
    rule.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
    rule.onNodeWithContentDescription("पुढे ऐका").assertIsDisplayed()
  }

  @Test
  fun `the chosen speed is kept`() {
    openChapter(1)
    listen()
    rule.onNodeWithText("सामान्य").performClick()
    rule.onNodeWithText("संथ").assertIsDisplayed()
    assertEquals(0.75f, SettingsManager.getInstance(rule.activity).speechSpeed.value)
  }

  @Test
  fun `Google's voice is tried before saying that Marathi is missing`() {
    openChapter(1)
    listen()
    val first = voice
    voiceIsReady()
    assertNotSame(first, voice)
    rule.onNodeWithText("आवाज डाउनलोड करा").assertDoesNotExist()
    voiceIsReady()
    rule.onNodeWithText("आवाज डाउनलोड करा").performClick()
    assertEquals(
      TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA, shadowOf(rule.activity).nextStartedActivity.action
    )
    // Once the voice is there, the same button works.
    ShadowTextToSpeech.addLanguageAvailability(marathi)
    press("पुढे ऐका")
    voiceIsReady()
    assertEquals(chapter(1), spoken)
  }

  @Test
  fun `a voice on the phone is preferred to one that needs internet`() {
    ShadowTextToSpeech.addLanguageAvailability(marathi)
    val offline = Voice("offline", marathi, Voice.QUALITY_NORMAL, Voice.LATENCY_NORMAL, false, emptySet())
    val missing = Voice(
      "missing", marathi, Voice.QUALITY_HIGH, Voice.LATENCY_NORMAL, false,
      setOf(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED)
    )
    listOf(offline, missing).forEach(ShadowTextToSpeech::addVoice)
    openChapter(1)
    listen()
    voice.voice = Voice("online", marathi, Voice.QUALITY_HIGH, Voice.LATENCY_NORMAL, true, emptySet())
    voiceIsReady()
    assertEquals(offline, voice.voice)
  }

  @Test
  fun `aartis and stotras can be heard`() {
    ShadowTextToSpeech.addLanguageAvailability(marathi)
    rule.setContent { MyApplicationTheme { AartiReadingScreen(rememberNavController(), 1) } }
    listen()
    voiceIsReady()
    assertEquals(paragraphs(Texts.aartis(rule.activity)[1].content).map(::spokenText), spoken)
  }

  @Test
  fun `the tarak mantra links to its sung version`() {
    rule.setContent { MyApplicationTheme { AartiReadingScreen(rememberNavController(), 0) } }
    rule.onNodeWithText("गायलेला मंत्र YouTube वर ऐका").performClick()
    val opened = shadowOf(rule.activity).nextStartedActivity
    assertEquals(Intent.ACTION_VIEW, opened.action)
    assertEquals(Texts.aartis(rule.activity)[0].song!!.url, opened.dataString)
  }

  @Test
  fun `a stotra can be heard`() {
    ShadowTextToSpeech.addLanguageAvailability(marathi)
    rule.setContent { MyApplicationTheme { StotraReadingScreen(rememberNavController(), 5) } }
    listen()
    voiceIsReady()
    assertEquals(paragraphs(Texts.stotras(rule.activity)[5].content).map(::spokenText), spoken)
  }

  @Test
  fun `the information page opens the answer that is being read`() {
    ShadowTextToSpeech.addLanguageAvailability(marathi)
    rule.setContent { MyApplicationTheme { SwaminVishayiMahitiScreen(rememberNavController()) } }
    val answer = hasText("लाकूडतोड्याच्या", substring = true)
    rule.onNode(answer).assertDoesNotExist()
    listen()
    press("पुढे")
    press("पुढे")
    rule.onNode(answer).assertIsDisplayed()
  }

  @Test
  fun `the parayan and falshruti pages can be heard`() {
    ShadowTextToSpeech.addLanguageAvailability(marathi)
    rule.setContent { MyApplicationTheme { FalshrutiScreen(rememberNavController()) } }
    listen()
    voiceIsReady()
    assertEquals(22, spoken.size)
  }

  @Test
  fun `marks and verse numbers are not read out`() {
    assertEquals("जयजय श्री जगरक्षका, जगद्गुरु", spokenText("जयजय श्री जगरक्षका । जगद्गुरु ॥१॥"))
    assertEquals("निःशंक हो, रे", spokenText("नि:शंक हो ।\nरे ।।१।।"))
    assertEquals("वर्णाया मति दे यारे", spokenText("वर्णाया मति दे यारे॥धृ॥"))
    assertEquals("सद्गुरु स्वामी", spokenText("सद्-गुरु स्वामी !!"))
    assertEquals("इसवी सन १८५६ ते १८७८", spokenText("इसवी सन १८५६ ते १८७८"))
    val marks = Regex("""[।॥|!:़॑"]""")
    val numberAtEnd = Regex("""[०-९0-9]$""")
    val texts = List(Texts.CHAPTER_COUNT) { Texts.chapter(rule.activity, it)!!.stanzas }.flatten() +
      (Texts.aartis(rule.activity) + Texts.stotras(rule.activity)).flatMap { paragraphs(it.content) }
    texts.forEach {
      val said = spokenText(it)
      assertTrue(it, said.isNotBlank())
      assertFalse("$it -> $said", marks.containsMatchIn(said) || numberAtEnd.containsMatchIn(said))
    }
  }

  @Test
  fun `every reading page fits what a voice accepts`() {
    val limit = TextToSpeech.getMaxSpeechInputLength()
    List(Texts.CHAPTER_COUNT) { chapter(it) }.flatten().forEach { assertTrue(it.length < limit) }
  }
}
