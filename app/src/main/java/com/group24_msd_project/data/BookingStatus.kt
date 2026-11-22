package com.group24_msd_project.data

// enum class acts very similar to enum in java
// The three states a booking can be in.
enum class BookingStatus {
    CONFIRMED,
    CANCELLED,
    COMPLETED,
    // the old slot of a booking that was moved to a new date or time from My Bookings.
    // Kept apart from CANCELLED so it isn't shown as a cancelled booking in Past, the moved booking is shown instead
    MOVED
}