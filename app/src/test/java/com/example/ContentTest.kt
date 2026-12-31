package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.Texts
import com.example.utils.JapaManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Checks the texts in `assets/texts`. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ContentTest {
  private val context = ApplicationProvider.getApplicationContext<Context>()
  private val chapters by lazy { List(Texts.CHAPTER_COUNT) { Texts.chapter(context, it)!! } }
  private val prayers by lazy { Texts.aartis(context) + Texts.stotras(context) }

  private val otherScript = Regex("""[\p{L}\p{M}\p{Nd}&&[^\u0900-\u097F]]""")
  private val verseNumber = Regex("""॥\s*([०-९]+)\s*॥$""")

  /** Chapter 16 quotes three Sanskrit verses that have their own numbers, 1 to 3. */
  private val quotedVerses = setOf("गुरुर्ब्रह्माः", "आकाशात", "इदमेव")

  /**
   * Verses that do not have four parts and wait to be checked against a printed pothi.
   * Remove a verse from this list when its text is corrected.
   */
  private val versesToCheck = setOf(
    "4.12", "4.36", "4.40", "6.28", "7.6", "7.16", "9.1", "12.48", "13.21", "13.29",
    "16.16", "16.27", "16.32", "16.59", "17.51", "17.55", "18.31", "20.23"
  )

  /** The numbered verses of a chapter, as number to text without the number. */
  private fun verses(stanzas: List<String>): List<Pair<Int, String>> =
    stanzas.filter { it.substringBefore(' ') !in quotedVerses }.mapNotNull { stanza ->
      verseNumber.find(stanza)?.let { it.groupValues[1].toInt() to stanza.substring(0, it.range.first) }
    }

  @Test
  fun `every chapter opens and closes as it should`() {
    assertEquals(21, chapters.size)
    chapters.forEachIndexed { i, chapter ->
      assertTrue("description ${i + 1}", chapter.description.isNotBlank())
      assertTrue("start of chapter ${i + 1}", "॥ श्री गणेशाय नमः ॥" in chapter.stanzas.first())
      assertEquals("॥ श्रीस्वामीचरणार्पणमस्तु ॥ श्रीमस्तु शुभंभवती ॥", chapter.stanzas.last())
    }
  }

  @Test
  fun `mantras are complete and have their own ids`() {
    val mantras = Texts.mantras(context)
    assertEquals(mantras.size, mantras.map { it.id }.toSet().size)
    assertEquals(JapaManager.DEFAULT_MANTRA, mantras.first().id)
    mantras.forEach {
      assertTrue(it.id, it.title.isNotBlank() && it.text.isNotBlank())
      assertFalse(it.id, otherScript.containsMatchIn(it.title + it.text))
    }
  }

  @Test
  fun `verses are numbered in order with none missing`() {
    chapters.forEachIndexed { i, chapter ->
      val numbers = verses(chapter.stanzas).map { it.first }
      assertTrue("chapter ${i + 1}", numbers.isNotEmpty())
      assertEquals("chapter ${i + 1}", (1..numbers.size).toList(), numbers)
    }
  }

  @Test
  fun `every verse has four parts`() {
    val irregular = chapters.flatMapIndexed { i, chapter ->
      verses(chapter.stanzas)
        .filter { (_, text) ->
          val verse = text.substringAfterLast('\n').substringAfter("॥ श्री गणेशाय नमः ॥")
          verse.split('।').count { it.isNotBlank() } != 4
        }
        .map { (number, _) -> "${i + 1}.$number" }
    }
    assertEquals(versesToCheck, irregular.toSet())
  }

  @Test
  fun `aartis and stotras are complete`() {
    listOf(Texts.aartis(context) to 6, Texts.stotras(context) to 7).forEach { (list, count) ->
      assertEquals(list.indices.toList(), list.map { it.id })
      assertEquals(count, list.size)
      list.forEach { assertTrue(it.title, it.title.isNotBlank() && it.content.isNotBlank()) }
    }
  }

  @Test
  fun `texts contain only Devanagari letters and digits`() {
    chapters.forEachIndexed { i, chapter ->
      (chapter.stanzas + chapter.description).forEach {
        assertFalse("chapter ${i + 1}: $it", otherScript.containsMatchIn(it))
      }
    }
    prayers.forEach { assertFalse(it.title, otherScript.containsMatchIn(it.title + it.content)) }
  }

  @Test
  fun `the information about Swami quotes the Saramrut word for word`() {
    val topics = Texts.mahiti(context)
    assertEquals(6, topics.size)
    val words = { text: String -> text.replace(Regex("[^\u0900-\u0963]+"), " ").trim() }
    val number = { text: String -> text.map { '0' + (it - '०') }.joinToString("").toInt() }
    var quotes = 0
    topics.flatMap { it.paragraphs }.forEach { paragraph ->
      assertFalse(paragraph, otherScript.containsMatchIn(paragraph) || paragraph.isBlank())
      Regex("‘([^’]+)’ \\(सारामृत, अध्याय ([०-९]+), ओवी ([०-९]+)\\)").find(paragraph)?.destructured?.let { (quote, chapter, verse) ->
        val printed = verses(chapters[number(chapter) - 1].stanzas).first { it.first == number(verse) }.second
        assertTrue(quote, words(quote) in words(printed))
        quotes++
      }
    }
    assertEquals(4, quotes)
  }
}
