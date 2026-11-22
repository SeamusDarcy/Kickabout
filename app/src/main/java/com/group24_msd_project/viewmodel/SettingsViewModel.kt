package com.group24_msd_project.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.group24_msd_project.PitchBookingApp
import com.group24_msd_project.data.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

// Data for the Settings screen, the signed in users name and the light / dark mode choice.
// The screen goes through here instead of reaching into PitchBookingApp itself, same as the other screens
// AndroidViewModel instead of plain ViewModel because it hands us the application, thats how we reach PitchBookingApp
class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    // as is just kotlin syntax for cast, application is a plain Application so cast it to ours to reach the shared objects
    private val themeSettings = (application as PitchBookingApp).themeSettings
    private val authRepository = (application as PitchBookingApp).authRepository

    // System, Light or Dark, whichever is saved. Straight from ThemeSettings, the VM just passes it on
    val themeMode: StateFlow<ThemeMode> = themeSettings.themeMode

    // The signed in users name for the top of the Settings screen
    // null means still loading or nobody signed in, so the screen shows nothing there yet (same null as loading idea as the venue list)
    // private MutableStateFlow that only this VM changes, and the public StateFlow the screen reads, same pattern as AuthViewModel
    private val _username = MutableStateFlow<String?>(null)
    val username: StateFlow<String?> = _username

    // init runs once when the VM is made, like code in a java constructor
    // so the name is fetched once each time the Settings screen opens, it does not change while the screen is up
    init {
        loadUsername()
    }

    // Saves the new choice, MainActivity is watching it so the app recolours straight away
    fun setThemeMode(mode: ThemeMode) {
        themeSettings.setThemeMode(mode)
    }

    // Asks firestore for the username of whoever is signed in and puts it in the flow
    private fun loadUsername() {
        val userId = authRepository.currentUserId()
        if (userId == null) {
            return // signed out, leave it null
        }
        // viewModelScope is a coroutine scope that gets cancelled when the VM goes away, so a slow read cant outlive the screen
        // launch is needed because getUsername is a suspend fun and init is not a coroutine
        viewModelScope.launch {
            _username.value = authRepository.getUsername(userId)
        }
    }
}
