package com.example.data

import android.content.Context
import org.json.JSONArray

/** Four lines of verse. [chapter] and [stanza] lead to a verse of the Saramrut, counted from 0; others have none. */
data class DailyThought(val lines: List<String>, val source: String, val chapter: Int? = null, val stanza: Int = 0)

/**
 * The suvichars: verses of the Saramrut and the Manache Shlok of Samarth Ramdas. `daily_verses.json` only
 * says which verses; the words come from the chapters, so a correction there is seen here too.
 */
object DailyThoughts {
    /** How long one suvichar stays. */
    const val SLOT_MILLIS = 5 * 60_000L

    private const val OPENING = "॥ श्री गणेशाय नमः ॥"
    private var thoughts: List<DailyThought>? = null

    /** The suvichar that is on now. After the last one the first comes again. */
    fun now(context: Context, time: Long = System.currentTimeMillis()): DailyThought = at(context, Math.floorDiv(time, SLOT_MILLIS))

    /** The suvichar of a stretch of five minutes, counted from 1970. */
    fun at(context: Context, slot: Long): DailyThought = all(context).let { it[Math.floorMod(slot, it.size.toLong()).toInt()] }

    /** The two sources by turns, so that each is spread over the whole row. */
    fun all(context: Context): List<DailyThought> = thoughts ?: run {
        fun spread(all: List<DailyThought>) = all.mapIndexed { i, thought -> (i + 0.5) / all.size to thought }
        (spread(verses(context)) + spread(shloks(context))).sortedBy { it.first }.map { it.second }
    }.also { thoughts = it }

    private fun verses(context: Context): List<DailyThought> {
        val json = array(context, "daily_verses.json")
        return List(json.length()) { i -> json.getJSONObject(i).let { read(context, it.getInt("chapter"), it.getInt("verse")) } }
    }

    private fun shloks(context: Context): List<DailyThought> {
        val json = array(context, "manache_shlok.json")
        return List(json.length()) { i ->
            DailyThought(json.getString(i).split('\n'), "मनाचे श्लोक, ${marathi(i + 1)}, समर्थ रामदास")
        }
    }

    private fun array(context: Context, name: String) =
        JSONArray(context.assets.open("texts/$name").bufferedReader().use { it.readText() })

    private fun marathi(number: Int) = number.toString().map { '०' + (it - '0') }.joinToString("")

    /** Chapter and verse as printed, from 1. */
    fun read(context: Context, chapter: Int, verse: Int): DailyThought {
        val number = marathi(verse)
        val stanzas = Texts.chapter(context, chapter - 1)!!.stanzas
        val stanza = stanzas.indexOfFirst { it.trimEnd().endsWith("॥$number॥") }
        val text = stanzas[stanza].trimEnd().removeSuffix("॥$number॥").substringAfter(OPENING)
        return DailyThought(
            lines = text.split('।').map { it.trim() }.filter { it.isNotEmpty() },
            source = "सारामृत, ${Texts.chapterTitle(chapter - 1)}, ओवी $number",
            chapter = chapter - 1,
            stanza = stanza
        )
    }
}

/**
 * The incense stick beside the suvichar. It burns with the clock, so everyone sees the same verse, until the
 * reader stops it or turns the page: then it goes on from there.
 */
data class Udbatti(val shift: Long = 0, val stoppedAt: Long? = null) {
    private fun time(now: Long) = (stoppedAt ?: now) + shift

    fun slot(now: Long): Long = Math.floorDiv(time(now), DailyThoughts.SLOT_MILLIS)

    /** How much has burnt, from 0 to 1. */
    fun burnt(now: Long): Float = Math.floorMod(time(now), DailyThoughts.SLOT_MILLIS) / DailyThoughts.SLOT_MILLIS.toFloat()

    /** To the next (1) or the last (-1) suvichar, with a new stick. */
    fun turn(now: Long, by: Int): Udbatti = copy(shift = shift + (slot(now) + by) * DailyThoughts.SLOT_MILLIS - time(now))

    fun stop(now: Long): Udbatti = if (stoppedAt != null) this else copy(stoppedAt = now)

    fun light(now: Long): Udbatti = if (stoppedAt == null) this else Udbatti(shift - (now - stoppedAt))
}
