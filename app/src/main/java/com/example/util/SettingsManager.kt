package com.example.util

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Persists user settings with SharedPreferences (no new dependency).
 * Language (bn/en) and theme (dark/light) are exposed as StateFlows so the
 * UI recomposes immediately when the user changes them in Settings.
 * Also stores per-game best scores (local fun only — never real balance).
 */
class SettingsManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _language = MutableStateFlow(prefs.getString(KEY_LANGUAGE, LANG_BN) ?: LANG_BN)
    val language: StateFlow<String> = _language.asStateFlow()

    private val _isDarkTheme = MutableStateFlow(prefs.getBoolean(KEY_DARK_THEME, true))
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    fun setLanguage(code: String) {
        val value = if (code == LANG_EN) LANG_EN else LANG_BN
        prefs.edit().putString(KEY_LANGUAGE, value).apply()
        _language.value = value
    }

    fun setDarkTheme(dark: Boolean) {
        prefs.edit().putBoolean(KEY_DARK_THEME, dark).apply()
        _isDarkTheme.value = dark
    }

    /** Local best score for one game (fun only — never touches real balance). */
    fun getBestScore(gameId: String): Int = prefs.getInt(KEY_BEST_PREFIX + gameId, 0)

    fun saveBestScore(gameId: String, score: Int) {
        val key = KEY_BEST_PREFIX + gameId
        if (score > prefs.getInt(key, 0)) {
            prefs.edit().putInt(key, score).apply()
        }
    }

    companion object {
        private const val PREFS_NAME = "task_earning_bd_settings"
        private const val KEY_LANGUAGE = "language"
        private const val KEY_DARK_THEME = "dark_theme"
        private const val KEY_BEST_PREFIX = "best_score_"
        const val LANG_BN = "bn"
        const val LANG_EN = "en"
    }
}
