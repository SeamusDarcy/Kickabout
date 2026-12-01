package com.group24_msd_project.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.group24_msd_project.R
import com.group24_msd_project.components.AppBottomSheet
import com.group24_msd_project.components.AppButton
import com.group24_msd_project.components.BookingResultText
import com.group24_msd_project.components.ChipPicker
import com.group24_msd_project.components.FutureDatePickerDialog
import com.group24_msd_project.components.NumberStepper
import com.group24_msd_project.components.SectionTitle
import com.group24_msd_project.components.SwitchRow
import com.group24_msd_project.data.Booking
import com.group24_msd_project.data.BookingResult
import com.group24_msd_project.util.BookingChanges
import com.group24_msd_project.util.DateTimeHelper
import com.group24_msd_project.viewmodel.BookingViewModel
import com.group24_msd_project.viewmodel.VenueDetailViewModel

// A smaller version of the venue booking page, slid up from My Bookings.
// Only the date, the time, and making a private game open can change. An open game stays open.
// Uses the same ViewModels as the venue screen, so the slots and the checks are exactly the same
@Composable
fun EditBookingSheet(
    booking: Booking,
    onClose: () -> Unit,
    viewModel: VenueDetailViewModel = viewModel(),
    bookingViewModel: BookingViewModel = viewModel()
) {
    val venue by viewModel.venue.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()
    val slots by viewModel.slots.collectAsState()
    val selectedHour by viewModel.selectedHour.collectAsState()
    val openGame by viewModel.openGame.collectAsState()
    val totalSpots by viewModel.totalSpots.collectAsState()
    val result by bookingViewModel.bookingResult.collectAsState()

    var showDatePicker by rememberSaveable { mutableStateOf(false) }

    // Fills the form in with this booking when the sheet opens
    LaunchedEffect(booking.id) {
        viewModel.startEditing(booking)
        bookingViewModel.clearResult()
    }

    // Closing forgets which booking was being edited, so opening the same one again starts fresh
    val close = {
        viewModel.stopEditing()
        onClose()
    }

    // Runs when the sheet leaves the screen for any reason (closed, saved, or the booking moved out of the list),
    // so an old "saved" or error result can't show up, or close the sheet straight away, next time it opens
    DisposableEffect(Unit) {
        onDispose { bookingViewModel.clearResult() }
    }

    // Saved, so the sheet closes and the card on My Bookings updates by itself
    LaunchedEffect(result) {
        if (result is BookingResult.Success) {
            close()
        }
    }

    val hour = selectedHour
    // The ViewModel's date is "" on the very first frame, before startEditing has run,
    // and displayDate crashes on "". ifEmpty uses the booking's own date until then
    val date = selectedDate.ifEmpty { booking.date }

    AppBottomSheet(onDismiss = close) {
        Text(stringResource(R.string.edit_booking_title), style = MaterialTheme.typography.titleLarge)
        // ?: "" so nothing shows while the venue is still loading
        Text(venue?.name ?: "")

        // Date
        Text(stringResource(R.string.booking_date, DateTimeHelper.displayDate(date)))
        AppButton(stringResource(R.string.booking_pick_date), { showDatePicker = true })

        // Time slots, this booking's own time shows as free and picked
        SectionTitle(stringResource(R.string.booking_pick_time))
        ChipPicker(
            items = slots,
            selected = slots.find { it.hour == hour },
            label = { stringResource(R.string.slot_hour, it.hour) },
            isEnabled = { it.free }
        ) {
            viewModel.selectSlot(it.hour)
            bookingViewModel.clearResult()
        }
        // every hour on this day has already started (late in the day), so say so instead of showing nothing
        if (slots.isEmpty()) {
            Text(stringResource(R.string.booking_no_times))
        }

        // A private game can be made open, an open game can't go back to private
        if (booking.openGame) {
            Text(stringResource(R.string.booking_open_stays_open))
        } else {
            SwitchRow(stringResource(R.string.booking_open_game), openGame) { viewModel.setOpenGame(it) }
            if (openGame) {
                SectionTitle(stringResource(R.string.booking_spots))
                NumberStepper(
                    totalSpots,
                    stringResource(R.string.spots_less),
                    stringResource(R.string.spots_more),
                    onLess = { viewModel.decreaseSpots() },
                    onMore = { viewModel.increaseSpots() }
                )
            }
        }

        // Save, greyed out until a time is picked and something is actually different
        AppButton(
            text = stringResource(R.string.booking_save_changes),
            onClick = {
                if (hour != null) {
                    bookingViewModel.changeBooking(booking, date, hour, openGame, totalSpots)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = hour != null && BookingChanges.hasChanges(booking, date, hour, openGame)
        )

        // Errors show here (slot just taken, no network...), success closes the sheet instead
        BookingResultText(result)
    }

    if (showDatePicker) {
        FutureDatePickerDialog(
            selectedDate = date,
            onPick = { date ->
                viewModel.selectDate(date)
                bookingViewModel.clearResult()
            },
            onDismiss = { showDatePicker = false }
        )
    }
}
