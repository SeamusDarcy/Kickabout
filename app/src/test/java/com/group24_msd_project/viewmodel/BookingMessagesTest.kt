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
}
