package com.group24_msd_project.util

import com.group24_msd_project.data.Booking
import com.group24_msd_project.data.BookingStatus
import com.group24_msd_project.data.BookingWithVenueName
import com.group24_msd_project.data.Venue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

// Tests for venue names and the Upcoming and Past rules on My Bookings.
class BookingListsTest {

    // Pretend it is 15 November 2026 at 15:30, so the current hour is 15
    private val today = "2026-11-15"
    private val currentHour = 15

    // Builds a short test card. Only the fields the rules look at are set.
    private fun card(
        id: String,
        date: String,
        slotHour: Int,
        status: BookingStatus = BookingStatus.CONFIRMED
    ): BookingWithVenueName {
        val booking = Booking(id = id, date = date, slotHour = slotHour, status = status)
        return BookingWithVenueName(booking = booking, venueName = "Test Venue")
    }

    // addVenueNames

    @Test
    fun addVenueNames_matchesEachBookingToItsVenue() {
        val venues = listOf(
            Venue(id = "venue-a", name = "Astro A"),
            Venue(id = "venue-b", name = "Court B")
        )
        val bookings = listOf(
            Booking(id = "1", venueId = "venue-b"),
            Booking(id = "2", venueId = "venue-a")
        )

        val result = BookingLists.addVenueNames(bookings, venues)

        assertEquals(2, result.size)
        assertEquals("Court B", result[0].venueName)
        assertEquals("Astro A", result[1].venueName)
    }

    @Test
    fun addVenueNames_missingVenue_usesVenueId() {
        val bookings = listOf(Booking(id = "1", venueId = "venue-gone"))

        val result = BookingLists.addVenueNames(bookings, emptyList())

        assertEquals("venue-gone", result[0].venueName)
    }

    @Test
    fun addVenueNames_noBookings_givesEmptyList() {
        val venues = listOf(Venue(id = "venue-a", name = "Astro A"))
        assertTrue(BookingLists.addVenueNames(emptyList(), venues).isEmpty())
    }

    // hasPassed

    @Test
    fun earlierDate_hasPassed() {
        assertTrue(BookingLists.hasPassed("2026-11-14", 22, today, currentHour))
    }

    @Test
    fun laterDate_hasNotPassed() {
        assertFalse(BookingLists.hasPassed("2026-11-16", 9, today, currentHour))
    }

    @Test
    fun todayEarlierHour_hasPassed() {
        // The 14:00 slot ended at 15:00
        assertTrue(BookingLists.hasPassed(today, 14, today, currentHour))
    }

    @Test
    fun todayCurrentHour_hasNotPassed() {
        // At 15:30 the 15:00 game is still being played, so it has not passed.
        // This is where hasPassed differs from slotHasStarted.
        assertFalse(BookingLists.hasPassed(today, 15, today, currentHour))
    }

    // upcoming

    @Test
    fun upcoming_confirmedFutureBookings_soonestFirst() {
        val nextWeek = card("next-week", "2026-11-22", 10)
        val tomorrowEvening = card("tomorrow-evening", "2026-11-16", 19)
        val tomorrowMorning = card("tomorrow-morning", "2026-11-16", 9)

        val result = BookingLists.upcoming(listOf(nextWeek, tomorrowEvening, tomorrowMorning), today, currentHour)

        assertEquals(listOf(tomorrowMorning, tomorrowEvening, nextWeek), result)
    }

    @Test
    fun upcoming_leavesOutCancelledBooking() {
        val cancelled = card("cancelled", "2026-11-16", 19, BookingStatus.CANCELLED)
        assertTrue(BookingLists.upcoming(listOf(cancelled), today, currentHour).isEmpty())
    }

    @Test
    fun upcoming_leavesOutBookingThatHasEnded() {
        val ended = card("ended", today, 14)
        assertTrue(BookingLists.upcoming(listOf(ended), today, currentHour).isEmpty())
    }

    @Test
    fun upcoming_keepsGameInProgress() {
        val inProgress = card("in-progress", today, 15)
        assertEquals(listOf(inProgress), BookingLists.upcoming(listOf(inProgress), today, currentHour))
    }

    // past

    @Test
    fun past_endedAndCancelledBookings_newestFirst() {
        val lastWeek = card("last-week", "2026-11-08", 18)
        val earlierToday = card("earlier-today", today, 12)
        val cancelledFuture = card("cancelled-future", "2026-11-20", 10, BookingStatus.CANCELLED)

        val result = BookingLists.past(listOf(lastWeek, earlierToday, cancelledFuture), today, currentHour)

        assertEquals(listOf(cancelledFuture, earlierToday, lastWeek), result)
    }

    @Test
    fun past_leavesOutConfirmedFutureBooking() {
        val tomorrow = card("tomorrow", "2026-11-16", 19)
        assertTrue(BookingLists.past(listOf(tomorrow), today, currentHour).isEmpty())
    }

    // both lists together

