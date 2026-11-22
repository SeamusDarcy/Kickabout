package com.group24_msd_project.util

import com.group24_msd_project.data.Booking
import com.group24_msd_project.data.BookingResult
import com.group24_msd_project.data.BookingStatus

// The rules for joining an open game. Plain Kotlin with no Room or Firestore, so it can be unit tested on its own.
// Same idea as BookingValidator, it only looks at the data it is given and says what should happen.
// joinGameOnline in BookingRepository reads the game inside a Firestore transaction and asks this what to do with it.
object GameJoin {

    // Gives back the reason the user can't join, or null if they can. null as a signal for nothing wrong, same as localCheck in BookingViewModel.
    // booking is Booking? because toObject gives back null when the doc is not in Firestore at all.
    fun checkJoin(booking: Booking?, userId: String): BookingResult? {
        // the game is not there any more, so what the user was looking at is out of date
        if (booking == null) {
            return BookingResult.BookingChanged
        }
        // after the null check above kotlin knows booking is a plain Booking from here on, thats the smart cast

        // not CONFIRMED means it was cancelled or moved, not open means it is a private booking
        // either way the screen is out of date, one if line so one test covers both
        if (booking.status != BookingStatus.CONFIRMED || !booking.openGame) {
            return BookingResult.BookingChanged
        }

        // already one of the players. The host is in playerIds from the start so joining your own game ends up here too
        // contains is the same as contains on a java List
        if (booking.playerIds.contains(userId)) {
            return BookingResult.AlreadyHasBooking
        }

        // every spot is taken, filledSpots counts the host
        // >= and not == so a bad count can never let one more person in
        if (booking.filledSpots >= booking.totalSpots) {
            return BookingResult.GameFull
        }

        return null // none of the rules said no, so the user can join
    }

    // The game as it is once the user has joined, same game with them added to the players and one more spot filled.
    // Booking is a data class so copy makes a new one with just these two fields swapped, the old one is not changed.
    // + on a List gives a new list with the item on the end, like making a new ArrayList and calling add in java
    fun withPlayer(booking: Booking, userId: String): Booking {
        return booking.copy(
            playerIds = booking.playerIds + userId,
            filledSpots = booking.filledSpots + 1
        )
    }
}
