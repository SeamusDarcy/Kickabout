package com.group24_msd_project.util

import com.group24_msd_project.data.Booking
import com.group24_msd_project.data.QuickBookSuggestion
import com.group24_msd_project.data.Venue

// Works out the one slot Quick Book suggests on the map.
// Kotlin with no Room or Android, so it can be unit tested on its own, same as SlotCalculator.
// object is a singleton so there is no QuickBook() to create, just QuickBook.suggest(...) later, like Math.max in Java.
// suggest at the bottom is the one function the ViewModel calls, the others are its two ways of finding a slot.
object QuickBook {

    // The first free hour at one venue on one date that is fromHour or later, or null if there isnt one.
    // Int? means it can be null, like Integer in Java. null here means the day is full or already over.
    // allBookings is every booking in the app, so first it keeps only this venue and this date,
    // because buildSlots expects just that venue's bookings for that date (see its comment).
    // today and currentHour are passed in so tests can pick any "now", same as buildSlots.
    private fun firstFreeHour(
        venue: Venue,
        date: String,
        allBookings: List<Booking>,
        fromHour: Int,
        today: String,
        currentHour: Int
    ): Int? {
        // Plain loop to keep the matching bookings, same style as the other util files
        val bookingsForDay = mutableListOf<Booking>()
        for (booking in allBookings) {
            if (booking.venueId == venue.id && booking.date == date) {
                bookingsForDay.add(booking)
            }
        }

        // buildSlots gives one Slot per hour and already marks taken and started hours as not free
        val slots = SlotCalculator.buildSlots(
            venue = venue,
            date = date,
            bookings = bookingsForDay,
            today = today,
            currentHour = currentHour
        )

        // Slots are in hour order, so the first one that matches is the earliest.
        // return inside a for loop leaves the whole function straight away, like Java
        for (slot in slots) {
            if (slot.free && slot.hour >= fromHour) {
                return slot.hour
            }
        }
        return null // nothing free from fromHour on
    }

    // Suggestion one: the users latest booking, moved a week on so it lands after today, same venue and sport.
    // latest comes from BookingLists.latestBooking, it can be null if the user has no bookings so this takes a Booking? too.
    // Gives back QuickBookSuggestion? so null means no suggestion this way, and suggest will try the next way.
    // sports and indoor are the map filters, same as nearestFreeSlot, so the last booking is skipped when the map hides it.
    // maxMetres is the distance slider in metres, only checked when latitude and longitude are known, same as the map.
    // They all default to null (filter off or position unknown) so a call that doesnt care about filters can leave them out.
    fun fromLastBooking(
        latest: Booking?,
        venues: List<Venue>,
        allBookings: List<Booking>,
        today: String,
        currentHour: Int,
        sports: Set<String>? = null,
        indoor: Boolean? = null,
        latitude: Double? = null,
        longitude: Double? = null,
        maxMetres: Double? = null
    ): QuickBookSuggestion? {
        // Smart cast again, after this line latest is a plain Booking and not Booking? so no ?. needed below
        if (latest == null) {
            return null
        }

        // The booked sport has to be ticked. An empty set means every sport is unticked so nothing passes
        if (sports != null && latest.sport !in sports) {
            return null
        }

        // Only look in the venues the indoor filter keeps, so an outdoor venue is skipped when indoor only is chosen.
        // The sport was checked above so null for sport here, same as nearestFreeSlot
        val allowedVenues = VenueRanking.filterVenues(venues, null, indoor)

        // Find the venue the booking was at. It could have been removed from the seed list, or filtered out, so it can be null
        var venue: Venue? = null
        for (candidate in allowedVenues) {
            if (candidate.id == latest.venueId) {
                venue = candidate
            }
        }
        if (venue == null) {
            return null // venue is gone or filtered out so nothing to suggest
        }

        // Too far away for the distance slider. Skipped when the position is not known, the map keeps every venue then too
        if (latitude != null && longitude != null && maxMetres != null) {
            val distance = VenueRanking.distanceInMetres(latitude, longitude, venue.latitude, venue.longitude)
            if (distance > maxMetres) {
                return null
            }
        }

        // Keep adding a week until the date is after today. Dates are Strings like 2026-12-03 so > and <= compare them in date order
        // a booking from 3 weeks ago needs 3 jumps, one from tomorrow needs none
        var date = latest.date
        while (date <= today) {
            date = DateTimeHelper.weekLater(date)
        }

        // Same hour if its free, otherwise the next free hour that day
        val hour = firstFreeHour(
            venue = venue,
            date = date,
            allBookings = allBookings,
            fromHour = latest.slotHour,
            today = today,
            currentHour = currentHour
        )
        if (hour == null) {
            return null // nothing free from that hour on, that day
        }

        return QuickBookSuggestion(
            venueId = venue.id,
            venueName = venue.name,
            date = date,
            slotHour = hour,
            sport = latest.sport // a Booking stores its own sport so just copy it
        )
    }

