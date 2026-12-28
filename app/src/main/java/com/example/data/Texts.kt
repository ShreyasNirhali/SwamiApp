package com.example.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** One chapter of the Saramrut. Each stanza is shown as its own paragraph. */
data class Chapter(val description: String, val stanzas: List<String>)

/** A sung version on the internet, which the app only links to. */
data class Song(val singer: String, val url: String)

/** An aarti or a stotra. */
data class Prayer(val id: Int, val title: String, val content: String, val song: Song? = null)

/** Reads the texts in `assets/texts`. Each file is read once, when it is first needed. */
object Texts {
    const val CHAPTER_COUNT = 21

    private val chapters = arrayOfNulls<Chapter>(CHAPTER_COUNT)
    private var aartis: List<Prayer>? = null
    private var stotras: List<Prayer>? = null

    fun chapterTitle(index: Int): String =
        "अध्याय " + (index + 1).toString().map { '०' + (it - '0') }.joinToString("")

    /** The chapter at [index], counted from 0, or null when there is no such chapter. */
    fun chapter(context: Context, index: Int): Chapter? {
        if (index !in chapters.indices) return null
        return chapters[index] ?: run {
            val number = (index + 1).toString().padStart(2, '0')
            val json = JSONObject(read(context, "saramrut/$number.json"))
            Chapter(json.getString("description"), json.getJSONArray("stanzas").strings())
        }.also { chapters[index] = it }
    }

    fun aartis(context: Context): List<Prayer> =
        aartis ?: prayers(context, "aartis.json").also { aartis = it }

    fun stotras(context: Context): List<Prayer> =
        stotras ?: prayers(context, "stotras.json").also { stotras = it }

    private fun prayers(context: Context, file: String): List<Prayer> {
        val json = JSONArray(read(context, file))
        return List(json.length()) { i ->
            val prayer = json.getJSONObject(i)
            Prayer(
                id = prayer.getInt("id"),
                title = prayer.getString("title"),
                content = prayer.getJSONArray("lines").strings().joinToString("\n"),
                song = prayer.optJSONObject("song")?.let { Song(it.getString("singer"), it.getString("url")) }
            )
        }
    }

    private fun JSONArray.strings() = List(length()) { getString(it) }

    private fun read(context: Context, file: String): String =
        context.assets.open("texts/$file").bufferedReader().use { it.readText() }
}
