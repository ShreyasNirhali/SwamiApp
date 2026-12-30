package com.example.utils

import android.content.Context
import android.content.SharedPreferences
import com.example.data.Texts
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Date

/** A parayan of all chapters in [days] days, begun on [start]. Chapters are counted from 0. */
data class Parayan(val days: Int, val start: Long, val read: Set<Int> = emptySet()) {
    val perDay: Int get() = Texts.CHAPTER_COUNT / days
    val finished: Boolean get() = read.size == Texts.CHAPTER_COUNT

    /** From 1 on the first day. It stays at the last day when the parayan takes longer. */
    fun dayNumber(today: Long): Int = (today - start + 1).coerceIn(1, days.toLong()).toInt()

    fun chaptersOf(day: Int): IntRange = (day - 1) * perDay until day * perDay

    /** What is left to read today, with the chapters missed on the days before. */
    fun dueOn(today: Long): List<Int> = (0 until dayNumber(today) * perDay).filter { it !in read }
}

/** Keeps the running parayan on the phone. */
class ParayanManager(private val prefs: SharedPreferences, private val now: () -> Date = { Date() }) {
    private val _parayan = MutableStateFlow(load())
    val parayan: StateFlow<Parayan?> = _parayan.asStateFlow()

    private val _completed = MutableStateFlow(prefs.getInt(KEY_COMPLETED, 0))

    /** How many times all chapters were finished. */
    val completed: StateFlow<Int> = _completed.asStateFlow()

    fun start(days: Int) = save(Parayan(days, Days.of(now())))

    fun stop() = save(null)

    fun setRead(chapter: Int, read: Boolean = true) {
        val current = parayan.value ?: return
        if (current.finished || read == (chapter in current.read)) return
        val next = current.copy(read = if (read) current.read + chapter else current.read - chapter)
        if (next.finished) {
            _completed.value += 1
            prefs.edit().putInt(KEY_COMPLETED, _completed.value).apply()
        }
        save(next)
    }

    private fun save(next: Parayan?) {
        prefs.edit()
            .putInt(KEY_DAYS, next?.days ?: 0)
            .putLong(KEY_START, next?.start ?: 0)
            .putString(KEY_READ, next?.read?.sorted()?.joinToString(",").orEmpty())
            .apply()
        _parayan.value = next
    }

    private fun load(): Parayan? {
        val days = prefs.getInt(KEY_DAYS, 0)
        if (days !in LENGTHS) return null
        val read = prefs.getString(KEY_READ, null).orEmpty().split(',').mapNotNull { it.toIntOrNull() }.toSet()
        return Parayan(days, prefs.getLong(KEY_START, 0), read)
    }

    companion object {
        val LENGTHS = listOf(1, 3, 7)
        private const val KEY_DAYS = "days"
        private const val KEY_START = "start"
        private const val KEY_READ = "read"
        private const val KEY_COMPLETED = "completed"

        @Volatile
        private var INSTANCE: ParayanManager? = null

        fun getInstance(context: Context): ParayanManager = INSTANCE ?: synchronized(this) {
            INSTANCE ?: ParayanManager(
                context.applicationContext.getSharedPreferences("parayan", Context.MODE_PRIVATE)
            ).also { INSTANCE = it }
        }
    }
}
