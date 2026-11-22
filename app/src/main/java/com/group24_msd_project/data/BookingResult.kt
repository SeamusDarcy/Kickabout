package com.group24_msd_project.data

// What happened when the user tried to book. The screen turns each case into a message from strings.xml.
// A sealed class, not an enum, so Success can carry the saved booking for the success text on the venue screen.
sealed class BookingResult {

    // The booking was saved. Holds it so the venue screen can show the venue, date and hour in the success text.
    data class Success(val booking: Booking) : BookingResult()

    // Someone already has this venue at this date and hour.
    // comes from the local check on Room or from the Firestore transaction finding a CONFIRMED doc for the slot
    data object SlotTaken : BookingResult()

    // This user already has a booking somewhere else at this date and hour.
    data object AlreadyHasBooking : BookingResult()

    // The slot has already started or is on an earlier date, so it can no longer be booked.
    data object SlotInPast : BookingResult()

    // Nobody is signed in, so there is no user ID to be the host. The screen shows an error instead of crashing.
    data object NotSignedIn : BookingResult()

    // Firestore could not be reached, phone offline or in airplane mode. Nothing was saved, same idea as AuthResult.NoNetwork
    data object NoNetwork : BookingResult()

    // Any other Firestore error, for example the rules said no. Nothing was saved.
    data object UnknownError : BookingResult()

    // Only for changing a booking from My Bookings. The booking changed on another phone since this one last saw it,
    // it was cancelled or someone joined it, so the move or change is refused and nothing is saved
    // the Firestore transaction finds this, the phone copy in Room might be a moment behind
    data object BookingChanged : BookingResult()

    // Only for joining an open game. Every spot is already taken, so the join is refused and nothing is saved.
    // the Firestore transaction finds this, the screen the user was looking at might be a moment behind
    data object GameFull : BookingResult()
}
