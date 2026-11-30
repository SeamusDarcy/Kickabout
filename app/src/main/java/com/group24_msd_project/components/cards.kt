package com.group24_msd_project.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.group24_msd_project.R
import com.group24_msd_project.util.DateTimeHelper

// The card used across the app, like the booking cards on My Bookings and the cards on the venue screen.
// Kept as its own component so every card can be restyled in one place.
// highlighted gives it the sand primaryContainer colour, like the booking summary once the booking is made
@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = if (highlighted) {
        // primaryContainer is the button colour from the theme, cardColors picks the matching text colour for it
        CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    } else {
        CardDefaults.cardColors()
    }
    // In dark mode the card is the same colour as the background, so it gets a thin border to show its edge.
    // Light mode cards are a different colour already so they don't need one
    val border = if (colors.containerColor == MaterialTheme.colorScheme.background) {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    } else {
        null
    }
    Card(modifier = modifier, colors = colors, border = border, content = content)
}

// A page title, plain centred text with no box, like the venue name
@Composable
fun PageTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.headlineSmall,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth()
    )
}

// "Today", "Tomorrow", or the date like 03/12/2026 for any other day
@Composable
fun friendlyDate(date: String): String {
    val today = DateTimeHelper.todayAsText()
    return when (date) {
        today -> stringResource(R.string.date_today)
        DateTimeHelper.dayAfter(today) -> stringResource(R.string.date_tomorrow)
        else -> DateTimeHelper.displayDate(date)
    }
}

// One line of a two column card, left text on the left and right text lined up on the right.
// Both get half the width (weight 1f each) so every row's columns line up with the rows above and below,
// and a long left text wraps instead of pushing the right one over
@Composable
fun InfoRow(left: String, right: String) {
    InfoRow(left) {
        Text(right, textAlign = TextAlign.End)
    }
}

// Same as above, but the right side can be anything, like the date with its edit icon
@Composable
fun InfoRow(left: String, right: @Composable () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(left, modifier = Modifier.weight(1f))
        // Box with CenterEnd pushes whatever is on the right over to the right edge
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) {
            right()
        }
    }
}

// Underlined text with a small pencil before it, the whole thing can be tapped to change it, like the date on the venue screen.
// It's in the primary colour so it stands out from the plain text around it. The description is read out by TalkBack
@Composable
fun EditableText(text: String, description: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier.clickable(onClickLabel = description, role = Role.Button, onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            Icons.Default.Edit,
            contentDescription = description,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(16.dp)
        )
        // underlined like a link, so it's clear it can be tapped
        Text(text, color = MaterialTheme.colorScheme.primary, textDecoration = TextDecoration.Underline)
    }
}
