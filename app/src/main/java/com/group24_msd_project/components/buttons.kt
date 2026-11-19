package com.group24_msd_project.components

import android.view.View
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp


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
@Composable
fun BoxScope.BottomActionButton(text: String, onClick: () -> Unit) {
    AppButton(
        text, onClick,
        Modifier
            .align(Alignment.BottomCenter)
            .fillMaxWidth()
            .padding(horizontal = 120.dp, vertical = 16.dp)
    )
}

@Composable
fun BoxScope.TopActionButton(text: String, onClick: () -> Unit) {
    AppButton(
        text, onClick,
        Modifier
            .align(Alignment.TopCenter)
            .fillMaxWidth()
            .padding(horizontal = 120.dp, vertical = 16.dp)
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