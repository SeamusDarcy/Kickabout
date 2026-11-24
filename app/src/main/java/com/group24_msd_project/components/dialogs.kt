package com.group24_msd_project.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.group24_msd_project.R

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

// A popup with one OK button, for telling the user something without asking anything, like Quick Book having nothing to suggest.
// Same border and centring as ConfirmDialog above. OK, pressing outside it or the back button all close it
@Composable
fun InfoDialog(title: String, text: String, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.border(1.dp, MaterialTheme.colorScheme.primary, AlertDialogDefaults.shape),
        title = { Text(title, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
        text = { Text(text) },
        // one button, centred in a full width Row the same way ConfirmDialog centres its two
        confirmButton = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                AppButton(stringResource(R.string.dialog_ok), onDismiss)
            }
        }
    )
}

// The sliding panel itself, used by every bottom sheet in the app (Edit booking and the map filters).
// In dark mode the sheet is the same colour as the screen behind it, so it gets a thin border to show its edge.
// Material's own sheet can't take a border, so it is made see through and a Surface with the border is drawn inside it
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppSheet(onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    val sheetColor = BottomSheetDefaults.ContainerColor
    val border = if (sheetColor == MaterialTheme.colorScheme.background) {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    } else {
        null
    }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.Transparent,
        dragHandle = null // drawn inside the Surface below instead, so it sits within the border
    ) {
        Surface(shape = BottomSheetDefaults.ExpandedShape, color = sheetColor, border = border) {
            Column {
                BottomSheetDefaults.DragHandle(modifier = Modifier.align(Alignment.CenterHorizontally))
                content()
            }
        }
    }
}

// A panel that slides up from the bottom over the page, like Edit booking.
// The content scrolls and is spaced the same as the venue screen. Swiping it down or pressing back calls onDismiss
@Composable
fun AppBottomSheet(onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    AppSheet(onDismiss) {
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
