package com.example.data

import android.content.Context
import org.json.JSONArray

/** A verse of the Saramrut. [chapter] and [stanza] are counted from 0; [lines] is without the number. */
data class DailyThought(val lines: List<String>, val chapter: Int, val stanza: Int, val source: String)

/**
 * One verse for each day. `daily_verses.json` only says which ones; the words come from the chapters,
 * so a correction there is seen here too.
 */
object DailyThoughts {
    private const val OPENING = "॥ श्री गणेशाय नमः ॥"
    private var verses: List<Pair<Int, Int>>? = null

    /** The thought of a day, by the day numbers of `Days`. After the last one the first comes again. */
    fun of(context: Context, day: Long): DailyThought = all(context).let { all ->
        val (chapter, verse) = all[Math.floorMod(day, all.size.toLong()).toInt()]
        read(context, chapter, verse)
    }

    /** Chapter and verse numbers as printed, from 1. */
    fun all(context: Context): List<Pair<Int, Int>> = verses ?: run {
        val json = JSONArray(context.assets.open("texts/daily_verses.json").bufferedReader().use { it.readText() })
        List(json.length()) { i -> json.getJSONObject(i).let { it.getInt("chapter") to it.getInt("verse") } }
    }.also { verses = it }

    fun read(context: Context, chapter: Int, verse: Int): DailyThought {
        val number = verse.toString().map { '०' + (it - '0') }.joinToString("")
        val stanzas = Texts.chapter(context, chapter - 1)!!.stanzas
        val stanza = stanzas.indexOfFirst { it.trimEnd().endsWith("॥$number॥") }
        val text = stanzas[stanza].trimEnd().removeSuffix("॥$number॥").substringAfter(OPENING)
        return DailyThought(
            lines = text.split('।').map { it.trim() }.filter { it.isNotEmpty() },
            chapter = chapter - 1,
            stanza = stanza,
            source = "सारामृत, ${Texts.chapterTitle(chapter - 1)}, ओवी $number"
        )
    }
}
