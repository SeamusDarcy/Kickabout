package com.group24_msd_project.util

import com.group24_msd_project.data.Booking
import com.group24_msd_project.data.QuickBookSuggestion
import com.group24_msd_project.data.Venue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

// Tests for Quick Book, one per rule and boundary like the other test files.
// Every test uses the same fixed "now", Tuesday 24 Nov 2026 at 14:00, so the answer never depends on when the tests run.
// currentHour 14 means the 14:00 slot has already started (slotHasStarted uses <=), so the first free hour today is 15.
class QuickBookTest {

    private val today = "2026-11-24"
    private val currentHour = 14

    // Two venues both open 9 to 22 so the last slot is 21:00 to 22:00.
    // pitchA is in the city centre and only does football.
    // courtB is further south and does basketball and football, the user stands right on it in the nearest tests.
    private val pitchA = Venue(
        id = "pitchA",
        name = "Pitch A",
        sports = listOf("football"),
        indoor = false,
        latitude = 53.3498,
        longitude = -6.2603,
        openingHour = 9,
        closingHour = 22
    )
    private val courtB = Venue(
        id = "courtB",
        name = "Court B",
        sports = listOf("basketball", "football"),
        indoor = true,
        latitude = 53.3000,
        longitude = -6.2000,
        openingHour = 9,
        closingHour = 22
    )

    // Small helper so each test only says what is different about its booking, the rest are defaults
    // named arguments with defaults again, so booking(venueId = "pitchA", date = today, hour = 15) is enough
    private fun booking(
        venueId: String,
        date: String,
        hour: Int,
        sport: String = "football",
        hostId: String = "me"
    ): Booking {
        return Booking(
            id = "${venueId}_${date}_${hour}", // same id shape as bookingDocId so its realistic
            venueId = venueId,
            hostId = hostId,
            sport = sport,
            date = date,
            slotHour = hour,
            playerIds = listOf(hostId)
        )
    }

    // 3.1 the normal case. Last booking was Friday 20 Nov at 19, so a week on is Friday 27 Nov at 19, same venue and sport
    @Test
    fun lastBooking_movesAWeekOn() {
        val last = booking(venueId = "pitchA", date = "2026-11-20", hour = 19)

        val result = QuickBook.fromLastBooking(
            latest = last,
            venues = listOf(pitchA),
            allBookings = listOf(last),
            today = today,
            currentHour = currentHour
        )

        val expected = QuickBookSuggestion(
            venueId = "pitchA",
            venueName = "Pitch A",
            date = "2026-11-27",
            slotHour = 19,
            sport = "football"
        )
        assertEquals(expected, result)
    }

    // 3.2 an old booking from Friday 30 Oct needs four week jumps (6, 13, 20, 27 Nov) to land on the first Friday after today
    @Test
    fun oldBooking_jumpsWholeWeeksPastToday() {
        val old = booking(venueId = "pitchA", date = "2026-10-30", hour = 19)

        val result = QuickBook.fromLastBooking(
            latest = old,
            venues = listOf(pitchA),
            allBookings = listOf(old),
            today = today,
            currentHour = currentHour
        )

        // ?. because result is QuickBookSuggestion? and the test would just fail on null anyway
        assertEquals("2026-11-27", result?.date)
    }

    // 3.2 the boundary, a booking dated today is not "after today" so it goes to next Tuesday, across the month end too
    @Test
    fun bookingToday_goesToNextWeek() {
        val todays = booking(venueId = "pitchA", date = today, hour = 19)

        val result = QuickBook.fromLastBooking(
            latest = todays,
            venues = listOf(pitchA),
            allBookings = listOf(todays),
            today = today,
            currentHour = currentHour
        )

        assertEquals("2026-12-01", result?.date)
    }

