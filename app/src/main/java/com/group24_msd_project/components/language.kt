package com.group24_msd_project.components

import android.app.LocaleManager
import android.os.Build
import android.os.LocaleList
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.group24_msd_project.R

// The three choices on the language row. The tag is what Android wants, "" means follow the phone, "en" English, "ga" Irish (like the values-ga folder)
private enum class AppLanguage(val tag: String) {
    SYSTEM(""),
    ENGLISH("en"),
    IRISH("ga")
}

// Language row for Settings, same chips as the theme row.
// LocaleManager is Android's own per app language setting, it remembers the choice for us so no ViewModel or DataStore.
// It only exists from Android 13 (API 33), older phones would need the appcompat library (a Gradle change, ask first), so there the row is hidden and the phone language still works.
// Picking one makes Android recreate the activity, which reloads strings.xml or values-ga/strings.xml
@Composable
fun LanguagePicker() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
        return
    }
    LanguagePickerApi33()
}

// RequiresApi stops the compiler complaining about LocaleManager, the check above already made sure we are on 33 or up
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@Composable
private fun LanguagePickerApi33() {
    val context = LocalContext.current
    // getSystemService with a class gives back the LocaleManager (Java would cast it)
    val localeManager = context.getSystemService(LocaleManager::class.java)

    // empty list means nothing was picked so we follow the phone
    val savedTags = localeManager.applicationLocales.toLanguageTags()
    var selected by remember {
        mutableStateOf(
            when {
                savedTags.startsWith("ga") -> AppLanguage.IRISH
                savedTags.startsWith("en") -> AppLanguage.ENGLISH
                else -> AppLanguage.SYSTEM
            }
        )
    }

    SectionTitle(stringResource(R.string.settings_language))
    ChipPicker(
        items = AppLanguage.entries,
        selected = selected,
        label = {
            when (it) {
                AppLanguage.SYSTEM -> stringResource(R.string.language_system)
                // each language is always written in its own language so you can find it if the app is in the wrong one
                AppLanguage.ENGLISH -> "English"
                AppLanguage.IRISH -> "Gaeilge"
            }
        }
    ) {
        selected = it
        // forLanguageTags("") is the empty list, which puts it back to following the phone
        localeManager.applicationLocales = LocaleList.forLanguageTags(it.tag)
    }
    SettingsDivider()
}
