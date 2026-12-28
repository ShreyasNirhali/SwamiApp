package com.example.utils

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class JapaState(val beads: Int, val malas: Int)

/**
 * Keeps the japa count on the phone so it survives rotation, leaving the screen and restarts.
 * [JapaState.malas] is today's total and starts again each day. An unfinished mala is kept.
 */
class JapaManager(
    private val prefs: SharedPreferences,
    private val now: () -> Date = { Date() }
) {
    private val _state = MutableStateFlow(load())
    val state: StateFlow<JapaState> = _state.asStateFlow()

    /** Counts one bead and returns true when it completes a mala. */
    fun addBead(): Boolean {
        val current = load()
        val completed = current.beads + 1 >= BEADS_PER_MALA
        val next = if (completed) JapaState(0, current.malas + 1) else current.copy(beads = current.beads + 1)
        prefs.edit()
            .putInt(KEY_BEADS, next.beads)
            .putInt(KEY_MALAS, next.malas)
            .putString(KEY_DATE, today())
            .apply()
        _state.value = next
        return completed
    }

    /** Re-reads the saved count, so a new day starts with zero malas. */
    fun refresh() {
        _state.value = load()
    }

    private fun load() = JapaState(
        beads = prefs.getInt(KEY_BEADS, 0),
        malas = if (prefs.getString(KEY_DATE, null) == today()) prefs.getInt(KEY_MALAS, 0) else 0
    )

    private fun today(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(now())

    companion object {
        const val BEADS_PER_MALA = 108
        private const val KEY_BEADS = "beads"
        private const val KEY_MALAS = "malas"
        private const val KEY_DATE = "date"

        @Volatile
        private var INSTANCE: JapaManager? = null

        fun getInstance(context: Context): JapaManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: JapaManager(
                    context.applicationContext.getSharedPreferences("japa", Context.MODE_PRIVATE)
                ).also { INSTANCE = it }
            }
        }
    }
}