    // 3.3 someone else already has 19:00 on the 27th, so the suggestion moves to 20:00 the same day
    @Test
    fun sameHourTaken_givesNextHour() {
        val last = booking(venueId = "pitchA", date = "2026-11-20", hour = 19)
        val taken = booking(venueId = "pitchA", date = "2026-11-27", hour = 19, hostId = "someoneElse")

        val result = QuickBook.fromLastBooking(
            latest = last,
            venues = listOf(pitchA),
            allBookings = listOf(last, taken),
            today = today,
            currentHour = currentHour
        )

        assertEquals(20, result?.slotHour)
    }

    // 3.4 19, 20 and 21 all taken on the 27th, so fromLastBooking gives null and suggest falls back to
    // the nearest free slot, which is pitchA today at 15 (14 already started). Goes through suggest because thats where the fallback is
    @Test
    fun everyLaterHourTaken_fallsBackToNearestFree() {
        val last = booking(venueId = "pitchA", date = "2026-11-20", hour = 19)
        val allBookings = mutableListOf(last)
        for (hour in 19 until 22) { // until leaves out 22, so 19, 20 and 21
            allBookings.add(booking(venueId = "pitchA", date = "2026-11-27", hour = hour, hostId = "someoneElse"))
        }

        val result = QuickBook.suggest(
            myBookings = listOf(last),
            allBookings = allBookings,
            venues = listOf(pitchA),
            sports = null, // no sport filter on
            indoor = null,
            latitude = null, // position unknown so venues stay in the order given
            longitude = null,
            today = today,
            currentHour = currentHour
        )

        val expected = QuickBookSuggestion(
            venueId = "pitchA",
            venueName = "Pitch A",
            date = today,
            slotHour = 15,
            sport = "football"
        )
        assertEquals(expected, result)
    }

    // 3.5 no history. The user stands on courtB and ticked football, both venues do football but courtB is nearer.
    // pitchA is first in the list on purpose so the test proves the distance sort moved courtB up.
    // sport is football and not basketball even though basketball is courtBs first sport, because only football is ticked.
    // 14 has started so the hour is 15
    @Test
    fun noHistory_givesNearestVenueWithTickedSport() {
        val result = QuickBook.nearestFreeSlot(
            venues = listOf(pitchA, courtB),
            allBookings = emptyList(),
            sports = setOf("football"),
            indoor = null,
            latitude = courtB.latitude,
            longitude = courtB.longitude,
            today = today,
            currentHour = currentHour
        )

        val expected = QuickBookSuggestion(
            venueId = "courtB",
            venueName = "Court B",
            date = today,
            slotHour = 15,
            sport = "football"
        )
        assertEquals(expected, result)
    }

    // 3.6 same as above but courtB is booked from 15 to 21 today so it has nothing left, the next nearest is pitchA
    @Test
    fun nearestVenueFull_movesToNextVenue() {
        val courtBFull = mutableListOf<Booking>()
        for (hour in 15 until 22) {
            courtBFull.add(booking(venueId = "courtB", date = today, hour = hour, hostId = "someoneElse"))
        }

        val result = QuickBook.nearestFreeSlot(
            venues = listOf(pitchA, courtB),
            allBookings = courtBFull,
            sports = setOf("football"),
            indoor = null,
            latitude = courtB.latitude,
            longitude = courtB.longitude,
            today = today,
            currentHour = currentHour
        )

        assertEquals("pitchA", result?.venueId)
        assertEquals(15, result?.slotHour)
    }

    // 3.7 no history and its 21:00, the last slot of the day has started at both venues, so there is no card at all
    @Test
    fun nothingFreeAnywhere_givesNull() {
        val result = QuickBook.suggest(
            myBookings = emptyList(),
            allBookings = emptyList(),
            venues = listOf(pitchA, courtB),
            sports = null,
            indoor = null,
            latitude = null,
            longitude = null,
            today = today,
            currentHour = 21
        )

        assertNull(result)
    }

