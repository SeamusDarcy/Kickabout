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
    }
    // no else because BookingResult is sealed, if Part B adds NoNetwork this stops compiling until it gets a message
}
