package com.group24_msd_project.util

import com.group24_msd_project.data.Booking
import com.group24_msd_project.data.BookingStatus

// The rules for changing a booking from My Bookings. The host can move it to another date or time
// and make a private game open, but an open game can never go back to private.
// Plain Kotlin with no Room or Android, so it can be unit tested on its own.
// Jonah wrote the rules (22 Nov), same rules here just written out step by step so each one can be explained on its own
object BookingChanges {

    // True if the user picked something different from what the booking already is.
    // the screen uses it to only turn the Save button on when theres actually something to save
    fun hasChanges(old: Booking, date: String, slotHour: Int, openGame: Boolean): Boolean {
        // a new date or a new hour is a different slot, so thats a change
        if (date != old.date || slotHour != old.slotHour) {
            return true
        }
        // turning the open game switch on only counts for a private game, an open game is already open
        // and turning it off does nothing because an open game cant go back to private
        if (openGame && !old.openGame) {
            return true
        }
        return false // same slot and nothing new about the open game
    }

    // Builds the booking as it will be after the change.
    // The id is made from the venue, date and hour, so a new date or time means a new id (a new Firestore doc).
    fun changedBooking(old: Booking, date: String, slotHour: Int, openGame: Boolean, totalSpots: Int): Booking {
        // once open, always open, so the switch being off can't make an open game private
        val nowOpen = old.openGame || openGame

        // the spots start as a private booking has them, 0 and 0, then the two open cases below change them
        // var because they get changed in the if, same as a normal java local
        var spots = 0
        var filled = 0
        if (old.openGame) {
            // already an open game, it keeps its own spots and whoever already joined
            spots = old.totalSpots
            filled = old.filledSpots
        } else if (nowOpen) {
            // a private game being made open takes the spots the user picked,
            // with the host filling the first one, same as booking a new open game in bookSlot
            spots = totalSpots
            filled = 1
        }

        // copy makes a new Booking with only these fields swapped, everything else (venue, sport, host, players) stays the same
        // the old booking is not changed, data class vals cant be changed so copy is how you get an edited version
        return old.copy(
            id = BookingIds.bookingDocId(venueId = old.venueId, date = date, slotHour = slotHour),
            date = date,
            slotHour = slotHour,
            status = BookingStatus.CONFIRMED,
            openGame = nowOpen,
            totalSpots = spots,
            filledSpots = filled
        )
    }
}
