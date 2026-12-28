package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.utils.JapaManager
import com.example.utils.JapaState
import java.util.Date
import java.util.concurrent.TimeUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class JapaManagerTest {
  private val prefs = ApplicationProvider.getApplicationContext<Context>()
    .getSharedPreferences("japa_test", Context.MODE_PRIVATE)
  private var now = Date()
  private fun manager() = JapaManager(prefs) { now }

  @Test
  fun `108 beads complete a mala`() {
    val japa = manager()
    repeat(107) { assertFalse(japa.addBead()) }
    assertTrue(japa.addBead())
    assertEquals(JapaState(beads = 0, malas = 1), japa.state.value)
  }

  @Test
  fun `count is kept after a restart`() {
    val japa = manager()
    repeat(110) { japa.addBead() }
    assertEquals(JapaState(beads = 2, malas = 1), manager().state.value)
  }

  @Test
  fun `a new day clears malas but keeps the unfinished mala`() {
    val japa = manager()
    repeat(110) { japa.addBead() }
    now = Date(now.time + TimeUnit.DAYS.toMillis(1))
    japa.refresh()
    assertEquals(JapaState(beads = 2, malas = 0), japa.state.value)
    japa.addBead()
    assertEquals(JapaState(beads = 3, malas = 0), manager().state.value)
  }
}
