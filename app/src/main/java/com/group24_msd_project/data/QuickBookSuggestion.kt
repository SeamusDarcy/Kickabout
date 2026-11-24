package com.group24_msd_project.data

// The one slot Quick Book suggests, the map's Quick Book button opens Venue Detail with it filled in.
// Not a Room entity and never saved, it is worked out again whenever the bookings or filters change.
// Same as VenueWithDistance, just a plain data class sitting in data/.
// Every field has a default like the other classes, venueId empty means nothing real yet.
// date is a String like 2026-12-03 and slotHour is 19 for 19:00 to 20:00, same as Booking.
data class QuickBookSuggestion(
    val venueId: String = "",
    val venueName: String = "",
    val date: String = "",
    val slotHour: Int = 0,
    val sport: String = ""
)
