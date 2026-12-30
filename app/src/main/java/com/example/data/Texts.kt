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

/** A mantra for the japamala. [id] is saved on the phone with its count, so it must never change. */
data class Mantra(val id: String, val title: String, val text: String)

/** A part of the page about Swami. [hint] says in a few words what is in it. */
data class Topic(val title: String, val hint: String, val paragraphs: List<String>)

/** Reads the texts in `assets/texts`. Each file is read once, when it is first needed. */
object Texts {
    const val CHAPTER_COUNT = 21

    private val chapters = arrayOfNulls<Chapter>(CHAPTER_COUNT)
    private var aartis: List<Prayer>? = null
    private var stotras: List<Prayer>? = null
    private var mantras: List<Mantra>? = null
    private var mahiti: List<Topic>? = null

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

    /** The mantras to choose from in the japamala. One that is also a stotra takes its text from there. */
    fun mantras(context: Context): List<Mantra> = mantras ?: run {
        val json = JSONArray(read(context, "mantras.json"))
        List(json.length()) { i ->
            val mantra = json.getJSONObject(i)
            Mantra(
                id = mantra.getString("id"),
                title = mantra.getString("title"),
                text = if (mantra.has("stotra")) {
                    stotras(context).first { it.id == mantra.getInt("stotra") }.content
                        .substringAfter("\n\n") // without its heading, which the title already gives
                } else {
                    mantra.getJSONArray("lines").strings().joinToString("\n")
                }
            )
        }.also { mantras = it }
    }

    fun mahiti(context: Context): List<Topic> = mahiti ?: run {
        val json = JSONArray(read(context, "mahiti.json"))
        List(json.length()) { i ->
            val topic = json.getJSONObject(i)
            Topic(topic.getString("title"), topic.getString("hint"), topic.getJSONArray("paragraphs").strings())
        }.also { mahiti = it }
    }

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
