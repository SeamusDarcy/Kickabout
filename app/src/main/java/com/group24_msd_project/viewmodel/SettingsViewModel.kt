package com.group24_msd_project.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.group24_msd_project.PitchBookingApp
import com.group24_msd_project.data.ThemeMode
import kotlinx.coroutines.flow.StateFlow

// Data for the Settings screen, for now just the light / dark mode choice.
// The screen goes through here instead of reaching into PitchBookingApp itself, same as the other screens
class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val themeSettings = (application as PitchBookingApp).themeSettings

    // System, Light or Dark, whichever is saved
    val themeMode: StateFlow<ThemeMode> = themeSettings.themeMode

    // Saves the new choice, MainActivity is watching it so the app recolours straight away
    fun setThemeMode(mode: ThemeMode) {
        themeSettings.setThemeMode(mode)
    }
}
