package com.example.utils

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** The count of one mantra. [total] is every bead of today, with the unfinished mala. */
data class JapaState(val beads: Int = 0, val malas: Int = 0, val total: Int = 0)

data class JapaSettings(
    val mantraId: String,
    val customMantra: String,
    val beadsPerMala: Int,
    val targetMalas: Int,
    val sound: Boolean,
    val vibration: Boolean
)

/**
 * Keeps the japa count on the phone so it survives rotation, leaving the screen and restarts.
 * Every mantra has its own count. [JapaState.malas] is today's number and starts again each day.
 * An unfinished mala is kept. Every bead is also added to the day in [history].
 */
class JapaManager(
    private val prefs: SharedPreferences,
    private val history: JapaHistory? = null,
    private val now: () -> Date = { Date() }
) {
    private val _settings = MutableStateFlow(loadSettings())
    val settings: StateFlow<JapaSettings> = _settings.asStateFlow()

    private val _state = MutableStateFlow(load())
    val state: StateFlow<JapaState> = _state.asStateFlow()

    init {
        // Versions before the history kept only today's count. It becomes the first day.
        if (history != null && history.isEmpty) countedToday()?.let { (beads, malas) ->
            history.add(beads, malas, settings.value.targetMalas)
        }
    }

    /** Counts one bead and returns true when it completes a mala. */
    fun addBead(): Boolean {
        val current = load()
        val completed = current.beads + 1 >= settings.value.beadsPerMala
        save(
            JapaState(
                beads = if (completed) 0 else current.beads + 1,
                malas = if (completed) current.malas + 1 else current.malas,
                total = current.total + 1
            )
        )
        return completed
    }

    /** Takes back one bead, also the one that completed a mala. */
    fun removeBead() {
        val current = load()
        when {
            current.beads > 0 -> save(current.copy(beads = current.beads - 1, total = current.total - 1))
            current.malas > 0 -> save(
                JapaState(settings.value.beadsPerMala - 1, current.malas - 1, current.total - 1)
            )
        }
    }

    fun resetMala() {
        val current = load()
        save(current.copy(beads = 0, total = current.total - current.beads))
    }

    fun resetDay() = save(JapaState())

    /** Re-reads the saved count, so a new day starts with zero malas. */
    fun refresh() {
        _state.value = load()
    }

    fun selectMantra(id: String) {
        prefs.edit().putString(KEY_MANTRA, id).apply()
        settingsChanged()
    }

    fun setCustomMantra(text: String) {
        prefs.edit().putString(KEY_CUSTOM, text).putString(KEY_MANTRA, CUSTOM_MANTRA).apply()
        settingsChanged()
    }

    fun setBeadsPerMala(beads: Int) {
        prefs.edit().putInt(KEY_BEADS_PER_MALA, beads).apply()
        settingsChanged()
    }

    fun setTargetMalas(malas: Int) {
        prefs.edit().putInt(KEY_TARGET, malas).apply()
        settingsChanged()
        history?.changeGoal(malas)
    }

    fun setSound(on: Boolean) {
        prefs.edit().putBoolean(KEY_SOUND, on).apply()
        settingsChanged()
    }

    fun setVibration(on: Boolean) {
        prefs.edit().putBoolean(KEY_VIBRATION, on).apply()
        settingsChanged()
    }

    private fun settingsChanged() {
        _settings.value = loadSettings()
        refresh()
    }

    private fun loadSettings() = JapaSettings(
        mantraId = prefs.getString(KEY_MANTRA, null) ?: DEFAULT_MANTRA,
        customMantra = prefs.getString(KEY_CUSTOM, null).orEmpty(),
        beadsPerMala = prefs.getInt(KEY_BEADS_PER_MALA, 108),
        targetMalas = prefs.getInt(KEY_TARGET, 1),
        sound = prefs.getBoolean(KEY_SOUND, false),
        vibration = prefs.getBoolean(KEY_VIBRATION, true)
    )

    private fun load(): JapaState {
        val size = settings.value.beadsPerMala
        // A shorter mala may have been chosen since these beads were counted.
        val beads = prefs.getInt(key(KEY_BEADS), 0).coerceAtMost(size - 1)
        if (prefs.getString(key(KEY_DATE), null) != today()) return JapaState(beads = beads, total = beads)
        val malas = prefs.getInt(key(KEY_MALAS), 0)
        // Version 1.0 saved no total, and its malas always had 108 beads.
        return JapaState(beads, malas, prefs.getInt(key(KEY_TOTAL), malas * 108 + beads))
    }

    private fun save(next: JapaState) {
        val before = load()
        history?.add(next.total - before.total, next.malas - before.malas, settings.value.targetMalas)
        prefs.edit()
            .putInt(key(KEY_BEADS), next.beads)
            .putInt(key(KEY_MALAS), next.malas)
            .putInt(key(KEY_TOTAL), next.total)
            .putString(key(KEY_DATE), today())
            .apply()
        _state.value = next
    }

    /** Today's beads and malas of all mantras, or null when there are none. */
    private fun countedToday(): Pair<Int, Int>? {
        val today = today()
        val mantras = prefs.all.filter { (key, value) -> key.startsWith(KEY_DATE) && value == today }
            .map { it.key.removePrefix(KEY_DATE) }
        val malas = mantras.sumOf { prefs.getInt(KEY_MALAS + it, 0) }
        val beads = mantras.sumOf {
            prefs.getInt(KEY_TOTAL + it, prefs.getInt(KEY_MALAS + it, 0) * 108 + prefs.getInt(KEY_BEADS + it, 0))
        }
        return if (beads > 0) beads to malas else null
    }

    /** The first mantra keeps the names that version 1.0 used, so that its count is not lost. */
    private fun key(name: String): String {
        val mantra = settings.value.mantraId
        return if (mantra == DEFAULT_MANTRA) name else "${name}_$mantra"
    }

    private fun today(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(now())

    companion object {
        const val DEFAULT_MANTRA = "swami"
        const val CUSTOM_MANTRA = "custom"
        private const val KEY_BEADS = "beads"
        private const val KEY_MALAS = "malas"
        private const val KEY_TOTAL = "total"
        private const val KEY_DATE = "date"
        private const val KEY_MANTRA = "mantra"
        private const val KEY_CUSTOM = "custom_mantra"
        private const val KEY_BEADS_PER_MALA = "beads_per_mala"
        private const val KEY_TARGET = "target_malas"
        private const val KEY_SOUND = "sound"
        private const val KEY_VIBRATION = "vibration"

        @Volatile
        private var INSTANCE: JapaManager? = null

        fun getInstance(context: Context): JapaManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: JapaManager(
                    context.applicationContext.getSharedPreferences("japa", Context.MODE_PRIVATE),
                    JapaHistory.getInstance(context)
                ).also { INSTANCE = it }
            }
        }
    }
}
