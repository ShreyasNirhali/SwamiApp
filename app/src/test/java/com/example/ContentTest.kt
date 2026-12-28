package com.example

import com.example.data.AartiData
import com.example.data.SaramrutData
import com.example.data.StotraData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class ContentTest {
  private val latin = Regex("[A-Za-z]")

  @Test
  fun `all 21 chapters are present`() {
    assertEquals(21, SaramrutData.adhyayList.size)
  }

  @Test
  fun `texts contain no Latin letters`() {
    SaramrutData.adhyayList.forEachIndexed { i, text ->
      assertFalse("chapter ${i + 1}", latin.containsMatchIn(text))
    }
    AartiData.aartiList.forEach { assertFalse(it.title, latin.containsMatchIn(it.content)) }
    StotraData.stotraList.forEach { assertFalse(it.title, latin.containsMatchIn(it.content)) }
  }
}
