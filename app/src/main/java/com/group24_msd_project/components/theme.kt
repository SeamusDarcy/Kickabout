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

// The five palette colours. Every colour in the app is one of these, nothing is mixed or shaded
private val Pink = Color(0xFFD9919E)
private val Olive = Color(0xFF3E4039) // dark grey green, text in light mode and the background in dark mode
private val Cream = Color(0xFFF2EAD0) // the background in light mode and text in dark mode
private val Stone = Color(0xFFBFBBB0) // warm grey, cards, bars and borders
private val Clay = Color(0xFFBF7D56) // terracotta, the second accent and error messages

// Light mode: cream background, stone cards and bars, pink buttons, olive text on everything
private val LightColors = lightColorScheme(
    primary = Pink,
    onPrimary = Olive,
    primaryContainer = Pink, // the top bar and the Booked card
    onPrimaryContainer = Olive,
    inversePrimary = Pink,
    secondary = Clay,
    onSecondary = Olive,
    secondaryContainer = Pink, // picked chips and the bottom bar's selected tab
    onSecondaryContainer = Olive,
    tertiary = Clay,
    onTertiary = Olive,
    tertiaryContainer = Clay,
    onTertiaryContainer = Olive,
    background = Cream,
    onBackground = Olive,
    surface = Cream,
    onSurface = Olive,
    surfaceVariant = Stone,
    onSurfaceVariant = Olive,
    // Transparent stops Material mixing pink into raised surfaces, which would make new colours
    surfaceTint = Color.Transparent,
    inverseSurface = Olive,
    inverseOnSurface = Cream,
    error = Clay,
    onError = Olive,
    errorContainer = Clay,
    onErrorContainer = Olive,
    outline = Olive, // text field borders
    outlineVariant = Stone, // chip borders and dividers
    scrim = Olive, // the dimming behind dialogs and sheets
    surfaceBright = Cream,
    surfaceDim = Stone,
    // cards, sheets, dialogs and the bottom bar
    surfaceContainerLowest = Cream,
    surfaceContainerLow = Stone,
    surfaceContainer = Stone,
    surfaceContainerHigh = Stone,
    surfaceContainerHighest = Stone
)

// Dark mode: olive background, cream text, the same pink buttons
private val DarkColors = darkColorScheme(
    primary = Pink,
    onPrimary = Olive,
    primaryContainer = Pink,
    onPrimaryContainer = Olive,
    inversePrimary = Pink,
    secondary = Clay,
    onSecondary = Olive,
    secondaryContainer = Pink,
    onSecondaryContainer = Olive,
    tertiary = Clay,
    onTertiary = Olive,
    tertiaryContainer = Clay,
    onTertiaryContainer = Olive,
    background = Olive,
    onBackground = Cream,
    surface = Olive,
    onSurface = Cream,
    surfaceVariant = Olive,
    onSurfaceVariant = Stone,
    surfaceTint = Color.Transparent,
    inverseSurface = Cream,
    inverseOnSurface = Olive,
    error = Clay,
    onError = Olive,
    errorContainer = Clay,
    onErrorContainer = Olive,
    outline = Stone,
    outlineVariant = Stone,
    scrim = Olive,
    surfaceBright = Olive,
    surfaceDim = Olive,
    // there's only one dark colour, so cards, sheets and bars are olive like the background
    surfaceContainerLowest = Olive,
    surfaceContainerLow = Olive,
    surfaceContainer = Olive,
    surfaceContainerHigh = Olive,
    surfaceContainerHighest = Olive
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
