package com.group24_msd_project.util

import com.group24_msd_project.data.Booking
import com.group24_msd_project.data.BookingStatus
import com.group24_msd_project.data.Venue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

// Tests for the free slot rule.
class SlotCalculatorTest {

    // A venue open 9:00 to 22:00, so it has 13 slots: 9, 10 ... 21
    private val venue = Venue(id = "test-venue", openingHour = 9, closingHour = 22)

    @Test
    fun noBookings_everyHourIsFree() {
        val slots = SlotCalculator.buildSlots(venue, emptyList())
        assertEquals(13, slots.size)
        for (slot in slots) {
            assertTrue("Hour ${slot.hour} should be free", slot.free)
        }
    }

    @Test
    fun slotsRunFromOpeningToTheHourBeforeClosing() {
        val slots = SlotCalculator.buildSlots(venue, emptyList())
        assertEquals(9, slots[0].hour)
        assertEquals(21, slots.last().hour)
    }

    @Test
    fun confirmedBooking_takesOnlyItsHour() {
        val booking = Booking(venueId = "test-venue", slotHour = 19, status = BookingStatus.CONFIRMED)
        val slots = SlotCalculator.buildSlots(venue, listOf(booking))

        // Hour 19 is the 11th slot, at position 10, because the list starts at hour 9
        assertFalse(slots[10].free)
        assertTrue(slots[9].free)   // 18:00 is still free
        assertTrue(slots[11].free)  // 20:00 is still free
    }

    @Test
    fun cancelledBooking_leavesHourFree() {
        val booking = Booking(venueId = "test-venue", slotHour = 19, status = BookingStatus.CANCELLED)
        val slots = SlotCalculator.buildSlots(venue, listOf(booking))
        assertTrue(slots[10].free)
    }

    @Test
    fun venueWithNoOpenHours_hasNoSlots() {
        val closedVenue = Venue(id = "closed", openingHour = 10, closingHour = 10)
        val slots = SlotCalculator.buildSlots(closedVenue, emptyList())
        assertEquals(0, slots.size)
    }
}
