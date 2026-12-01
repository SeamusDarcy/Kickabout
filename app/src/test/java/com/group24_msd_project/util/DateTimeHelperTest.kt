package com.group24_msd_project.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// Tests for the "has this slot already started" rule, plus the format of today's date.
class DateTimeHelperTest {

    // Pretend it is 14 November 2026 at 15:30, so the current hour is 15
    private val today = "2026-11-14"
    private val currentHour = 15

    @Test
    fun earlierDate_hasStarted() {
        assertTrue(DateTimeHelper.slotHasStarted("2026-11-13", 20, today, currentHour))
    }

    @Test
    fun laterDate_hasNotStarted() {
        assertFalse(DateTimeHelper.slotHasStarted("2026-11-15", 9, today, currentHour))
    }

    @Test
    fun todayEarlierHour_hasStarted() {
        assertTrue(DateTimeHelper.slotHasStarted(today, 14, today, currentHour))
    }

    @Test
    fun todayCurrentHour_hasStarted() {
        // At 15:30 the 15:00 slot is half over, so it cannot be booked
        assertTrue(DateTimeHelper.slotHasStarted(today, 15, today, currentHour))
    }

    @Test
    fun todayLaterHour_hasNotStarted() {
        assertFalse(DateTimeHelper.slotHasStarted(today, 16, today, currentHour))
    }

    @Test
    fun earlierDateInLaterMonth_comparesAsDateNotNumber() {
        // "2026-10-31" is before "2026-11-01" even though 31 is bigger than 01
        assertTrue(DateTimeHelper.slotHasStarted("2026-10-31", 20, "2026-11-01", 9))
    }

    @Test
    fun todayAsText_isYearFirstWithDashes() {
        val text = DateTimeHelper.todayAsText()
        assertTrue("Got $text", text.matches(Regex("\\d{4}-\\d{2}-\\d{2}")))
    }

    @Test
    fun dateFromPickerMillis_midnightUtcGivesThatDate() {
        // 1796083200000 is midnight UTC on 1 December 2026, a Long needs the L on the end
        assertEquals("2026-12-01", DateTimeHelper.dateFromPickerMillis(1796083200000L))
    }

    @Test
    fun pickerMillisFromDate_givesMidnightUtc() {
        assertEquals(1796083200000L, DateTimeHelper.pickerMillisFromDate("2026-12-01"))
    }

    @Test
    fun pickerMillisFromDate_roundTrip() {
        // there and back should land on the same date
        val millis = DateTimeHelper.pickerMillisFromDate("2026-03-29")!!
        assertEquals("2026-03-29", DateTimeHelper.dateFromPickerMillis(millis))
    }

    @Test
    fun pickerMillisFromDate_badTextGivesNull() {
        assertNull(DateTimeHelper.pickerMillisFromDate(""))
    }

    @Test
    fun displayDate_isDayFirstWithSlashes() {
        assertEquals("03/12/2026", DateTimeHelper.displayDate("2026-12-03"))
    }

    @Test
    fun dateIsTodayOrLater_todayAllowedYesterdayNot() {
        assertTrue(DateTimeHelper.dateIsTodayOrLater(today, today))
        assertFalse(DateTimeHelper.dateIsTodayOrLater("2026-11-13", today))
    }

    // dayAfter
    // only the two roll overs are tested, end of month and end of year, a normal day and a leap day are Calendar doing the work not our code


    @Test
    fun dayAfter_endOfMonth() {
        assertEquals("2026-12-01", DateTimeHelper.dayAfter("2026-11-30"))
    }

    @Test
    fun dayAfter_endOfYear() {
        assertEquals("2027-01-01", DateTimeHelper.dayAfter("2026-12-31"))
    }

    // weekLater
    // one test across a month end, it is dayAfter with 7 instead of 1 so the same Calendar roll over is all that needs proving
    @Test
    fun weekLater_acrossMonthEnd() {
        assertEquals("2026-12-05", DateTimeHelper.weekLater("2026-11-28"))
    }
}
