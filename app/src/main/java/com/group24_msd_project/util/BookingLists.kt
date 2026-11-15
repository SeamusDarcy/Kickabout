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
    fun past(bookings: List<BookingWithVenueName>, today: String, currentHour: Int): List<BookingWithVenueName> {
        val result = mutableListOf<BookingWithVenueName>()
        for (item in bookings) {
            val confirmed = item.booking.status == BookingStatus.CONFIRMED
            val passed = hasPassed(item.booking.date, item.booking.slotHour, today, currentHour)
            if (!confirmed || passed) {
                result.add(item)
            }
        }
        return soonestFirst(result).reversed()
    }

    // Sorts by date, then by hour within the same date. Done here so the lists do not rely on the query's order.
    private fun soonestFirst(bookings: List<BookingWithVenueName>): List<BookingWithVenueName> {
        return bookings.sortedWith(compareBy({ it.booking.date }, { it.booking.slotHour }))
    }
}
