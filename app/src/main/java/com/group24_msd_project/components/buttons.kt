package com.group24_msd_project.components

import android.view.View
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.group24_msd_project.R


// The main filled button used everywhere
@Composable
fun AppButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
    ) {
        Text(text)
    }
}

@Composable
fun AppTextButton(text: String, onClick: () -> Unit) {
    TextButton(onClick = onClick) {
        Text(text)
    }
}

// A button that is just an icon, like the settings cog. The description is read out by TalkBack
@Composable
fun AppIconButton(icon: ImageVector, description: String, filled: Boolean = false, modifier: Modifier = Modifier, onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        modifier = modifier,
        colors = if (filled) {
            IconButtonDefaults.iconButtonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        }
        else {
            IconButtonDefaults.iconButtonColors()
        }
    ) {
        Icon(icon, contentDescription = description)
    }
}

// A main button floating at the bottom middle of the screen, like "Open venue" on the map.
// Use inside a Box so it sits on top of the content
// How wide the main action buttons are, so they're all the same size on every page:
// the screen width minus 120dp each side, which is the size the map's buttons always had.
// coerceAtLeast stops it getting too narrow on a very small screen
@Composable
fun actionButtonWidth(): Dp = (LocalConfiguration.current.screenWidthDp - 240).coerceAtLeast(160).dp

// The main button floating at the bottom middle of the screen, like View all / Open venue on the map.
// Whenever its text changes the old button drops down out of sight and the new one pops up in its place.
// AnimatedContent plays that every time targetState (the text here) changes
@Composable
fun BoxScope.BottomActionButton(text: String, onClick: () -> Unit) {
    AnimatedContent(
        targetState = text,
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(vertical = 16.dp),
        transitionSpec = {
            // the new button waits for the old one to finish dropping (delayMillis) then rises up.
            // it * 2 is twice the button's height, enough to be fully below the bottom edge
            (slideInVertically(tween(200, delayMillis = 200)) { it * 2 } + fadeIn(tween(200, delayMillis = 200)))
                .togetherWith(slideOutVertically(tween(200)) { it * 2 } + fadeOut(tween(200)))
                // clip = false so the button can slide outside its own box instead of being cut off
                .using(SizeTransform(clip = false))
        },
        label = "bottom button"
    ) { shownText ->
        AppButton(shownText, onClick, Modifier.width(actionButtonWidth()))
    }
}

// The filter icon button from the map. filled shows the user they have a filter on
@Composable
fun FilterButton(filled: Boolean, onClick: () -> Unit) {
    AppIconButton(Icons.Default.FilterList, stringResource(R.string.filter), filled = filled, onClick = onClick)
}

// A main button in a row of buttons, like Back to map and Book pinned at the bottom of the venue screen.
// Same width as the map's buttons, but weight(fill = false) lets it shrink to its share of the row
// if two of them wouldn't fit side by side (in landscape for example)
@Composable
fun RowScope.ActionButton(text: String, onClick: () -> Unit, enabled: Boolean = true) {
    AppButton(
        text, onClick,
        Modifier
            .weight(1f, fill = false)
            .width(actionButtonWidth()),
        enabled = enabled
    )
}

// A main button centred in a column, the same size as the map's buttons. Used for Book, Back to map, Log in, Register
@Composable
fun ColumnScope.ActionButton(text: String, onClick: () -> Unit, enabled: Boolean = true) {
    AppButton(
        text, onClick,
        Modifier
            .align(Alignment.CenterHorizontally)
            .width(actionButtonWidth()),
        enabled = enabled
    )
}

// Fade out, then hide
fun hideButton(button: View) {
    button.animate()
        .alpha(0f)
        .setDuration(300)
        .withEndAction { button.visibility = View.GONE }
        .start()
}

// Show, then fade in
fun showButton(button: View) {
    button.alpha = 0f
    button.visibility = View.VISIBLE
    button.animate()
        .alpha(1f)
        .setDuration(300)
        .start()
}