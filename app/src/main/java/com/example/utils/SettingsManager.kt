package com.example.utils

import android.content.Context
import android.content.SharedPreferences
import com.example.data.Panchang
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Where to resume the Saramrut: a chapter index and the list item that was at the top. */
data class ReadingPosition(val chapter: Int, val item: Int)

class SettingsManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)

    private val _fontSize = MutableStateFlow(prefs.getFloat(KEY_FONT_SIZE, 18f))
    val fontSize: StateFlow<Float> = _fontSize.asStateFlow()

    private val _isBold = MutableStateFlow(prefs.getBoolean(KEY_IS_BOLD, false))
    val isBold: StateFlow<Boolean> = _isBold.asStateFlow()

    fun setFontSize(size: Float) {
        _fontSize.value = size
        prefs.edit().putFloat(KEY_FONT_SIZE, size).apply()
    }

    fun setIsBold(bold: Boolean) {
        _isBold.value = bold
        prefs.edit().putBoolean(KEY_IS_BOLD, bold).apply()
    }

    private val _darkMode = MutableStateFlow(prefs.getBoolean(KEY_DARK_MODE, true))
    val darkMode: StateFlow<Boolean> = _darkMode.asStateFlow()

    fun setDarkMode(dark: Boolean) {
        _darkMode.value = dark
        prefs.edit().putBoolean(KEY_DARK_MODE, dark).apply()
    }

    private val _speechSpeed = MutableStateFlow(prefs.getFloat(KEY_SPEECH_SPEED, 1f))
    val speechSpeed: StateFlow<Float> = _speechSpeed.asStateFlow()

    fun setSpeechSpeed(speed: Float) {
        _speechSpeed.value = speed
        prefs.edit().putFloat(KEY_SPEECH_SPEED, speed).apply()
    }

    private val _readingPosition = MutableStateFlow(
        prefs.getInt(KEY_READING_CHAPTER, -1).takeIf { it >= 0 }
            ?.let { ReadingPosition(it, prefs.getInt(KEY_READING_ITEM, 0)) }
    )
    val readingPosition: StateFlow<ReadingPosition?> = _readingPosition.asStateFlow()

    /** Pass null when there is nothing left to resume. */
    fun setReadingPosition(position: ReadingPosition?) {
        if (position == _readingPosition.value) return
        _readingPosition.value = position
        prefs.edit()
            .putInt(KEY_READING_CHAPTER, position?.chapter ?: -1)
            .putInt(KEY_READING_ITEM, position?.item ?: 0)
            .apply()
    }

    private val _town = MutableStateFlow(prefs.getString(KEY_TOWN, null) ?: Panchang.DEFAULT_TOWN)

    /** The town whose moonrise is shown. */
    val town: StateFlow<String> = _town.asStateFlow()

    fun setTown(town: String) {
        _town.value = town
        prefs.edit().putString(KEY_TOWN, town).apply()
    }

    companion object {
        private const val KEY_TOWN = "town"
        private const val KEY_FONT_SIZE = "font_size"
        private const val KEY_IS_BOLD = "is_bold"
        private const val KEY_DARK_MODE = "dark_mode"
        private const val KEY_SPEECH_SPEED = "speech_speed"
        private const val KEY_READING_CHAPTER = "reading_chapter"
        private const val KEY_READING_ITEM = "reading_item"
        
        @Volatile
        private var INSTANCE: SettingsManager? = null
        
        fun getInstance(context: Context): SettingsManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: SettingsManager(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}
