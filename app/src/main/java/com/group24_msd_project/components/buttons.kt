package com.group24_msd_project.components

import android.view.View
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier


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