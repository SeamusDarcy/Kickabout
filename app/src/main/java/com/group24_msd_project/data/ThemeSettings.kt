package com.group24_msd_project.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

// The three choices on the Settings screen. SYSTEM follows the phones own dark mode setting
// enum is saved by its name as text, "DARK", same as BookingStatus in room
enum class ThemeMode { SYSTEM, LIGHT, DARK }

// Remembers whether the user picked light, dark or the phones setting, so it stays the same after the app closes.
// Saved in SharedPreferences, a small key to value file on the phone, kind of like a java Properties file that android looks after for us
// one setting doesnt need Room or Firestore, and it is per phone not per user so it is not cleared on sign out
// Made once in PitchBookingApp, MainActivity reads it and the Settings screen changes it (Jonah wrote it, Seamus tidied it, every name the same)
class ThemeSettings(context: Context) {

    // getSharedPreferences opens (or makes) the file called "settings", MODE_PRIVATE means only our app can read it
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    // Starts with the saved choice, SYSTEM if nothing has been saved yet
    // private MutableStateFlow only this class changes, public StateFlow the rest of the app reads, same pattern as the VMs
    private val _themeMode = MutableStateFlow(loadSavedThemeMode())
    val themeMode: StateFlow<ThemeMode> = _themeMode

    // Saves the choice and updates the flow, so the whole app changes colour straight away
    fun setThemeMode(mode: ThemeMode) {
        // edit() gives an editor, putString sets the value, apply() writes it to the file in the background
        // this apply is the SharedPreferences one, not the kotlin apply scope function, just the same name
        prefs.edit().putString(KEY_THEME, mode.name).apply()
        _themeMode.value = mode // MainActivity is collecting this so it recolours straight away
    }

    // Reads the saved text and turns it back into a ThemeMode
    // valueOf is the same as Enum.valueOf in java, it throws if the text is not one of the three, so the catch covers an old or junk value
    private fun loadSavedThemeMode(): ThemeMode {
        // getString gives the default if nothing is saved, but it is still String? in kotlin so the Elvis ?: covers the null
        val savedName = prefs.getString(KEY_THEME, ThemeMode.SYSTEM.name) ?: ThemeMode.SYSTEM.name
        try {
            return ThemeMode.valueOf(savedName)
        } catch (e: IllegalArgumentException) {
            return ThemeMode.SYSTEM
        }
    }

    // companion object holds things shared by the class, like a static field in java
    companion object {
        private const val KEY_THEME = "theme_mode" // the key the choice is saved under in the file
    }
}
