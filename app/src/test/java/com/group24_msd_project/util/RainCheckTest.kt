package com.group24_msd_project.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

// Tests for the rain rule, one per rule and boundary.
class RainCheckTest {

    // 24 entries like Open-Meteo gives for one date, 10 percent all day except 19:00 which is 70
    private val hourly: List<Int?> = List(24) { hour -> if (hour == 19) 70 else 10 }

    // 59 is the last number that does not warn, 60 is the first that does
    @Test
    fun rainLikely_warnsAtSixtyButNotFiftyNine() {
        assertFalse(RainCheck.rainLikely(59))
        assertTrue(RainCheck.rainLikely(60))
    }

    // a gap in the forecast means we dont know, so no warning
    @Test
    fun rainLikely_nullIsNoWarning() {
        assertFalse(RainCheck.rainLikely(null))
    }

    // the list is read at the booked hour, so 19 warns and 18 does not
    @Test
    fun rainLikelyAtHour_readsTheBookedHour() {
        assertTrue(RainCheck.rainLikelyAtHour(hourly, 19))
        assertFalse(RainCheck.rainLikelyAtHour(hourly, 18))
    }

    // an empty list is what a failed call gives, an hour past the end is a short list, both mean no warning and no crash
    @Test
    fun rainLikelyAtHour_emptyOrShortListIsNoWarning() {
        assertFalse(RainCheck.rainLikelyAtHour(emptyList(), 19))
        assertFalse(RainCheck.rainLikelyAtHour(listOf(90), 5))
    }
}
