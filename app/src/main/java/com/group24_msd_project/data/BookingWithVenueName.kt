package com.group24_msd_project.data

// One card on the My Bookings screen: the booking plus the name of its venue.
// Booking only stores venueId, so the name is looked up from the venues list and paired here.
// Not a Room entity and never saved, so the bookings table does not change.
data class BookingWithVenueName(
    val booking: Booking,
    val venueName: String
)
