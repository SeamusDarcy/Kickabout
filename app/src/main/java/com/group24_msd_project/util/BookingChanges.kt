package com.group24_msd_project.util

import com.group24_msd_project.data.Booking
import com.group24_msd_project.data.BookingStatus

// The rules for changing a booking from My Bookings. The host can move it to another date or time
// and make a private game open, but an open game can never go back to private.
// Plain Kotlin with no Room or Android, so it can be unit tested on its own.
object BookingChanges {

    // True if the user picked something different from what the booking already is.
    // Turning the open game switch on only counts for a private game, an open game is already open
    fun hasChanges(old: Booking, date: String, slotHour: Int, openGame: Boolean): Boolean {
        return date != old.date || slotHour != old.slotHour || (openGame && !old.openGame)
    }

    // Builds the booking as it will be after the change.
    // The id is made from the venue, date and hour, so a new date or time means a new id (a new Firestore doc).
    // copy makes a new Booking with these fields swapped and the rest (venue, sport, host, players) kept the same
    fun changedBooking(old: Booking, date: String, slotHour: Int, openGame: Boolean, totalSpots: Int): Booking {
        // once open, always open, so the switch being off can't make an open game private
        val nowOpen = old.openGame || openGame

        // An open game keeps its own spots. A private game made open takes the picked spots,
        // with the host filling the first one, same as booking a new open game
        val spots = if (old.openGame) old.totalSpots else if (nowOpen) totalSpots else 0
        val filled = if (old.openGame) old.filledSpots else if (nowOpen) 1 else 0

        return old.copy(
            id = BookingIds.bookingDocId(old.venueId, date, slotHour),
            date = date,
            slotHour = slotHour,
            status = BookingStatus.CONFIRMED,
            openGame = nowOpen,
            totalSpots = spots,
            filledSpots = filled
        )
    }
}
