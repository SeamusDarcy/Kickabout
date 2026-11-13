package com.group24_msd_project.data

// What happened when the user tried to book. The screen turns each value into a message from strings.xml.
// Validation will add more values later if needed.
enum class BookingResult {
    SUCCESS,
    SLOT_TAKEN,
    ALREADY_HAS_BOOKING
}