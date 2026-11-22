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

// The five palette colours, every other colour below is a lighter or darker shade of one of these
private val Pink = Color(0xFFD9919E)
private val Olive = Color(0xFF3E4039) // dark grey green, the text colour in light mode and background in dark
private val Cream = Color(0xFFF2EAD0) // the background in light mode and text colour in dark
private val Stone = Color(0xFFBFBBB0) // warm grey, used for borders and dividers
private val Clay = Color(0xFFBF7D56) // terracotta, the second accent

// Light mode: cream background, olive text, pink buttons with olive text on them
private val LightColors = lightColorScheme(
    primary = Pink,
    onPrimary = Olive,
    primaryContainer = Color(0xFFF2D3D9), // pale pink, the top bar and the Booked card
    onPrimaryContainer = Olive,
    secondary = Clay,
    onSecondary = Olive,
    secondaryContainer = Color(0xFFEBCDB9), // pale terracotta, the picked time and sport chips
    onSecondaryContainer = Olive,
    tertiary = Clay,
    onTertiary = Olive,
    background = Cream,
    onBackground = Olive,
    surface = Cream,
    onSurface = Olive,
    surfaceVariant = Color(0xFFE6DDC1),
    onSurfaceVariant = Color(0xFF5C5E55), // softer olive for small grey labels
    // cards, sheets, dialogs and the bottom bar sit on these, each a little darker than the cream
    surfaceContainerLowest = Color(0xFFFAF5E6),
    surfaceContainerLow = Color(0xFFEEE5C9),
    surfaceContainer = Color(0xFFEAE1C5),
    surfaceContainerHigh = Color(0xFFE6DCBF),
    surfaceContainerHighest = Color(0xFFE1D7B9),
    outline = Color(0xFF8C897F), // darker stone so text field borders are easy to see
    outlineVariant = Stone
)

// Dark mode: olive background, cream text, the same pink buttons
private val DarkColors = darkColorScheme(
    primary = Pink,
    onPrimary = Olive,
    primaryContainer = Color(0xFF8A4F5A), // deep pink, the top bar and the Booked card
    onPrimaryContainer = Cream,
    secondary = Clay,
    onSecondary = Olive,
    secondaryContainer = Color(0xFF7A4E35), // deep terracotta, the picked chips
    onSecondaryContainer = Cream,
    tertiary = Clay,
    onTertiary = Olive,
    background = Olive,
    onBackground = Cream,
    surface = Olive,
    onSurface = Cream,
    surfaceVariant = Color(0xFF4F5149),
    onSurfaceVariant = Stone,
    // each a little lighter than the olive so cards stand out from the background
    surfaceContainerLowest = Color(0xFF33352F),
    surfaceContainerLow = Color(0xFF44463F),
    surfaceContainer = Color(0xFF484A43),
    surfaceContainerHigh = Color(0xFF515349),
    surfaceContainerHighest = Color(0xFF5A5C53),
    outline = Stone,
    outlineVariant = Color(0xFF5E6057)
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
