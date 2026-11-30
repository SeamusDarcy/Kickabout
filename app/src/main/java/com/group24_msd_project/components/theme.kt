package com.group24_msd_project.components

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

// The five palette colours (neutral palette), plus one error colour for each mode below.
// Every colour in the app is one of these, nothing is mixed or shaded
private val Sand = Color(0xFFD7C6B4) // warm beige, buttons, the top bar and picked chips
private val Taupe = Color(0xFFB5AFA6) // grey brown, borders and the second accent
private val Mist = Color(0xFFECE7E4) // pale warm grey, cards and bars in light mode, text in dark mode
private val White = Color(0xFFF8F8F8) // off white, the background in light mode
private val Ink = Color(0xFF262626) // near black, text in light mode and the background in dark mode
// Error text only, so a problem stands out from the text around it. Both pass 4.5:1 contrast on their background
private val ErrorRed = Color(0xFFB3261E) // deep red, on the off white background in light mode
private val ErrorPink = Color(0xFFF2B8B5) // soft red, on the ink background in dark mode

// Light mode: off white background, mist cards and bars, sand buttons, ink text on everything
private val LightColors = lightColorScheme(
    primary = Sand,
    onPrimary = Ink,
    primaryContainer = Sand, // the top bar and the Booked card
    onPrimaryContainer = Ink,
    inversePrimary = Sand,
    secondary = Taupe,
    onSecondary = Ink,
    secondaryContainer = Sand, // picked chips and the bottom bar's selected tab
    onSecondaryContainer = Ink,
    tertiary = Taupe,
    onTertiary = Ink,
    tertiaryContainer = Taupe,
    onTertiaryContainer = Ink,
    background = White,
    onBackground = Ink,
    surface = White,
    onSurface = Ink,
    surfaceVariant = Mist,
    onSurfaceVariant = Ink,
    // Transparent stops Material mixing the button colour into raised surfaces, which would make new colours
    surfaceTint = Color.Transparent,
    inverseSurface = Ink,
    inverseOnSurface = White,
    error = ErrorRed, // error messages and Cancelled
    onError = White,
    errorContainer = Sand,
    onErrorContainer = Ink,
    outline = Taupe, // text field borders
    outlineVariant = Taupe, // chip borders and dividers
    scrim = Ink, // the dimming behind dialogs and sheets
    surfaceBright = White,
    surfaceDim = Mist,
    // cards, sheets, dialogs and the bottom bar
    surfaceContainerLowest = White,
    surfaceContainerLow = Mist,
    surfaceContainer = Mist,
    surfaceContainerHigh = Mist,
    surfaceContainerHighest = Mist
)

// Dark mode: ink background, off white text, the same sand buttons
private val DarkColors = darkColorScheme(
    primary = Sand,
    onPrimary = Ink,
    primaryContainer = Sand,
    onPrimaryContainer = Ink,
    inversePrimary = Sand,
    secondary = Taupe,
    onSecondary = Ink,
    secondaryContainer = Sand,
    onSecondaryContainer = Ink,
    tertiary = Taupe,
    onTertiary = Ink,
    tertiaryContainer = Taupe,
    onTertiaryContainer = Ink,
    background = Ink,
    onBackground = White,
    surface = Ink,
    onSurface = White,
    surfaceVariant = Ink,
    onSurfaceVariant = Mist,
    surfaceTint = Color.Transparent,
    inverseSurface = White,
    inverseOnSurface = Ink,
    error = ErrorPink, // lighter red so it reads on the dark background
    onError = Ink,
    errorContainer = Sand,
    onErrorContainer = Ink,
    outline = Taupe,
    outlineVariant = Taupe,
    scrim = Ink,
    surfaceBright = Ink,
    surfaceDim = Ink,
    // there's only one dark colour, so cards, sheets and bars are ink like the background
    surfaceContainerLowest = Ink,
    surfaceContainerLow = Ink,
    surfaceContainer = Ink,
    surfaceContainerHigh = Ink,
    surfaceContainerHighest = Ink
)

// The app's colours, wrapped round every screen so light and dark mode are set in one place.
// darkTheme follows the phone's dark mode setting unless something else is passed in
@Composable
fun AppTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val colors = if (darkTheme) DarkColors else LightColors
    MaterialTheme(colorScheme = colors) {
        // Surface paints the background and sets the text colour to match it,
        // otherwise screens with no Scaffold (like Login) would have light text on a white window in dark mode
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            content()
        }
    }
}