    // 3.8 the last booking was football but only basketball is ticked, so it is skipped
    // and the nearest venue with basketball today is suggested instead
    @Test
    fun lastBookingSportUnticked_fallsBackToNearestFree() {
        val last = booking(venueId = "pitchA", date = "2026-11-20", hour = 19)

        val result = QuickBook.suggest(
            myBookings = listOf(last),
            allBookings = listOf(last),
            venues = listOf(pitchA, courtB),
            sports = setOf("basketball"),
            indoor = null,
            latitude = null,
            longitude = null,
            today = today,
            currentHour = currentHour
        )

        val expected = QuickBookSuggestion(
            venueId = "courtB",
            venueName = "Court B",
            date = today,
            slotHour = 15,
            sport = "basketball"
        )
        assertEquals(expected, result)
    }

    // 3.9 the last booking was at outdoor pitchA but indoor only is chosen, so it is skipped for indoor courtB
    @Test
    fun lastBookingVenueFilteredOut_fallsBackToNearestFree() {
        val last = booking(venueId = "pitchA", date = "2026-11-20", hour = 19)

        val result = QuickBook.suggest(
            myBookings = listOf(last),
            allBookings = listOf(last),
            venues = listOf(pitchA, courtB),
            sports = null,
            indoor = true,
            latitude = null,
            longitude = null,
            today = today,
            currentHour = currentHour
        )

        assertEquals("courtB", result?.venueId)
        assertEquals(today, result?.date)
    }

    // 3.10 every sport unticked is an empty set, so even with a last booking there is nothing to suggest
    @Test
    fun noSportsTicked_givesNull_evenWithLastBooking() {
        val last = booking(venueId = "pitchA", date = "2026-11-20", hour = 19)

        val result = QuickBook.suggest(
            myBookings = listOf(last),
            allBookings = listOf(last),
            venues = listOf(pitchA, courtB),
            sports = emptySet(),
            indoor = null,
            latitude = null,
            longitude = null,
            today = today,
            currentHour = currentHour
        )

        assertNull(result)
    }

    // 3.11 the user stands on courtB and the limit is 1 km. pitchA is about 7 km away, so the last booking there is skipped
    // and courtB, 0 m away, is suggested today instead
    @Test
    fun lastBookingVenueTooFar_fallsBackToNearestFree() {
        val last = booking(venueId = "pitchA", date = "2026-11-20", hour = 19)

        val result = QuickBook.suggest(
            myBookings = listOf(last),
            allBookings = listOf(last),
            venues = listOf(pitchA, courtB),
            sports = null,
            indoor = null,
            latitude = courtB.latitude,
            longitude = courtB.longitude,
            today = today,
            currentHour = currentHour,
            maxMetres = 1000.0
        )

        assertEquals("courtB", result?.venueId)
        assertEquals(today, result?.date)
    }

    // 3.12 no history, the user is on courtB but it is full, and pitchA is outside the 1 km limit, so nothing is suggested
    @Test
    fun onlyFreeVenueTooFar_givesNull() {
        val courtBFull = mutableListOf<Booking>()
        for (hour in 15 until 22) {
            courtBFull.add(booking(venueId = "courtB", date = today, hour = hour, hostId = "someoneElse"))
        }

        val result = QuickBook.suggest(
            myBookings = emptyList(),
            allBookings = courtBFull,
            venues = listOf(pitchA, courtB),
            sports = null,
            indoor = null,
            latitude = courtB.latitude,
            longitude = courtB.longitude,
            today = today,
            currentHour = currentHour,
            maxMetres = 1000.0
        )

        assertNull(result)
    }

    // 3.13 position not known, so there is no distance to check and the limit is ignored, same as the map
    @Test
    fun noPosition_ignoresDistanceLimit() {
        val last = booking(venueId = "pitchA", date = "2026-11-20", hour = 19)

        val result = QuickBook.suggest(
            myBookings = listOf(last),
            allBookings = listOf(last),
            venues = listOf(pitchA, courtB),
            sports = null,
            indoor = null,
            latitude = null,
            longitude = null,
            today = today,
            currentHour = currentHour,
            maxMetres = 1000.0
        )

        assertEquals("pitchA", result?.venueId)
        assertEquals("2026-11-27", result?.date)
    }
}
