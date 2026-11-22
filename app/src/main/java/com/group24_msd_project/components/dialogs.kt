package com.group24_msd_project.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

// A yes or no popup, for anything that can't be undone like cancelling a booking.
// The title and buttons are centred, the body text stays left aligned so longer text is easy to read.
// Pressing outside it or the back button counts as no
@Composable
fun ConfirmDialog(
    title: String,
    text: String,
    confirmText: String,
    dismissText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        // same purple border as the booking cards, drawn with the dialog's own rounded shape so it follows the corners
        modifier = Modifier.border(1.dp, MaterialTheme.colorScheme.primary, AlertDialogDefaults.shape),
        // fillMaxWidth so the title has the whole width to centre in
        title = { Text(title, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
        text = { Text(text) },
        // AlertDialog normally pushes its buttons to the right, so both go in one centred Row instead
        // and the dismissButton slot is left empty
        confirmButton = {
            // SpaceEvenly makes the gap left of, between and right of the buttons all the same size
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                AppButton(confirmText, onConfirm)
                AppButton(dismissText, onDismiss)
            }
        }
    )
}

// A panel that slides up from the bottom over the page, like Edit booking.
// The content scrolls and is spaced the same as the venue screen. Swiping it down or pressing back calls onDismiss
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppBottomSheet(onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    // In dark mode the sheet is the same colour as the screen behind it, so it gets a thin border to show its edge
    val sheetColor = BottomSheetDefaults.ContainerColor
    val edge = if (sheetColor == MaterialTheme.colorScheme.background) {
        Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, BottomSheetDefaults.ExpandedShape)
    } else {
        Modifier
    }
    ModalBottomSheet(onDismissRequest = onDismiss, modifier = edge) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content
        )
    }
}
