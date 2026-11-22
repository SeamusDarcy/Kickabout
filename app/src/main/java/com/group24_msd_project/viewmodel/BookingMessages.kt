package com.group24_msd_project.viewmodel

import com.group24_msd_project.R
import com.group24_msd_project.data.BookingResult

// Picks which error message from strings.xml the venue screen shows under the Book button.
// Same idea as authErrorMessage in AuthMessages.kt, it gives back a string id and only the screen turns it into words.
// Int? because null means there is no error to show
fun bookingMessage(result: BookingResult?): Int? {
    return when (result) {
        null -> null // nothing tried yet
        is BookingResult.Success -> null // not an error, the screen builds its own success text from the saved booking
        BookingResult.SlotTaken -> R.string.error_slot_taken
        BookingResult.AlreadyHasBooking -> R.string.error_already_booked
        BookingResult.SlotInPast -> R.string.error_slot_past
        BookingResult.NotSignedIn -> R.string.error_not_signed_in
        // these two reuse the strings sign in already has, the same words fit a booking so no new strings needed
        BookingResult.NoNetwork -> R.string.error_no_network
        BookingResult.UnknownError -> R.string.error_unknown
        BookingResult.BookingChanged -> R.string.error_booking_changed // only changing a booking or joining a game gives this one
        BookingResult.GameFull -> R.string.error_game_full // only joining a game gives this one
    }
    // no else because BookingResult is sealed, if a new case is added later this stops compiling until it gets a message
}
