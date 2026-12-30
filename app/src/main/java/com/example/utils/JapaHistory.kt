package com.example.utils

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Date

/** The japa of one day with all mantras together. [goal] is the number of malas wished for that day. */
data class JapaDay(val beads: Int = 0, val malas: Int = 0, val goal: Int = 1) {
    val goalReached: Boolean get() = malas >= goal
}

/** Remembers the japa of every day, by the day numbers of [Days]. */
class JapaHistory(private val prefs: SharedPreferences, private val now: () -> Date = { Date() }) {
    private val _days = MutableStateFlow(load())
    val days: StateFlow<Map<Long, JapaDay>> = _days.asStateFlow()

    val isEmpty: Boolean get() = days.value.isEmpty()

    /** Adds to today's japa. The numbers are negative when beads are taken back. */
    fun add(beads: Int, malas: Int, goal: Int) {
        val day = days.value[today()] ?: JapaDay()
        // Beads left over from yesterday can be taken back today, but were not counted today.
        save(JapaDay((day.beads + beads).coerceAtLeast(0), (day.malas + malas).coerceAtLeast(0), goal))
    }

    /** A new goal counts from today; the days before keep theirs. */
    fun changeGoal(goal: Int) {
        days.value[today()]?.let { save(it.copy(goal = goal)) }
    }

    /** Days of japa in a row up to today. Today does not break the row before it has ended. */
    fun streak(): Int {
        val today = today()
        val last = if (counted(today)) today else today - 1
        return generateSequence(last) { it - 1 }.takeWhile { counted(it) }.count()
    }

    private fun counted(day: Long) = (days.value[day]?.beads ?: 0) > 0

    private fun today() = Days.of(now())

    private fun save(day: JapaDay) {
        val today = today()
        _days.value = days.value + (today to day)
        prefs.edit().putString(today.toString(), "${day.beads},${day.malas},${day.goal}").apply()
    }

    private fun load(): Map<Long, JapaDay> = prefs.all.mapNotNull { (key, value) ->
        val day = key.toLongOrNull()
        val numbers = (value as? String)?.split(',')?.mapNotNull { it.toIntOrNull() }
        if (day == null || numbers?.size != 3) null else day to JapaDay(numbers[0], numbers[1], numbers[2])
    }.toMap()

    companion object {
        @Volatile
        private var INSTANCE: JapaHistory? = null

        fun getInstance(context: Context): JapaHistory = INSTANCE ?: synchronized(this) {
            INSTANCE ?: JapaHistory(
                context.applicationContext.getSharedPreferences("japa_history", Context.MODE_PRIVATE)
            ).also { INSTANCE = it }
        }
    }
}
