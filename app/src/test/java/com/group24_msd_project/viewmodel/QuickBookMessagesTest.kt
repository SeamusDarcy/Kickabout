package com.group24_msd_project.viewmodel

import com.group24_msd_project.R
import com.group24_msd_project.data.QuickBookReason
import org.junit.Assert.assertEquals
import org.junit.Test

// Test for quickBookReasonText, same shape as BookingMessagesTest.
// One test because both reasons go through the same when, it just checks each one gets its own line and they arent swapped
class QuickBookMessagesTest {

    @Test
    fun eachReason_givesItsOwnLine() {
        assertEquals(R.string.quick_book_reason_last, quickBookReasonText(QuickBookReason.SAME_AS_LAST))
        assertEquals(R.string.quick_book_reason_nearest, quickBookReasonText(QuickBookReason.NEAREST_FREE))
    }
}
