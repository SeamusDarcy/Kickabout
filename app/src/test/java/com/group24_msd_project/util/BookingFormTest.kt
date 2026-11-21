package com.group24_msd_project.util

import com.group24_msd_project.data.Slot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// Tests for the booking form rules, one test for each rule and its edge.
class BookingFormTest {

    // Slots at 18 and 20 are free, 19 is taken
    private val slots = listOf(Slot(18, true), Slot(19, false), Slot(20, true))

    @Test
    fun changeSpots_stopsAtTheLowestAndHighest() {
        // minus at 2 stays at 2, plus at 10 stays at 10
        assertEquals(BookingForm.MIN_SPOTS, BookingForm.changeSpots(BookingForm.MIN_SPOTS, -1))
        assertEquals(BookingForm.MAX_SPOTS, BookingForm.changeSpots(BookingForm.MAX_SPOTS, 1))
    }

    @Test
    fun changeSpots_movesByOneInTheMiddle() {
        assertEquals(5, BookingForm.changeSpots(4, 1))
    }

    @Test
    fun keepSelectionIfFree_keepsAFreeSlot() {
        assertEquals(20, BookingForm.keepSelectionIfFree(20, slots))
    }

    @Test
    fun keepSelectionIfFree_dropsATakenSlot() {
        assertNull(BookingForm.keepSelectionIfFree(19, slots))
    }

    @Test
    fun keepSelectionIfFree_nothingSelectedStaysNull() {
        assertNull(BookingForm.keepSelectionIfFree(null, slots))
    }

    @Test
    fun readyToBook_needsBothASlotAndASport() {
        assertTrue(BookingForm.readyToBook(19, "Tennis"))
        assertFalse(BookingForm.readyToBook(null, "Tennis"))
        assertFalse(BookingForm.readyToBook(19, null))
    }
}
