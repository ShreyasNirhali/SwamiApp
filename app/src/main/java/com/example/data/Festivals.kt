package com.example.data

import android.content.Context
import com.example.utils.Days
import com.example.utils.marathiTime
import com.example.utils.toMarathiDigits
import org.json.JSONArray
import org.json.JSONObject

/** [SWAMI] are the festivals of Swami and Datta, [SAN] the other festivals of Maharashtra. */
enum class FestivalKind { SWAMI, SAN, EKADASHI, SANKASHTI, MOON }

/** A moment on the calendar: a day and the minutes after its midnight. */
data class Moment(val day: Long, val minutes: Int) {
    fun words(): String = "${Days.shortDate(day)} ${marathiTime(minutes)}"
}

/**
 * [moon] is the tithi from 1, the day after the new moon, to 30, the next new moon. The full moon is 15.
 * Only [FestivalKind.MOON] has a [start] and an [end], and only [FestivalKind.SANKASHTI] the [moonrise]:
 * the minutes after midnight for each of the towns of [Panchang].
 */
data class Festival(
    val day: Long,
    val name: String,
    val tithi: String,
    val moon: Int,
    val kind: FestivalKind,
    val start: Moment? = null,
    val end: Moment? = null,
    val moonrise: List<Int> = emptyList()
) {
    val isEkadashi get() = kind == FestivalKind.EKADASHI

    /** The minutes after midnight at which the moon rises in [town] on a sankashti. */
    fun moonriseIn(panchang: Panchang, town: String): Int? = moonrise.getOrNull(panchang.towns.indexOf(town))

    /** From when to when a full or new moon lasts, such as "२१ जानेवारी रात्री ९:३१ ते २२ जानेवारी संध्याकाळी ५:४८". */
    fun span(): String? = if (start == null || end == null) null else "${start.words()} ते ${end.words()}"
}

/** The tithi of every day, from `assets/panchang.json`, which `tools/panchang.py` writes. */
class Panchang(json: JSONObject) {
    private val first = Days.parse(json.getString("from"))
    private val days = json.getJSONArray("days").let { all -> IntArray(all.length()) { all.getInt(it) - 1 } }

    val range = first until first + days.size
    val towns: List<String> = json.getJSONArray("towns").let { all -> List(all.length()) { all.getString(it) } }

    /** The tithi at sunrise, from 1 to 30, or null on a day outside the calendar. */
    fun moon(day: Long): Int? = if (day in range) days[(day - first).toInt()] % 30 + 1 else null

    /** Such as "पौष वद्य पंचमी". */
    fun tithi(day: Long): String? =
        if (day in range) days[(day - first).toInt()].let { tithiName(it / 30, it % 30 + 1) } else null

    val events: List<Festival> = json.getJSONArray("moons").let { all ->
        List(all.length()) { i ->
            val event = all.getJSONObject(i)
            val moon = event.getInt("moon")
            val name = tithiName(event.getInt("month"), moon)
            Festival(
                Days.parse(event.getString("date")), name, name, moon, FestivalKind.MOON,
                start = moment(event.getString("start")), end = moment(event.getString("end"))
            )
        }
    } + json.getJSONArray("sankashtis").let { all ->
        List(all.length()) { i ->
            val event = all.getJSONObject(i)
            val day = Days.parse(event.getString("date"))
            val rise = event.getJSONArray("rise")
            Festival(
                day, if (Days.weekday(day) == TUESDAY) "अंगारकी संकष्ट चतुर्थी" else "संकष्ट चतुर्थी",
                tithiName(event.getInt("month"), 19), 19, FestivalKind.SANKASHTI,
                moonrise = List(rise.length()) { rise.getInt(it) }
            )
        }
    }

    private fun moment(text: String) = Moment(
        Days.parse(text.substringBefore('T')),
        text.substringAfter('T').split(':').let { (hour, minute) -> hour.toInt() * 60 + minute.toInt() }
    )

    companion object {
        const val DEFAULT_TOWN = "पुणे"
        private const val TUESDAY = 2
        private val MONTHS = listOf(
            "चैत्र", "वैशाख", "ज्येष्ठ", "आषाढ", "श्रावण", "भाद्रपद", "आश्विन", "कार्तिक", "मार्गशीर्ष", "पौष", "माघ", "फाल्गुन"
        )
        private val TITHIS = listOf(
            "प्रतिपदा", "द्वितीया", "तृतीया", "चतुर्थी", "पंचमी", "षष्ठी", "सप्तमी",
            "अष्टमी", "नवमी", "दशमी", "एकादशी", "द्वादशी", "त्रयोदशी", "चतुर्दशी"
        )

        fun tithiName(month: Int, moon: Int): String = MONTHS[month] + when (moon) {
            15 -> " पौर्णिमा"
            30 -> " अमावास्या"
            else -> (if (moon < 15) " शुद्ध " else " वद्य ") + TITHIS[(moon - 1) % 15]
        }

        @Volatile
        private var instance: Panchang? = null

        fun get(context: Context): Panchang = instance ?: Panchang(
            JSONObject(context.assets.open("panchang.json").bufferedReader().use { it.readText() })
        ).also { instance = it }
    }
}

/** The dates in `assets/festivals.json` and the panchang. The README says how to add a year. */
object Festivals {
    @Volatile
    private var festivals: List<Festival>? = null

    fun all(context: Context): List<Festival> = festivals ?: run {
        val json = JSONArray(context.assets.open("festivals.json").bufferedReader().use { it.readText() })
        val dated = List(json.length()) { i ->
            val event = json.getJSONObject(i)
            Festival(
                day = Days.parse(event.getString("date")),
                name = event.getString("name"),
                tithi = event.getString("tithi"),
                moon = event.getInt("moon"),
                kind = when (event.getString("kind")) {
                    "ekadashi" -> FestivalKind.EKADASHI
                    "san" -> FestivalKind.SAN
                    else -> FestivalKind.SWAMI
                }
            )
        }
        // On one day the festivals come first and the full or new moon last.
        (dated + Panchang.get(context).events).sortedWith(compareBy({ it.day }, { it.kind })).also { festivals = it }
    }

    /** The festivals from [day] on, the nearest first. */
    fun from(context: Context, day: Long): List<Festival> = all(context).filter { it.day >= day }

    fun on(context: Context, day: Long): List<Festival> = all(context).filter { it.day == day }
}

/** What happened on this day of the year, from `assets/dinvishesh.json`. */
object Dinvishesh {
    @Volatile
    private var entries: Map<String, String>? = null

    fun of(context: Context, day: Long): String? {
        val all = entries ?: JSONObject(
            context.assets.open("dinvishesh.json").bufferedReader().use { it.readText() }
        ).let { json -> json.keys().asSequence().associateWith { json.getString(it).toMarathiDigits() } }
            .also { entries = it }
        return all[Days.monthDay(day)]
    }
}
