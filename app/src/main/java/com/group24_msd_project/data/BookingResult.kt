package com.group24_msd_project.data

// What happened when the user tried to book. The screen turns each case into a message from strings.xml.
// A sealed class, not an enum, so Success can carry the saved booking for the Confirmation screen.
sealed class BookingResult {

    // The booking was saved. Holds it so the Confirmation screen can show the details.
    data class Success(val booking: Booking) : BookingResult()

    // Someone already has this venue at this date and hour.
    data object SlotTaken : BookingResult()

    // This user already has a booking somewhere else at this date and hour.
    data object AlreadyHasBooking : BookingResult()

    // The slot has already started or is on an earlier date, so it can no longer be booked.
    data object SlotInPast : BookingResult()

    // Nobody is signed in, so there is no user ID to be the host. The screen shows an error instead of crashing.
    data object NotSignedIn : BookingResult()
}
