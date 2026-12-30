package com.example

import android.app.AlarmManager
import android.app.NotificationManager
import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import com.example.data.DailyThoughts
import com.example.data.Festivals
import com.example.data.Texts
import com.example.reminders.ReminderReceiver
import com.example.reminders.ReminderSettings
import com.example.reminders.ReminderStore
import com.example.reminders.Reminders
import com.example.ui.screens.bloom
import com.example.utils.Days
import com.example.utils.JapaDay
import com.example.utils.JapaHistory
import com.example.utils.JapaManager
import com.example.utils.Parayan
import com.example.utils.ParayanManager
import com.example.utils.marathiTime
import com.example.utils.SettingsManager
import com.example.widget.SevaWidget
import java.util.Date
import java.util.TimeZone
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** The numbers behind the parayan plan, japa history, festivals, reminders, daily thought and widget. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class SevaTest {
  private val context = ApplicationProvider.getApplicationContext<Context>()
  private fun prefs(name: String) = context.getSharedPreferences(name, Context.MODE_PRIVATE)
  private val zone = TimeZone.getDefault()

  // Noon in India on 8 April 2027
  private var now = Date(Days.parse("2027-04-08") * 86_400_000L + 6 * 3_600_000L + 1_800_000L)
  private val today get() = Days.of(now)
  private fun nextDay() { now = Date(now.time + 86_400_000L) }

  init { TimeZone.setDefault(TimeZone.getTimeZone("Asia/Kolkata")) }

  @After fun restoreZone() = TimeZone.setDefault(zone)

  @Test
  fun `days follow the clock of the phone`() {
    assertEquals(Days.parse("2027-04-08"), today)
    val midnight = Days.moment(today, 0)
    assertEquals(today, Days.of(Date(midnight)))
    assertEquals(today - 1, Days.of(Date(midnight - 1)))
    assertEquals(4, Days.weekday(today))
    assertEquals(30, Days.daysInMonth(today))
    assertEquals(Days.parse("2027-04-01"), Days.firstOfMonth(today))
    assertEquals("गुरुवार, ८ एप्रिल", Days.dayAndMonth(today))
    assertEquals("सकाळी ६:०५", marathiTime(365))
    assertEquals("दुपारी १२:००", marathiTime(720))
    assertEquals("रात्री १२:३०", marathiTime(30))
  }

  // Parayan

  @Test
  fun `a parayan gives each day its chapters and carries missed ones over`() {
    ParayanManager.LENGTHS.forEach { days ->
      val plan = Parayan(days, today)
      assertEquals((0..20).toList(), (1..days).flatMap { plan.chaptersOf(it) })
    }
    val plan = Parayan(7, today, setOf(0, 1))
    assertEquals(listOf(2), plan.dueOn(today))
    assertEquals(listOf(2, 3, 4, 5), plan.dueOn(today + 1))
    assertEquals(19, plan.dueOn(today + 30).size)
    assertEquals(1, plan.dayNumber(today - 1))
  }

  @Test
  fun `a parayan is kept after a restart and counted once when finished`() {
    val manager = ParayanManager(prefs("p")) { now }
    manager.setRead(0) // nothing runs yet
    assertNull(manager.parayan.value)
    manager.start(3)
    manager.setRead(4)
    manager.setRead(5)
    manager.setRead(5, read = false)
    assertEquals(Parayan(3, today, setOf(4)), ParayanManager(prefs("p")) { now }.parayan.value)
    repeat(21) { manager.setRead(it) }
    repeat(21) { manager.setRead(it) }
    assertTrue(manager.parayan.value!!.finished)
    assertEquals(1, ParayanManager(prefs("p")) { now }.completed.value)
  }

  // Japa history

  @Test
  fun `japa of every mantra is added to its day`() {
    val history = JapaHistory(prefs("h")) { now }
    val japa = JapaManager(prefs("j"), history) { now }
    japa.setBeadsPerMala(11)
    japa.setTargetMalas(2)
    repeat(11) { japa.addBead() }
    japa.selectMantra("gayatri")
    repeat(12) { japa.addBead() }
    assertEquals(JapaDay(beads = 23, malas = 2, goal = 2), history.days.value[today])
    japa.removeBead()
    japa.removeBead()
    assertEquals(JapaDay(beads = 21, malas = 1, goal = 2), history.days.value[today])
    assertEquals(history.days.value, JapaHistory(prefs("h")) { now }.days.value)
  }

  @Test
  fun `beads left from yesterday are not counted again`() {
    val history = JapaHistory(prefs("h")) { now }
    val japa = JapaManager(prefs("j"), history) { now }
    repeat(5) { japa.addBead() }
    nextDay()
    japa.resetMala()
    assertEquals(0, history.days.value[today]!!.beads)
    japa.addBead()
    assertEquals(1, history.days.value[today]!!.beads)
    assertEquals(5, history.days.value[today - 1]!!.beads)
  }

  @Test
  fun `a new goal leaves the days before as they were`() {
    val history = JapaHistory(prefs("h")) { now }
    val japa = JapaManager(prefs("j"), history) { now }
    repeat(108) { japa.addBead() }
    nextDay()
    repeat(108) { japa.addBead() }
    japa.setTargetMalas(11)
    assertTrue(history.days.value[today - 1]!!.goalReached)
    assertFalse(history.days.value[today]!!.goalReached)
  }

  @Test
  fun `the row of days ends with a day without japa`() {
    val history = JapaHistory(prefs("h")) { now }
    assertEquals(0, history.streak())
    repeat(3) { history.add(1, 0, 1); nextDay() }
    assertEquals(3, history.streak()) // today is not over
    nextDay()
    assertEquals(0, history.streak())
  }

  @Test
  fun `the count from before the update becomes the first day`() {
    prefs("j").edit().putString("date", "2027-04-08").putInt("malas", 2).putInt("beads", 7)
      .putString("date_gayatri", "2027-04-08").putInt("malas_gayatri", 1).putInt("total_gayatri", 11)
      .putString("date_shani", "2027-04-07").putInt("malas_shani", 9).commit()
    val history = JapaHistory(prefs("h")) { now }
    JapaManager(prefs("j"), history) { now }
    assertEquals(JapaDay(beads = 234, malas = 3, goal = 1), history.days.value[today])
  }

  @Test
  fun `a flower opens with the malas`() {
    assertEquals(0f, bloom(null))
    assertTrue(bloom(JapaDay(beads = 5, malas = 0, goal = 11)) > 0f)
    assertEquals(1f, bloom(JapaDay(beads = 1300, malas = 12, goal = 11)))
  }

  // Festivals

  @Test
  fun `every year of the calendar is complete`() {
    val all = Festivals.all(context)
    assertEquals(all.sortedBy { it.day }, all)
    val years = all.groupBy { Days.year(it.day) }
    assertEquals(setOf(2027, 2028), years.keys)
    years.values.forEach { year ->
      assertEquals(
        listOf("श्री स्वामी समर्थ प्रकट दिन", "श्री स्वामी समर्थ पुण्यतिथी", "गुरुपौर्णिमा", "श्री दत्त जयंती"),
        year.filterNot { it.isEkadashi }.map { it.name }
      )
    }
    // Ekadashis come every 14 to 16 days, by turns in the bright and the dark half of the month.
    all.filter { it.isEkadashi }.zipWithNext { a, b ->
      assertTrue("${a.name} ${b.name}", b.day - a.day in 13..17)
      assertTrue(a.moon != b.moon)
    }
  }

  // Daily thought

  @Test
  fun `every daily verse is whole`() {
    val verses = DailyThoughts.all(context)
    assertEquals(verses.size, verses.toSet().size)
    verses.forEach { (chapter, verse) ->
      val thought = DailyThoughts.read(context, chapter, verse)
      assertEquals("$chapter.$verse", 4, thought.lines.size)
      assertTrue(thought.lines.none { '॥' in it })
      assertTrue(thought.lines.first() in Texts.chapter(context, thought.chapter)!!.stanzas[thought.stanza])
    }
    assertTrue(DailyThoughts.of(context, today) != DailyThoughts.of(context, today + 1))
  }

  // Reminders

  @Test
  fun `a bell rings today or tomorrow`() {
    val noon = now.time
    assertEquals(Days.moment(today, 19 * 60), Reminders.next(19 * 60, noon))
    assertEquals(Days.moment(today + 1, 6 * 60), Reminders.next(6 * 60, noon))
  }

  @Test
  fun `festival reminders come on the evening before`() {
    val noon = Days.moment(Days.parse("2027-04-07"), 12 * 60)
    val festival = Reminders.nextFestival(context, ReminderSettings(), noon)!!
    assertEquals("श्री स्वामी समर्थ प्रकट दिन", festival.name)
    assertEquals(Days.moment(Days.parse("2027-04-07"), 18 * 60), Reminders.eveOf(festival))
    // Once the evening is there, the next one is due.
    assertEquals("श्री स्वामी समर्थ पुण्यतिथी", Reminders.nextFestival(context, ReminderSettings(), Reminders.eveOf(festival))!!.name)
    assertEquals("कामदा एकादशी", Reminders.nextFestival(context, ReminderSettings(ekadashis = true), Reminders.eveOf(festival))!!.name)
    assertNull(Reminders.nextFestival(context, ReminderSettings(festivals = false), noon))
  }

  @Test
  fun `the reminder says what is left`() {
    assertEquals("जप: आज ११ पैकी ० माळा झाल्या.", Reminders.message(null, null, 11, today))
    assertEquals(
      "पारायण: आज अध्याय ४ पासून ३ अध्याय वाचायचे आहेत.\nजप: आजचा संकल्प पूर्ण झाला. २ माळा झाल्या.",
      Reminders.message(Parayan(7, today - 1, setOf(0, 1, 2)), JapaDay(216, 2, 1), 1, today)
    )
  }

  @Test
  fun `bells set alarms, ring and are set again after a restart`() {
    val alarms = shadowOf(context.getSystemService(Context.ALARM_SERVICE) as AlarmManager)
    val store = ReminderStore.getInstance(context)
    store.save(ReminderSettings(festivals = false))
    Reminders.schedule(context)
    assertEquals(0, alarms.scheduledAlarms.size)
    store.save(ReminderSettings(morning = true, evening = true, festivals = false))
    ReminderReceiver().onReceive(context, Intent(Intent.ACTION_BOOT_COMPLETED))
    assertEquals(2, alarms.scheduledAlarms.size)

    ReminderReceiver().onReceive(context, Intent(Reminders.Kind.MORNING.name))
    val shown = shadowOf(context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).allNotifications
    assertEquals(1, shown.size)
    assertEquals(2, alarms.scheduledAlarms.size)

    store.save(ReminderSettings(festivals = false))
    Reminders.schedule(context)
    assertEquals(0, alarms.scheduledAlarms.size)
  }

  // Widget

  @Test
  fun `the widget shows the thought and the malas in both sizes`() {
    fun shown(width: Int): View =
      SevaWidget.views(context, Bundle().apply { putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, width) })
        .apply(context, FrameLayout(context))
    val wide = shown(300)
    assertEquals(
      DailyThoughts.of(context, Days.of()).lines.joinToString("\n"),
      wide.findViewById<TextView>(R.id.widget_thought).text.toString()
    )
    listOf(wide, shown(120)).forEach {
      assertTrue(it.findViewById<TextView>(R.id.widget_japa).text.contains("माळा"))
    }
    assertNull(shown(120).findViewById<TextView>(R.id.widget_thought))
  }

  @Test
  fun `the app is dark until the reader chooses light`() {
    val app = ApplicationProvider.getApplicationContext<Context>()
    app.getSharedPreferences("app_settings", Context.MODE_PRIVATE).edit().clear().commit()
    assertTrue(SettingsManager(app).darkMode.value)
    SettingsManager(app).setDarkMode(false)
    assertFalse(SettingsManager(app).darkMode.value)
  }
}
