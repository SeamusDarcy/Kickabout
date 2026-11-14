package com.group24_msd_project.util

import com.group24_msd_project.data.Booking
import com.group24_msd_project.data.BookingStatus

// The two double booking rules, checked before a booking is saved.
// Plain Kotlin with no Room or Android, so it can be unit tested on its own.
// bookingsAtTime should be every booking at the chosen date and hour, at any venue.
object BookingValidator {

    // True if a CONFIRMED booking already holds this venue at this date and hour.
    fun slotTaken(venueId: String, bookingsAtTime: List<Booking>): Boolean {
        for (booking in bookingsAtTime) {
            if (booking.venueId == venueId && booking.status == BookingStatus.CONFIRMED) {
                return true
            }
        }
        return false
    }

    // True if the user is already in a CONFIRMED booking at this date and hour, at any venue.
    // Checks hostId and playerIds, so a player who joined someone else's open game also counts.
    fun userAlreadyBooked(userId: String, bookingsAtTime: List<Booking>): Boolean {
        for (booking in bookingsAtTime) {
            val userInBooking = booking.hostId == userId || booking.playerIds.contains(userId)
            if (userInBooking && booking.status == BookingStatus.CONFIRMED) {
                return true
            }
        }
        return false
    }
}
