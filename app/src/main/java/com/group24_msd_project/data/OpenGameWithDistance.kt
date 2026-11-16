package com.group24_msd_project.data

// One open game plus its venue name and how far the venue is from the user, for the Open Bookings list.
// Not a Room entity and never saved, because the distance changes every time the user moves.
// distanceMetres is null when the user's position is not known, or when the venue could not be found.
data class OpenGameWithDistance(
    val booking: Booking,
    val venueName: String,
    val distanceMetres: Double?
)
