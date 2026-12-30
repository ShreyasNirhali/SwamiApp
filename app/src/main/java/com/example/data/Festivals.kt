package com.example.data

import android.content.Context
import com.example.utils.Days
import org.json.JSONArray

/** [moon] is the tithi from 1, the day after the new moon, to 30, the next new moon. The full moon is 15. */
data class Festival(val day: Long, val name: String, val tithi: String, val moon: Int, val isEkadashi: Boolean)

/** The dates in `assets/festivals.json`. The README says where they come from and how to add a year. */
object Festivals {
    private var festivals: List<Festival>? = null

    fun all(context: Context): List<Festival> = festivals ?: run {
        val json = JSONArray(context.assets.open("festivals.json").bufferedReader().use { it.readText() })
        List(json.length()) { i ->
            val event = json.getJSONObject(i)
            Festival(
                day = Days.parse(event.getString("date")),
                name = event.getString("name"),
                tithi = event.getString("tithi"),
                moon = event.getInt("moon"),
                isEkadashi = event.getString("kind") == "ekadashi"
            )
        }.also { festivals = it }
    }

    /** The festivals from [day] on, the nearest first. */
    fun from(context: Context, day: Long): List<Festival> = all(context).filter { it.day >= day }
}
