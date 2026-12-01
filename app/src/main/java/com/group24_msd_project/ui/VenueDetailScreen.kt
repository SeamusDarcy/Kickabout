package com.group24_msd_project.ui

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.group24_msd_project.R
import com.group24_msd_project.components.sportLabel
import com.group24_msd_project.components.ActionButton
import com.group24_msd_project.components.BookingSummary
import com.group24_msd_project.components.BookingResultText
import com.group24_msd_project.components.ChipPicker
import com.group24_msd_project.components.FutureDatePickerDialog
import com.group24_msd_project.components.LoadingScreen
import com.group24_msd_project.components.NumberStepper
import com.group24_msd_project.components.PageTitle
import com.group24_msd_project.components.PinnedButtonsScreen
import com.group24_msd_project.components.SectionTitle
import com.group24_msd_project.components.SwitchRow
import com.group24_msd_project.components.VenueInfo
import com.group24_msd_project.data.BookingResult
import com.group24_msd_project.util.BookingForm
import com.group24_msd_project.viewmodel.BookingViewModel
import com.group24_msd_project.viewmodel.VenueDetailViewModel

// The one and only booking screen (plan change 21 Nov). Opened from "Open venue" on the map,
// from View all and from the Quick Book button. Basic venue info at the top, the booking area under it.
// Any change to the date, slot or sport clears an old result message.
// quickDate quickHour and quickSport are only filled in when Quick Book opened the screen, the defaults
// "" -1 "" match the navArgument defaults in MainMenuScreen so every other caller can just leave them out
@Composable
fun VenueDetailScreen(
    venueId: String,
    onBackToMap: () -> Unit,
    quickDate: String = "",
    quickHour: Int = -1,
    quickSport: String = "",
    viewModel: VenueDetailViewModel = viewModel(),
    bookingViewModel: BookingViewModel = viewModel()
) {
    val venue by viewModel.venue.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()
    val slots by viewModel.slots.collectAsState()
    val selectedHour by viewModel.selectedHour.collectAsState()
    val selectedSport by viewModel.selectedSport.collectAsState()
    val openGame by viewModel.openGame.collectAsState()
    val totalSpots by viewModel.totalSpots.collectAsState()
    val distanceMetres by viewModel.distanceMetres.collectAsState()
    val venueNotFound by viewModel.venueNotFound.collectAsState()
    val rainLikely by viewModel.rainLikely.collectAsState() // true only for an outdoor venue with 60 percent rain or more at the picked hour
    val bookingResult by bookingViewModel.bookingResult.collectAsState()

    // true while the date picker popup is open, saveable so a rotation keeps it open
    var showDatePicker by rememberSaveable { mutableStateOf(false) }

    // Loads the venue once when the screen opens
    // a date means Quick Book sent us here, so startQuickBook fills in the date hour and sport first and then loads
    // the venue itself. No date means a normal tap so just load like before
    // a rotation runs this again but startQuickBook has its own flag so it wont wipe what the user changed
    LaunchedEffect(venueId) {
        if (quickDate.isNotEmpty()) {
            viewModel.startQuickBook(venueId, quickDate, quickHour, quickSport)
        } else {
            viewModel.loadVenue(venueId)
        }
    }

    // Local copies so kotlin can smart cast them, a "by" value can't be
    val currentVenue = venue
    val hour = selectedHour
    val sport = selectedSport

    // Room answered and has no venue for this id, so say so instead of spinning forever
    // this has to come before the loading check below because the venue is still null in this case
    // return just stops the function so nothing under it gets drawn
    if (venueNotFound) {
        PinnedButtonsScreen(
            buttons = { ActionButton(stringResource(R.string.venue_back_to_map), onBackToMap) }
        ) {
            Text(stringResource(R.string.venue_not_found))
        }
        return
    }

    // Still loading from Room, or the date has not been set yet
    if (currentVenue == null || selectedDate.isEmpty()) {
        LoadingScreen()
        return
    }

    // The booking just made, null until Book works. as? gives null if the result is anything but Success
    val booked = (bookingResult as? BookingResult.Success)?.booking

    // Back to map on the left and Book on the right stay pinned to the bottom,
    // with any error and then the booking summary (which updates as the user picks) just above them.
    // Once booked the summary shows the saved booking, because its slot is now taken and gets unselected
    PinnedButtonsScreen(
        above = {
            BookingResultText(bookingResult)
            BookingSummary(
                venue = currentVenue,
                date = booked?.date ?: selectedDate,
                hour = booked?.slotHour ?: hour,
                sport = booked?.sport ?: sport,
                openGame = booked?.openGame ?: openGame,
                totalSpots = booked?.totalSpots ?: totalSpots,
                booked = booked != null
            )
        },
        buttons = {
            ActionButton(stringResource(R.string.venue_back_to_map), onBackToMap)
            // Book, greyed out until a slot and a sport are picked. A normal booking sends 0 spots
            ActionButton(
                text = stringResource(R.string.booking_book),
                onClick = {
                    if (hour != null && sport != null) {
                        val spots = if (openGame) totalSpots else 0
                        bookingViewModel.bookSlot(currentVenue.id, selectedDate, hour, sport, openGame, spots)
                    }
                },
                enabled = BookingForm.readyToBook(hour, sport)
            )
        }
    ) {
        // Venue name and info, tapping the date in it opens the date picker
        PageTitle(currentVenue.name)
        VenueInfo(currentVenue, distanceMetres, selectedDate) { showDatePicker = true }

        // Time slots, taken and started hours are greyed out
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
        // Rain warning, plain text under the times so it changes as soon as another hour is tapped.
        // The ViewModel already says false for indoor venues, no hour picked or a failed call, so the screen only needs the one if
        if (rainLikely) {
            Text(stringResource(R.string.rain_likely))
        }

        // Sport, always picked even if the venue only has one
        SectionTitle(stringResource(R.string.booking_pick_sport))
        ChipPicker(currentVenue.sports, sport, label = { sportLabel(it) }) {
            viewModel.selectSport(it)
            bookingViewModel.clearResult()
        }

        // Open game switch, and the number of players only while it's on
        // these clear the result too, so the highlighted Booked card goes back to normal once the user starts a new booking
        SwitchRow(stringResource(R.string.booking_open_game), openGame) {
            viewModel.setOpenGame(it)
            bookingViewModel.clearResult()
        }
        if (openGame) {
            SectionTitle(stringResource(R.string.booking_spots))
            NumberStepper(
                totalSpots,
                stringResource(R.string.spots_less),
                stringResource(R.string.spots_more),
                onLess = {
                    viewModel.decreaseSpots()
                    bookingViewModel.clearResult()
                },
                onMore = {
                    viewModel.increaseSpots()
                    bookingViewModel.clearResult()
                }
            )
        }
    }

    if (showDatePicker) {
        FutureDatePickerDialog(
            selectedDate = selectedDate,
            onPick = { date ->
                viewModel.selectDate(date)
                bookingViewModel.clearResult()
            },
            onDismiss = { showDatePicker = false }
        )
    }
}
