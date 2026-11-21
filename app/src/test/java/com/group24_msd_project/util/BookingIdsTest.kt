package com.group24_msd_project.util

import org.junit.Assert.assertEquals
import org.junit.Test

// One test because bookingDocId has one rule, venue then date then hour joined with _
class BookingIdsTest {

    @Test
    fun bookingDocId_joinsVenueDateAndHourWithUnderscores() {
        // has to match the id the firestore rules check for, or the create is refused
        assertEquals(
            "stoneybatter-astro_2026-12-03_19",
            BookingIds.bookingDocId(venueId = "stoneybatter-astro", date = "2026-12-03", slotHour = 19)
        )
    }
}