    @Test
    fun everyBookingLandsInExactlyOneList() {
        val all = listOf(
            card("ended", "2026-11-14", 10),
            card("in-progress", today, 15),
            card("tomorrow", "2026-11-16", 19),
            card("cancelled", "2026-11-16", 20, BookingStatus.CANCELLED),
            card("completed", "2026-11-10", 18, BookingStatus.COMPLETED)
        )

        val upcoming = BookingLists.upcoming(all, today, currentHour)
        val past = BookingLists.past(all, today, currentHour)

        assertEquals(2, upcoming.size)
        assertEquals(3, past.size)
        for (item in upcoming) {
            assertFalse(past.contains(item))
        }
    }

    @Test
    fun past_leavesOutMovedBookings() {
        val moved = card("moved", "2026-11-20", 10, BookingStatus.MOVED)

        assertTrue(BookingLists.past(listOf(moved), today, currentHour).isEmpty())
        assertTrue(BookingLists.upcoming(listOf(moved), today, currentHour).isEmpty())
    }

    // canCancel, "now" is 15:30 on today

    @Test
    fun canCancel_hostBeforeStart_isTrue() {
        val booking = Booking(hostId = "me", date = today, slotHour = 16)

        assertTrue(BookingLists.canCancel(booking, "me", today, currentHour))
    }

    @Test
    fun canCancel_notTheHost_isFalse() {
        val booking = Booking(hostId = "friend", date = "2026-11-20", slotHour = 19)

        assertFalse(BookingLists.canCancel(booking, "me", today, currentHour))
    }

    @Test
    fun canCancel_gameInProgress_isFalse() {
        val booking = Booking(hostId = "me", date = today, slotHour = 15)

        assertFalse(BookingLists.canCancel(booking, "me", today, currentHour))
    }

    @Test
    fun canCancel_alreadyCancelled_isFalse() {
        val booking = Booking(hostId = "me", date = "2026-11-20", slotHour = 19, status = BookingStatus.CANCELLED)

        assertFalse(BookingLists.canCancel(booking, "me", today, currentHour))
    }

    @Test
    fun canCancel_notSignedIn_isFalse() {
        val booking = Booking(hostId = "me", date = "2026-11-20", slotHour = 19)

        assertFalse(BookingLists.canCancel(booking, null, today, currentHour))
    }

    // canEdit

    @Test
    fun canEdit_hostAloneBeforeStart_isTrue() {
        val booking = Booking(hostId = "me", date = "2026-11-20", slotHour = 19, playerIds = listOf("me"))

        assertTrue(BookingLists.canEdit(booking, "me", today, currentHour))
    }

    @Test
    fun canEdit_someoneJoined_isFalse() {
        val booking = Booking(
            hostId = "me", date = "2026-11-20", slotHour = 19,
            openGame = true, playerIds = listOf("me", "friend")
        )

        assertFalse(BookingLists.canEdit(booking, "me", today, currentHour))
    }

    @Test
    fun canEdit_notTheHost_isFalse() {
        val booking = Booking(hostId = "friend", date = "2026-11-20", slotHour = 19, playerIds = listOf("friend"))

        assertFalse(BookingLists.canEdit(booking, "me", today, currentHour))
    }

    // forUser

    @Test
    fun forUser_keepsHostedAndJoinedGames_leavesOutOthers() {
        val hosted = Booking(id = "1", hostId = "me", playerIds = listOf("me"))
        val joined = Booking(id = "2", hostId = "friend", playerIds = listOf("friend", "me"))
        val someoneElses = Booking(id = "3", hostId = "friend", playerIds = listOf("friend"))

        val result = BookingLists.forUser(listOf(hosted, joined, someoneElses), "me")

        assertEquals(listOf(hosted, joined), result)
    }

    @Test
    fun forUser_notSignedIn_givesEmptyList() {
        val booking = Booking(id = "1", hostId = "me", playerIds = listOf("me"))

        assertEquals(emptyList<Booking>(), BookingLists.forUser(listOf(booking), null))
    }

    // mostRecentVenueId

    @Test
    fun mostRecent_laterDateWins_evenWithEarlierHour() {
        val earlier = Booking(id = "1", venueId = "a", date = "2026-11-16", slotHour = 19)
        val later = Booking(id = "2", venueId = "b", date = "2026-11-18", slotHour = 10)

        assertEquals("b", BookingLists.mostRecentVenueId(listOf(later, earlier)))
    }

    @Test
    fun mostRecent_sameDate_laterHourWins() {
        val morning = Booking(id = "1", venueId = "a", date = "2026-11-18", slotHour = 10)
        val evening = Booking(id = "2", venueId = "b", date = "2026-11-18", slotHour = 19)

        assertEquals("b", BookingLists.mostRecentVenueId(listOf(morning, evening)))
    }

    @Test
    fun mostRecent_skipsMoved() {
        val moved = Booking(id = "1", venueId = "old", date = "2026-12-20", status = BookingStatus.MOVED)
        val current = Booking(id = "2", venueId = "new", date = "2026-11-18")

        assertEquals("new", BookingLists.mostRecentVenueId(listOf(moved, current)))
    }

    @Test
    fun mostRecent_noBookings_isNull() {
        assertEquals(null, BookingLists.mostRecentVenueId(emptyList()))
    }
}
