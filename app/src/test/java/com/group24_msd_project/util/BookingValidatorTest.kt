package com.group24_msd_project.util

import com.group24_msd_project.data.Booking
import com.group24_msd_project.data.BookingStatus
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

// Tests for the two double booking rules.
// Every booking here is imagined to be at the same date and hour, as the real query returns.
class BookingValidatorTest {

    // slotTaken

    @Test
    fun noBookings_slotIsFree() {
        assertFalse(BookingValidator.slotTaken("venue-a", emptyList()))
    }

    @Test
    fun confirmedBookingAtSameVenue_slotIsTaken() {
        val booking = Booking(venueId = "venue-a", status = BookingStatus.CONFIRMED)
        assertTrue(BookingValidator.slotTaken("venue-a", listOf(booking)))
    }

    @Test
    fun confirmedBookingAtOtherVenue_slotIsFree() {
        val booking = Booking(venueId = "venue-b", status = BookingStatus.CONFIRMED)
        assertFalse(BookingValidator.slotTaken("venue-a", listOf(booking)))
    }

    @Test
    fun cancelledBookingAtSameVenue_slotIsFree() {
        val booking = Booking(venueId = "venue-a", status = BookingStatus.CANCELLED)
        assertFalse(BookingValidator.slotTaken("venue-a", listOf(booking)))
    }

    // userAlreadyBooked

    @Test
    fun userHostsBookingElsewhere_alreadyBooked() {
        val booking = Booking(venueId = "venue-b", hostId = "user-1", playerIds = listOf("user-1"))
        assertTrue(BookingValidator.userAlreadyBooked("user-1", listOf(booking)))
    }

    @Test
    fun userIsPlayerInSomeoneElsesGame_alreadyBooked() {
        val booking = Booking(venueId = "venue-b", hostId = "user-2", playerIds = listOf("user-2", "user-1"))
        assertTrue(BookingValidator.userAlreadyBooked("user-1", listOf(booking)))
    }

    @Test
    fun onlyOtherUsersBookings_notAlreadyBooked() {
        val booking = Booking(venueId = "venue-b", hostId = "user-2", playerIds = listOf("user-2"))
        assertFalse(BookingValidator.userAlreadyBooked("user-1", listOf(booking)))
    }

    @Test
    fun userCancelledTheirBooking_notAlreadyBooked() {
        val booking = Booking(
            venueId = "venue-b",
            hostId = "user-1",
            playerIds = listOf("user-1"),
            status = BookingStatus.CANCELLED
        )
        assertFalse(BookingValidator.userAlreadyBooked("user-1", listOf(booking)))
    }
}
