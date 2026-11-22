package com.group24_msd_project.util

import com.group24_msd_project.data.Booking
import com.group24_msd_project.data.BookingStatus
import com.group24_msd_project.data.OpenGameWithDistance
import com.group24_msd_project.data.Venue

// Picks the open games a player could still join and sorts them nearest first, then soonest first.
// Plain Kotlin with no Room or Android, so it can be unit tested on its own.
// The user's position, today and currentHour are passed in rather than read here, so tests can pick any values.
object OpenGameRanking {

    // Keeps a booking only if it is an open game, still Confirmed, has a spot left, and has not started yet.
    // A game that has started is hidden because nobody can join it any more (same rule as the slot grid).
    // userId is the signed in user, and a game they are already in is hidden too. playerIds has the host in it from the start
    // so this drops the games they host and the ones they joined, theres nothing left to join there.
    // userId is last and defaults to null, null means nobody is signed in so nothing gets hidden for that reason
    fun joinableGames(bookings: List<Booking>, today: String, currentHour: Int, userId: String? = null): List<Booking> {
        val result = mutableListOf<Booking>()
        for (booking in bookings) {
            val confirmed = booking.status == BookingStatus.CONFIRMED
            val hasFreeSpot = booking.filledSpots < booking.totalSpots
            val started = DateTimeHelper.slotHasStarted(booking.date, booking.slotHour, today, currentHour)
            // userId != null first so kotlin knows its a plain String when contains runs, same smart cast as before
            val alreadyIn = userId != null && booking.playerIds.contains(userId)
            if (booking.openGame && confirmed && hasFreeSpot && !started && !alreadyIn) {
                result.add(booking)
            }
        }
        return result
    }

    // Filters the bookings, adds each venue's name and distance, and sorts the games.
    // Order: nearest first, then earliest date, then earliest hour.
    // If the position is unknown every distance is null, so the order is just date then hour.
    // If a game's venue is missing from the list, the venueId is shown as the name and it sorts after the others.
    fun rankOpenGames(
        bookings: List<Booking>,
        venues: List<Venue>,
        userLatitude: Double?,
        userLongitude: Double?,
        today: String,
        currentHour: Int,
        userId: String? = null // passed on to joinableGames, the signed in user whose own games are left out
    ): List<OpenGameWithDistance> {
        // Build the lookup once, so each game finds its venue straight away instead of searching the whole list.
        val venuesById = mutableMapOf<String, Venue>()
        for (venue in venues) {
            venuesById[venue.id] = venue
        }

        val result = mutableListOf<OpenGameWithDistance>()
        for (booking in joinableGames(bookings, today, currentHour, userId)) {
            val venue = venuesById[booking.venueId]
            val venueName = venue?.name ?: booking.venueId

            var distance: Double? = null
            if (venue != null && userLatitude != null && userLongitude != null) {
                distance = VenueRanking.distanceInMetres(userLatitude, userLongitude, venue.latitude, venue.longitude)
            }
            result.add(OpenGameWithDistance(booking = booking, venueName = venueName, distanceMetres = distance))
        }

        // A null distance counts as the largest possible, so unknown distances go to the end.
        return result.sortedWith(
            compareBy(
                { it.distanceMetres ?: Double.MAX_VALUE },
                { it.booking.date },
                { it.booking.slotHour }
            )
        )
    }
}
