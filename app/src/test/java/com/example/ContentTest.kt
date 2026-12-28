package com.example

import com.example.data.AartiData
import com.example.data.SaramrutData
import com.example.data.StotraData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class ContentTest {
  private val otherScript = Regex("""[\p{L}\p{M}&&[^\u0900-\u097F]]""")

  @Test
  fun `all 21 chapters are present`() {
    assertEquals(21, SaramrutData.adhyayList.size)
  }

  @Test
  fun `texts contain only Devanagari letters`() {
    SaramrutData.adhyayList.forEachIndexed { i, text ->
      assertFalse("chapter ${i + 1}", otherScript.containsMatchIn(text))
      assertFalse("description ${i + 1}", otherScript.containsMatchIn(SaramrutData.getAdhyayDescription(i)))
    }
    AartiData.aartiList.forEach { assertFalse(it.title, otherScript.containsMatchIn(it.content)) }
    StotraData.stotraList.forEach { assertFalse(it.title, otherScript.containsMatchIn(it.content)) }
  }
}