    // Suggestion two, for a user with no history: the nearest venue that still has a free hour today.
    // sports and indoor are the same two map filters, null means that filter is off (same as MapFilters).
    // latitude and longitude are null when the position is not known, then the venues stay in the order they came in (name order).
    // maxMetres is the distance slider in metres, null means no limit. Like the map it only applies once the position is known
    fun nearestFreeSlot(
        venues: List<Venue>,
        allBookings: List<Booking>,
        sports: Set<String>?,
        indoor: Boolean?,
        latitude: Double?,
        longitude: Double?,
        today: String,
        currentHour: Int,
        maxMetres: Double? = null
    ): QuickBookSuggestion? {
        // Reuse the map filter rules, ticked sports first then indoor. null for sport here because filterBySports did it already
        val bySport = VenueFilters.filterBySports(venues, sports)
        val filtered = VenueRanking.filterVenues(bySport, null, indoor)

        // Nearest first when we know where the user is. rankVenues gives VenueWithDistance so a loop takes the venue back out.
        // With no position the list is left alone.
        val ordered = mutableListOf<Venue>()
        if (latitude != null && longitude != null) {
            // smart cast, inside this if both are plain Doubles and not Double?
            val ranked = VenueRanking.rankVenues(filtered, null, null, latitude, longitude)
            // then drop the ones past the distance slider, the same filterByDistance the map uses
            val closeEnough = VenueFilters.filterByDistance(ranked, maxMetres)
            for (item in closeEnough) {
                ordered.add(item.venue)
            }
        } else {
            ordered.addAll(filtered)
        }

        // First venue in that order with a free hour today wins. fromHour 0 because buildSlots already marks started hours as not free
        for (venue in ordered) {
            val hour = firstFreeHour(
                venue = venue,
                date = today,
                allBookings = allBookings,
                fromHour = 0,
                today = today,
                currentHour = currentHour
            )
            if (hour != null) {
                return QuickBookSuggestion(
                    venueId = venue.id,
                    venueName = venue.name,
                    date = today,
                    slotHour = hour,
                    sport = sportToSuggest(venue, sports)
                )
            }
        }
        return null // no venue has a free hour left today
    }

    // The venues first sport that is ticked, or its first sport if nothing is ticked (sports null).
    // A venue that got through filterBySports always has at least one ticked sport so the loop finds one,
    // the last line is only there so the function always gives something back.
    private fun sportToSuggest(venue: Venue, sports: Set<String>?): String {
        if (sports == null) {
            return venue.sports.firstOrNull() ?: "" // firstOrNull is null for an empty list instead of crashing, ?: gives "" then
        }
        for (sport in venue.sports) {
            if (sport in sports) {
                return sport
            }
        }
        return venue.sports.firstOrNull() ?: ""
    }

    // The one entry point the ViewModel calls. Tries the last booking a week on first, and if that gives nothing
    // (no history, venue gone or no free hour that day) it falls back to the nearest free slot today.
    // null at the end means nothing to suggest, so the map button shows a popup instead.
    // myBookings is only this users bookings (BookingLists.forUser), allBookings is everyones so taken hours are right.
    fun suggest(
        myBookings: List<Booking>,
        allBookings: List<Booking>,
        venues: List<Venue>,
        sports: Set<String>?,
        indoor: Boolean?,
        latitude: Double?,
        longitude: Double?,
        today: String,
        currentHour: Int,
        maxMetres: Double? = null // the distance slider in metres, null means no limit
    ): QuickBookSuggestion? {
        val latest = BookingLists.latestBooking(myBookings) // null when the user has never booked
        val fromLast = fromLastBooking(
            latest = latest,
            venues = venues,
            allBookings = allBookings,
            today = today,
            currentHour = currentHour,
            sports = sports,
            indoor = indoor,
            latitude = latitude,
            longitude = longitude,
            maxMetres = maxMetres
        )
        if (fromLast != null) {
            return fromLast
        }
        return nearestFreeSlot(
            venues = venues,
            allBookings = allBookings,
            sports = sports,
            indoor = indoor,
            latitude = latitude,
            longitude = longitude,
            today = today,
            currentHour = currentHour,
            maxMetres = maxMetres
        )
    }
}
