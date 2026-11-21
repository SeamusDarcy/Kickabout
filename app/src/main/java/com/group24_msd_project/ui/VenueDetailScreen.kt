package com.group24_msd_project.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.group24_msd_project.R
import com.group24_msd_project.components.AppButton
import com.group24_msd_project.components.AppIconButton
import com.group24_msd_project.components.AppTextButton
import com.group24_msd_project.components.FieldError
import com.group24_msd_project.data.BookingResult
import com.group24_msd_project.util.BookingForm
import com.group24_msd_project.util.DateTimeHelper
import com.group24_msd_project.viewmodel.BookingViewModel
import com.group24_msd_project.viewmodel.VenueDetailViewModel
import com.group24_msd_project.viewmodel.bookingMessage

// The one and only booking screen (plan change 21 Nov). Opened from "Open venue" on the map,
// and later from View all and Quick Book. Basic venue info at the top, the booking area under it.
// Kept plain on purpose, Jonah makes it look nice later.
// OptIn is kotlin's way of saying yes I know this part of the library is still marked experimental
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun VenueDetailScreen(
    venueId: String,
    onBackToMap: () -> Unit,
    // viewModel() gives the screen its ViewModel, with a default value so callers do not have to pass one
    viewModel: VenueDetailViewModel = viewModel(),
    bookingViewModel: BookingViewModel = viewModel()
) {
    // by collectAsState turns each StateFlow into a value that redraws the screen when it changes
    val venue by viewModel.venue.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()
    val slots by viewModel.slots.collectAsState()
    val selectedHour by viewModel.selectedHour.collectAsState()
    val selectedSport by viewModel.selectedSport.collectAsState()
    val openGame by viewModel.openGame.collectAsState()
    val totalSpots by viewModel.totalSpots.collectAsState()
    val distanceMetres by viewModel.distanceMetres.collectAsState()
    val bookingResultState by bookingViewModel.bookingResult.collectAsState()

    // true while the date picker dialog is open, rememberSaveable so a rotation keeps it open
    var showDatePicker by rememberSaveable { mutableStateOf(false) }

    // Runs once when the screen opens (and again only if venueId changes) and loads the venue
    // LaunchedEffect is for running a suspend function from a composable, a composable can't call launch itself
    LaunchedEffect(venueId) {
        viewModel.loadVenue(venueId)
    }

    // Copies into plain local vals. A value made with "by" can't be smart cast, but a local val can.
    val currentVenue = venue
    val hour = selectedHour
    val sport = selectedSport
    val result = bookingResultState

    // Still loading from Room, or the date has not been set yet, so just a spinner
    if (currentVenue == null || selectedDate.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize()) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        }
        return
    }

    // The whole screen is one column that scrolls, so it still fits in landscape
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Venue info
        Text(currentVenue.name, style = MaterialTheme.typography.headlineSmall)
        Text(currentVenue.address)
        Text(stringResource(R.string.venue_hours, currentVenue.openingHour, currentVenue.closingHour))
        Text(stringResource(R.string.venue_sports, currentVenue.sports.joinToString(", ")))
        Text(stringResource(if (currentVenue.indoor) R.string.venue_indoor else R.string.venue_outdoor))
        // distance is null when we don't know where the user is, so then nothing is shown
        val distance = distanceMetres
        if (distance != null) {
            Text(stringResource(R.string.venue_distance_away, distance / 1000))
        }

        // Date, the button opens the picker. Any change here clears an old result message.
        Text(stringResource(R.string.booking_date, DateTimeHelper.displayDate(selectedDate)))
        AppButton(stringResource(R.string.booking_pick_date), { showDatePicker = true })

        // Slots as chips, taken and started hours are greyed out and can't be tapped
        Text(stringResource(R.string.booking_pick_time), style = MaterialTheme.typography.titleMedium)
        // FlowRow puts chips side by side and wraps onto the next line when the row is full
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (slot in slots) {
                FilterChip(
                    selected = slot.hour == hour,
                    onClick = {
                        viewModel.selectSlot(slot.hour)
                        bookingViewModel.clearResult()
                    },
                    enabled = slot.free,
                    label = { Text(stringResource(R.string.slot_hour, slot.hour)) }
                )
            }
        }

        // Sports as chips, always picked even if the venue only has one
        Text(stringResource(R.string.booking_pick_sport), style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (venueSport in currentVenue.sports) {
                FilterChip(
                    selected = venueSport == sport,
                    onClick = {
                        viewModel.selectSport(venueSport)
                        bookingViewModel.clearResult()
                    },
                    label = { Text(venueSport) }
                )
            }
        }

        // Open game switch, weight(1f) makes the text take the space so the switch sits on the right
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.booking_open_game), modifier = Modifier.weight(1f))
            Switch(checked = openGame, onCheckedChange = { viewModel.setOpenGame(it) })
        }

        // Spots picker, only shown when the open game switch is on
        if (openGame) {
            Text(stringResource(R.string.booking_spots))
            Row(verticalAlignment = Alignment.CenterVertically) {
                AppIconButton(Icons.Default.Remove, stringResource(R.string.spots_less)) {
                    viewModel.decreaseSpots()
                }
                Text(totalSpots.toString(), style = MaterialTheme.typography.titleMedium)
                AppIconButton(Icons.Default.Add, stringResource(R.string.spots_more)) {
                    viewModel.increaseSpots()
                }
            }
        }

        // Book button, greyed until a slot and a sport are picked
        AppButton(
            text = stringResource(R.string.booking_book),
            onClick = {
                // hour and sport are null until picked, so check again to get plain values for bookSlot
                if (hour != null && sport != null) {
                    // spots only matter for an open game, a normal booking sends 0
                    val spots = if (openGame) totalSpots else 0
                    bookingViewModel.bookSlot(currentVenue.id, selectedDate, hour, sport, openGame, spots)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = BookingForm.readyToBook(hour, sport)
        )

        // The result shows right here, there is no separate confirmation screen
        val messageId = bookingMessage(result)
        if (messageId != null) {
            FieldError(true, stringResource(messageId))
        }
        if (result is BookingResult.Success) {
            Text(
                stringResource(
                    R.string.booking_success,
                    currentVenue.name,
                    DateTimeHelper.displayDate(result.booking.date),
                    result.booking.slotHour
                )
            )
        }

        AppButton(stringResource(R.string.venue_back_to_map), onBackToMap, Modifier.fillMaxWidth())
    }

    // Date picker dialog, only drawn while showDatePicker is true
    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            // an object expression, kotlin's way of making a one off class that fills in an interface
            // anonymous class in java. Past days are greyed out so they can't be picked
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    val date = DateTimeHelper.dateFromPickerMillis(utcTimeMillis)
                    return DateTimeHelper.dateIsTodayOrLater(date, DateTimeHelper.todayAsText())
                }
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                AppTextButton(stringResource(R.string.dialog_ok)) {
                    // null if the user pressed OK without tapping a day
                    val millis = pickerState.selectedDateMillis
                    if (millis != null) {
                        viewModel.selectDate(DateTimeHelper.dateFromPickerMillis(millis))
                        bookingViewModel.clearResult()
                    }
                    showDatePicker = false
                }
            },
            dismissButton = {
                AppTextButton(stringResource(R.string.dialog_cancel)) { showDatePicker = false }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}
