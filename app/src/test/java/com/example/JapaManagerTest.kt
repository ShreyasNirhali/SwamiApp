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
    assertEquals(JapaState(beads = 0, malas = 1, total = 108), japa.state.value)
  }

  @Test
  fun `count is kept after a restart`() {
    val japa = manager()
    repeat(110) { japa.addBead() }
    assertEquals(JapaState(beads = 2, malas = 1, total = 110), manager().state.value)
  }

  @Test
  fun `a new day clears malas but keeps the unfinished mala`() {
    val japa = manager()
    repeat(110) { japa.addBead() }
    now = Date(now.time + TimeUnit.DAYS.toMillis(1))
    japa.refresh()
    assertEquals(JapaState(beads = 2, malas = 0, total = 2), japa.state.value)
    japa.addBead()
    assertEquals(JapaState(beads = 3, malas = 0, total = 3), manager().state.value)
  }

  @Test
  fun `the count saved by version 1_0 is kept`() {
    val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(now)
    prefs.edit().putInt("beads", 7).putInt("malas", 2).putString("date", today).commit()
    assertEquals(JapaState(beads = 7, malas = 2, total = 223), manager().state.value)
  }

  @Test
  fun `every mantra has its own count`() {
    val japa = manager()
    repeat(5) { japa.addBead() }
    japa.selectMantra("gayatri")
    assertEquals(JapaState(), japa.state.value)
    japa.addBead()
    japa.selectMantra(JapaManager.DEFAULT_MANTRA)
    assertEquals(5, japa.state.value.beads)
    japa.selectMantra("gayatri")
    assertEquals(1, manager().state.value.beads)
  }

  @Test
  fun `a bead can be taken back, also across a completed mala`() {
    val japa = manager()
    japa.removeBead()
    assertEquals(JapaState(), japa.state.value)
    repeat(108) { japa.addBead() }
    japa.removeBead()
    assertEquals(JapaState(beads = 107, malas = 0, total = 107), japa.state.value)
  }

  @Test
  fun `a shorter mala keeps the total and can be completed`() {
    val japa = manager()
    repeat(60) { japa.addBead() }
    japa.setBeadsPerMala(27)
    assertEquals(JapaState(beads = 26, malas = 0, total = 60), japa.state.value)
    assertTrue(japa.addBead())
    assertEquals(JapaState(beads = 0, malas = 1, total = 61), manager().state.value)
  }

  @Test
  fun `resetting the mala keeps the finished ones`() {
    val japa = manager()
    repeat(110) { japa.addBead() }
    japa.resetMala()
    assertEquals(JapaState(beads = 0, malas = 1, total = 108), japa.state.value)
    japa.resetDay()
    assertEquals(JapaState(), manager().state.value)
  }
}
