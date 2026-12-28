package com.example.utils

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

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

    companion object {
        private const val KEY_FONT_SIZE = "font_size"
        private const val KEY_IS_BOLD = "is_bold"
        
        @Volatile
        private var INSTANCE: SettingsManager? = null
        
        fun getInstance(context: Context): SettingsManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: SettingsManager(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}
