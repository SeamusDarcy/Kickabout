package com.group24_msd_project.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

// The three choices on the Settings screen. SYSTEM follows the phone's own dark mode setting
enum class ThemeMode { SYSTEM, LIGHT, DARK }

// Remembers whether the user picked light, dark or the phone's setting, so it stays the same after the app closes.
// Saved in SharedPreferences, a small key to value file on the phone, it doesn't need Room or Firestore.
// Made once in PitchBookingApp, MainActivity reads it and the Settings screen changes it
class ThemeSettings(context: Context) {

    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    // Starts with the saved choice, SYSTEM if nothing has been saved yet.
    // valueOf turns the saved text back into the enum, the catch covers a value that no longer exists
    private val _themeMode = MutableStateFlow(
        try {
            ThemeMode.valueOf(prefs.getString(KEY_THEME, ThemeMode.SYSTEM.name) ?: ThemeMode.SYSTEM.name)
        } catch (e: IllegalArgumentException) {
            ThemeMode.SYSTEM
        }
    )
    val themeMode: StateFlow<ThemeMode> = _themeMode

    // Saves the choice and updates the flow, so the whole app changes colour straight away
    fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString(KEY_THEME, mode.name).apply()
        _themeMode.value = mode
    }

    // companion object holds things shared by the class, like a static field in java
    companion object {
        private const val KEY_THEME = "theme_mode"
    }
}
