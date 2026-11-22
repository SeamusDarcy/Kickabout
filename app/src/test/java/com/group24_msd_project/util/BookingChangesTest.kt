package com.group24_msd_project.util

import com.group24_msd_project.data.Booking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

// Tests for changing a booking from My Bookings.
class BookingChangesTest {

    private val privateGame = Booking(
        id = "astro_2026-12-03_19",
        venueId = "astro",
        hostId = "me",
        sport = "Football",
        date = "2026-12-03",
        slotHour = 19,
        playerIds = listOf("me")
    )

    private val openGame = privateGame.copy(openGame = true, totalSpots = 6, filledSpots = 1)

    // hasChanges

    @Test
    fun hasChanges_sameEverything_isFalse() {
        assertFalse(BookingChanges.hasChanges(privateGame, "2026-12-03", 19, false))
    }

    @Test
    fun hasChanges_newTime_isTrue() {
        assertTrue(BookingChanges.hasChanges(privateGame, "2026-12-03", 20, false))
    }

    @Test
    fun hasChanges_newDate_isTrue() {
        assertTrue(BookingChanges.hasChanges(privateGame, "2026-12-04", 19, false))
    }

    @Test
    fun hasChanges_privateMadeOpen_isTrue() {
        assertTrue(BookingChanges.hasChanges(privateGame, "2026-12-03", 19, true))
    }

    @Test
    fun hasChanges_openGameSwitchOn_isFalse() {
        assertFalse(BookingChanges.hasChanges(openGame, "2026-12-03", 19, true))
    }

    // changedBooking

    @Test
    fun changedBooking_newTime_getsNewIdAndKeepsTheRest() {
        val result = BookingChanges.changedBooking(privateGame, "2026-12-04", 20, false, 0)

        assertEquals("astro_2026-12-04_20", result.id)
        assertEquals("2026-12-04", result.date)
        assertEquals(20, result.slotHour)
        assertEquals("Football", result.sport)
        assertEquals("me", result.hostId)
        assertFalse(result.openGame)
    }

    @Test
    fun changedBooking_privateMadeOpen_takesPickedSpotsAndHostFillsOne() {
        val result = BookingChanges.changedBooking(privateGame, "2026-12-03", 19, true, 8)

        assertEquals(privateGame.id, result.id)
        assertTrue(result.openGame)
        assertEquals(8, result.totalSpots)
        assertEquals(1, result.filledSpots)
    }

    @Test
    fun changedBooking_openGame_neverGoesPrivate() {
        val result = BookingChanges.changedBooking(openGame, "2026-12-04", 19, false, 0)

        assertTrue(result.openGame)
        assertEquals(6, result.totalSpots)
        assertEquals(1, result.filledSpots)
    }
}
