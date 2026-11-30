package com.group24_msd_project.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.group24_msd_project.R
import com.group24_msd_project.components.AppButton
import com.group24_msd_project.components.ChipPicker
import com.group24_msd_project.components.LanguagePicker
import com.group24_msd_project.components.ProfileHeader
import com.group24_msd_project.components.SectionTitle
import com.group24_msd_project.components.SettingsDivider
import com.group24_msd_project.data.ThemeMode
import com.group24_msd_project.viewmodel.AuthViewModel
import com.group24_msd_project.viewmodel.SettingsViewModel

@Composable
fun SettingsScreen(
    onGoLogOut: () -> Unit,
    authViewModel: AuthViewModel = viewModel(),
    settingsViewModel: SettingsViewModel = viewModel()
) {
    val themeMode by settingsViewModel.themeMode.collectAsState()
    // null while Firestore answers, ProfileHeader draws nothing until then
    val username by settingsViewModel.username.collectAsState()

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize().padding(16.dp)
    ){
        // Who is signed in, at the top so it is the first thing seen
        ProfileHeader(username)
        if (username != null) {
            SettingsDivider()
        }
        // Theme, the same chips as picking a time or sport. System follows the phone's own dark mode
        SectionTitle(stringResource(R.string.settings_theme))
        ChipPicker(
            // entries is every value of the enum in order, System, Light, Dark
            items = ThemeMode.entries,
            selected = themeMode,
            label = {
                when (it) {
                    ThemeMode.SYSTEM -> stringResource(R.string.theme_system)
                    ThemeMode.LIGHT -> stringResource(R.string.theme_light)
                    ThemeMode.DARK -> stringResource(R.string.theme_dark)
                }
            }
        ) { settingsViewModel.setThemeMode(it) }
        SettingsDivider()

        // Language, under the theme. Hidden below Android 13, see components/language.kt
        LanguagePicker()

        Spacer(modifier = Modifier.weight(1f))
        // Signs out of Firebase first, then goes back to login
        AppButton(stringResource(R.string.log_out), {
            authViewModel.signOut()
            onGoLogOut()
        })
    }
}
