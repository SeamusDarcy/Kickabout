package com.group24_msd_project.util

import com.group24_msd_project.data.Booking
import com.group24_msd_project.data.BookingStatus
import com.group24_msd_project.data.BookingWithVenueName
import com.group24_msd_project.data.Venue

// Builds the Upcoming and Past lists for My Bookings.
// Plain Kotlin with no Room or Android, so it can be unit tested on its own.
// today and currentHour are passed in rather than read here, so tests can pick any "now".
object BookingLists {

    // Pairs every booking with the name of its venue.
    // If a venue is missing, the venueId is shown instead so the card is never blank.
    fun addVenueNames(bookings: List<Booking>, venues: List<Venue>): List<BookingWithVenueName> {
        // Build the lookup once, so each booking finds its name straight away instead of searching the whole list.
        val namesById = mutableMapOf<String, String>()
        for (venue in venues) {
            namesById[venue.id] = venue.name
        }

        val result = mutableListOf<BookingWithVenueName>()
        for (booking in bookings) {
            val venueName = namesById[booking.venueId] ?: booking.venueId
            result.add(BookingWithVenueName(booking = booking, venueName = venueName))
        }
        return result
    }

    // Keeps only the bookings this user is in, for My Bookings and Open Recent.
    // Room holds every booking from every phone (the listener copies them all in), so this is what picks out the users own
    // playerIds always has the host in it, so one check finds the games they host and the open games they joined
    // userId is String? because nobody might be signed in, then there are no bookings of theirs so its an empty list
    fun forUser(bookings: List<Booking>, userId: String?): List<Booking> {
        if (userId == null) {
            return emptyList()
        }
        val result = mutableListOf<Booking>()
        for (booking in bookings) {
            // contains is the same as contains on a java List
            if (booking.playerIds.contains(userId)) {
                result.add(booking)
            }
        }
        return result
    }

    // True if the Cancel button should show on this booking.
    // Only the host can cancel (the Firestore rules say so too), only a confirmed booking,
    // and only before it starts, a game already being played can't be cancelled
    fun canCancel(booking: Booking, userId: String?, today: String, currentHour: Int): Boolean {
        if (booking.status != BookingStatus.CONFIRMED) {
            return false
        }
        if (userId == null || booking.hostId != userId) {
            return false
        }
        return !DateTimeHelper.slotHasStarted(booking.date, booking.slotHour, today, currentHour)
    }

    // True if the Edit button should show. Same as cancel, plus nobody else has joined yet,
    // because moving a game would change it for players who already said yes to that time
    fun canEdit(booking: Booking, userId: String?, today: String, currentHour: Int): Boolean {
        return canCancel(booking, userId, today, currentHour) && booking.playerIds.size <= 1
    }

    // True once the slot has ended. slotHour 19 runs 19:00 to 20:00, so it has passed from 20:00.
    // Differs from slotHasStarted on purpose. A game in progress has started but is still upcoming.
    fun hasPassed(date: String, slotHour: Int, today: String, currentHour: Int): Boolean {
        if (date < today) {
            return true
        }
        if (date == today && slotHour < currentHour) {
            return true
        }
        return false
    }

    // Confirmed bookings that have not ended yet, soonest first.
    fun upcoming(bookings: List<BookingWithVenueName>, today: String, currentHour: Int): List<BookingWithVenueName> {
        val result = mutableListOf<BookingWithVenueName>()
        for (item in bookings) {
            val confirmed = item.booking.status == BookingStatus.CONFIRMED
            val passed = hasPassed(item.booking.date, item.booking.slotHour, today, currentHour)
            if (confirmed && !passed) {
                result.add(item)
            }
        }
        return soonestFirst(result)
    }

    // Everything that is not upcoming: ended bookings plus any cancelled or completed ones, newest first.
    // MOVED ones are left out, the booking they were moved to is already in the list
    fun past(bookings: List<BookingWithVenueName>, today: String, currentHour: Int): List<BookingWithVenueName> {
        val result = mutableListOf<BookingWithVenueName>()
        for (item in bookings) {
            val confirmed = item.booking.status == BookingStatus.CONFIRMED
            val passed = hasPassed(item.booking.date, item.booking.slotHour, today, currentHour)
            val moved = item.booking.status == BookingStatus.MOVED
            if ((!confirmed || passed) && !moved) {
                result.add(item)
            }
        }
        return soonestFirst(result).reversed()
    }

    // Sorts by date, then by hour within the same date. Done here so the lists do not rely on the query's order.
    private fun soonestFirst(bookings: List<BookingWithVenueName>): List<BookingWithVenueName> {
        return bookings.sortedWith(compareBy({ it.booking.date }, { it.booking.slotHour }))
    }

    // The venue of the users latest booking, for the map's Open Recent button. null if they have none so the button hides
    // latest means the latest date, and on the same date the latest hour, same year first text trick as slotHasStarted
    // MOVED ones are skipped because thats just the old time of a booking that still exists under its new time
    // no createdAt field on Booking so we go by the date of the game not when it was made (Seamus 22 Nov, no entity changes)
    // Quick Book on Tue 24 will use this same "latest booking" idea
    fun mostRecentVenueId(bookings: List<Booking>): String? {
        var latest: Booking? = null // nullable, stays null if theres no booking that counts
        for (booking in bookings) {
            if (booking.status == BookingStatus.MOVED) {
                continue // same as continue in java, skips to the next booking
            }
            // copy latest into a local val so kotlin can smart cast it, a var could change between the check and the use
            val current = latest
            if (current == null || isLater(booking, current)) {
                latest = booking
            }
        }
        // ?. safe call so this gives back null instead of crashing when nothing was found
        return latest?.venueId
    }

    // True if booking a is later than booking b. A later date wins, on the same date the later hour wins.
    // > on two Strings compares them as text, works for dates because they are year first "2026-12-03"
    private fun isLater(a: Booking, b: Booking): Boolean {
        if (a.date > b.date) {
            return true
        }
        if (a.date == b.date && a.slotHour > b.slotHour) {
            return true
        }
        return false
    }
}
