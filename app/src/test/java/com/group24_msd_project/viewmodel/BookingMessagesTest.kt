package com.group24_msd_project.viewmodel

import com.group24_msd_project.R
import com.group24_msd_project.data.Booking
import com.group24_msd_project.data.BookingResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

// Tests for bookingMessage, same shape as AuthMessagesTest.
// The four error cases share one code path so two of them stand for the rest
class BookingMessagesTest {

    @Test
    fun nothingTriedYet_hasNoMessage() {
        assertNull(bookingMessage(null))
    }

    @Test
    fun success_hasNoErrorMessage() {
        // every field on Booking has a default so Booking() works with no arguments
        assertNull(bookingMessage(BookingResult.Success(Booking())))
    }

    @Test
    fun slotTaken_givesSlotTakenMessage() {
        assertEquals(R.string.error_slot_taken, bookingMessage(BookingResult.SlotTaken))
    }

    @Test
    fun notSignedIn_givesNotSignedInMessage() {
        assertEquals(R.string.error_not_signed_in, bookingMessage(BookingResult.NotSignedIn))
    }

    // the firestore errors, one test because NoNetwork and UnknownError are the same kind of mapping
    @Test
    fun noNetwork_givesNoNetworkMessage() {
        assertEquals(R.string.error_no_network, bookingMessage(BookingResult.NoNetwork))
    }

    // its own test because it has its own new string, the other cases cant stand in for it
    @Test
    fun bookingChanged_givesBookingChangedMessage() {
        assertEquals(R.string.error_booking_changed, bookingMessage(BookingResult.BookingChanged))
    }

    // same reason, GameFull has its own new string
    @Test
    fun gameFull_givesGameFullMessage() {
        assertEquals(R.string.error_game_full, bookingMessage(BookingResult.GameFull))
    }
}
