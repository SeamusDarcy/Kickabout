package com.group24_msd_project

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.group24_msd_project.components.AppTheme
import com.group24_msd_project.data.ThemeMode
import com.group24_msd_project.navigation.AppNavigation

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val themeSettings = (application as PitchBookingApp).themeSettings
        setContent {
            // the light / dark choice saved in Settings, collected so the app recolours as soon as it's changed
            val themeMode by themeSettings.themeMode.collectAsState()
            val darkTheme = when (themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme() // follow the phone's own setting
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            // AppTheme gives every screen the light or dark colours
            AppTheme(darkTheme = darkTheme) {
                AppNavigation()
            }
        }
    }
}
