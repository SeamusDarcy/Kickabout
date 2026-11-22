package com.group24_msd_project.util

import com.group24_msd_project.data.Booking
import com.group24_msd_project.data.BookingStatus
import com.group24_msd_project.data.Slot
import com.group24_msd_project.data.Venue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

// Tests for the free slot rule.
class SlotCalculatorTest {

    // A venue open 9:00 to 22:00, so it has 13 slots: 9, 10 ... 21
    private val venue = Venue(id = "test-venue", openingHour = 9, closingHour = 22)

    // Pretend it is 14 November 2026 at 15:30. Most tests look at tomorrow, so no hour has started yet.
    private val today = "2026-11-14"
    private val currentHour = 15
    private val tomorrow = "2026-11-15"

    @Test
    fun noBookings_everyHourIsFree() {
        val slots = SlotCalculator.buildSlots(venue, tomorrow, emptyList(), today, currentHour)
        assertEquals(13, slots.size)
        for (slot in slots) {
            assertTrue("Hour ${slot.hour} should be free", slot.free)
        }
    }

    @Test
    fun slotsRunFromOpeningToTheHourBeforeClosing() {
        val slots = SlotCalculator.buildSlots(venue, tomorrow, emptyList(), today, currentHour)
        assertEquals(9, slots[0].hour)
        assertEquals(21, slots.last().hour)
    }

    @Test
    fun confirmedBooking_takesOnlyItsHour() {
        val booking = Booking(venueId = "test-venue", slotHour = 19, status = BookingStatus.CONFIRMED)
        val slots = SlotCalculator.buildSlots(venue, tomorrow, listOf(booking), today, currentHour)

        // Hour 19 is the 11th slot, at position 10, because the list starts at hour 9
        assertFalse(slots[10].free)
        assertTrue(slots[9].free)   // 18:00 is still free
        assertTrue(slots[11].free)  // 20:00 is still free
    }

    @Test
    fun cancelledBooking_leavesHourFree() {
        val booking = Booking(venueId = "test-venue", slotHour = 19, status = BookingStatus.CANCELLED)
        val slots = SlotCalculator.buildSlots(venue, tomorrow, listOf(booking), today, currentHour)
        assertTrue(slots[10].free)
    }

    @Test
    fun venueWithNoOpenHours_hasNoSlots() {
        val closedVenue = Venue(id = "closed", openingHour = 10, closingHour = 10)
        val slots = SlotCalculator.buildSlots(closedVenue, tomorrow, emptyList(), today, currentHour)
        assertEquals(0, slots.size)
    }

    @Test
    fun today_hoursAlreadyStartedAreNotFree() {
        val slots = SlotCalculator.buildSlots(venue, today, emptyList(), today, currentHour)

        // 9:00 to 15:00 have started (positions 0 to 6). 16:00 onwards is still free.
        for (slot in slots) {
            if (slot.hour <= currentHour) {
                assertFalse("Hour ${slot.hour} has started", slot.free)
            } else {
                assertTrue("Hour ${slot.hour} should be free", slot.free)
            }
        }
    }

    @Test
    fun earlierDate_noHourIsFree() {
        val slots = SlotCalculator.buildSlots(venue, "2026-11-13", emptyList(), today, currentHour)
        for (slot in slots) {
            assertFalse("Hour ${slot.hour} is in the past", slot.free)
        }
    }

    // withoutStarted, "now" is 15:30 on 2026-11-15

    @Test
    fun withoutStarted_today_dropsStartedHoursKeepsTakenOnes() {
        val slots = listOf(
            Slot(hour = 14, free = false), // started
            Slot(hour = 15, free = false), // started, it's 15:30
            Slot(hour = 16, free = false), // taken but not started
            Slot(hour = 17, free = true)
        )

        val result = SlotCalculator.withoutStarted(slots, "2026-11-15", "2026-11-15", 15)

        assertEquals(listOf(16, 17), result.map { it.hour })
        assertEquals(false, result[0].free)
    }

    @Test
    fun withoutStarted_futureDay_keepsEverything() {
        val slots = listOf(Slot(hour = 9, free = true), Slot(hour = 10, free = false))

        val result = SlotCalculator.withoutStarted(slots, "2026-11-16", "2026-11-15", 15)

        assertEquals(slots, result)
    }
}
