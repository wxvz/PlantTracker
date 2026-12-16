package com.example.planttracker.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** The colours the app uses. SYSTEM follows the phone's own light or dark setting. */
enum class ThemeChoice { SYSTEM, LIGHT, DARK }

private const val THEME = "theme"
private const val INTRODUCTION_SEEN = "introduction_seen"

/**
 * Saves the user's settings so they are still there the next time the app opens.
 * SharedPreferences suits a few small values like these better than a database table.
 */
class UserSettings(context: Context) {
    private val preferences = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    private val _theme = MutableStateFlow(
        ThemeChoice.valueOf(preferences.getString(THEME, null) ?: ThemeChoice.SYSTEM.name)
    )
    val theme: StateFlow<ThemeChoice> = _theme.asStateFlow()

    fun setTheme(theme: ThemeChoice) {
        preferences.edit().putString(THEME, theme.name).apply()
        _theme.value = theme
    }

    /** True once the user has tapped Get started, so the introduction only opens the first time. */
    fun isIntroductionSeen(): Boolean = preferences.getBoolean(INTRODUCTION_SEEN, false)

    fun setIntroductionSeen() {
        preferences.edit().putBoolean(INTRODUCTION_SEEN, true).apply()
    }
}
