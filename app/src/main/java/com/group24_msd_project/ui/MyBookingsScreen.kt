package com.group24_msd_project.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.group24_msd_project.R
import com.group24_msd_project.components.AppTabs
import com.group24_msd_project.components.BookingCardList
import com.group24_msd_project.components.ConfirmDialog
import com.group24_msd_project.components.FieldError
import com.group24_msd_project.components.LoadingOrEmpty
import com.group24_msd_project.util.DateTimeHelper
import com.group24_msd_project.viewmodel.MyBookingsViewModel

// The signed in user's bookings, split into Upcoming and Past tabs.
// The host can edit or cancel an upcoming booking before it starts
@Composable
fun MyBookingsScreen(viewModel: MyBookingsViewModel = viewModel()) {
    val upcoming by viewModel.upcoming.collectAsState()
    val past by viewModel.past.collectAsState()
    val cancelFailed by viewModel.cancelFailed.collectAsState()

    // 0 is Upcoming, 1 is Past. Saveable so a rotation keeps the same tab
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    // Ids of the booking the edit sheet or cancel popup is open for, null when closed.
    // Just the id is saved (a whole Booking can't go in a bundle) so a rotation keeps them open
    var editId by rememberSaveable { mutableStateOf<String?>(null) }
    var cancelId by rememberSaveable { mutableStateOf<String?>(null) }

    val showingUpcoming = selectedTab == 0
    val bookings = if (showingUpcoming) upcoming else past

    Column(modifier = Modifier.fillMaxSize()) {
        AppTabs(
            listOf(stringResource(R.string.bookings_upcoming), stringResource(R.string.bookings_past)),
            selectedTab
        ) {
            selectedTab = it
            viewModel.clearCancelError()
        }

        // Shown when a cancel didn't go through, the booking stays in the list
        FieldError(cancelFailed, stringResource(R.string.error_cancel_failed), Modifier.padding(16.dp))

        Box(modifier = Modifier.fillMaxSize()) {
            // Edit and Cancel only ever show on the Upcoming tab
            BookingCardList(
                bookings,
                canEdit = { showingUpcoming && viewModel.canEdit(it) },
                canCancel = { showingUpcoming && viewModel.canCancel(it) },
                onEdit = { editId = it.id },
                onCancel = { cancelId = it.id }
            )
            LoadingOrEmpty(
                bookings,
                stringResource(if (showingUpcoming) R.string.bookings_none_upcoming else R.string.bookings_none_past)
            )
        }
    }

    // Looks the open booking up in Upcoming. If it's gone from there (moved or cancelled) the sheet or popup just closes
    val bookingToEdit = upcoming?.find { it.booking.id == editId }?.booking
    val bookingToCancel = upcoming?.find { it.booking.id == cancelId }?.booking

    // Once the list has loaded, forget an id that isn't in it any more. Otherwise moving a booking
    // back to its old time later would bring back the same id and pop the sheet open by itself
    LaunchedEffect(upcoming) {
        if (upcoming != null) {
            if (bookingToEdit == null) editId = null
            if (bookingToCancel == null) cancelId = null
        }
    }

    if (bookingToEdit != null) {
        EditBookingSheet(bookingToEdit, onClose = { editId = null })
    }

    if (bookingToCancel != null) {
        ConfirmDialog(
            title = stringResource(R.string.cancel_confirm_title),
            // an open game gets a stronger warning, cancelling it cancels it for everyone who joined
            text = stringResource(
                if (bookingToCancel.openGame) R.string.cancel_confirm_text_open else R.string.cancel_confirm_text,
                DateTimeHelper.displayDate(bookingToCancel.date),
                bookingToCancel.slotHour
            ),
            confirmText = stringResource(R.string.booking_cancel),
            dismissText = stringResource(R.string.booking_keep),
            onConfirm = {
                viewModel.cancelBooking(bookingToCancel.id)
                cancelId = null
            },
            onDismiss = { cancelId = null }
        )
    }
}
