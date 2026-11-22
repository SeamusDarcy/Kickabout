package com.group24_msd_project.components

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

// The app's colours, wrapped round every screen so light and dark mode are set in one place.
// darkTheme follows the phone's dark mode setting unless something else is passed in.
// lightColorScheme() is the same purple the app already used, so light mode looks the same as before
@Composable
fun AppTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val colors = if (darkTheme) darkColorScheme() else lightColorScheme()
    MaterialTheme(colorScheme = colors) {
        // Surface paints the background and sets the text colour to match it,
        // otherwise screens with no Scaffold (like Login) would have light text on a white window in dark mode
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            content()
        }
    }
}
