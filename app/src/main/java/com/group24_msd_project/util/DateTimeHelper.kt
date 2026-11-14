package com.group24_msd_project.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

// Small helpers for "now", kept in one place so the slot grid, bookSlot and My Bookings agree.
// Uses SimpleDateFormat and Calendar, not java.time, because java.time needs API 26 and minSdk is 24.
object DateTimeHelper {

    // Today's date in the app's format, for example "2026-11-14".
    // Locale.US makes sure the digits are always 0 to 9, whatever language the phone is set to.
    fun todayAsText(): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return formatter.format(Date())
    }

    // The current hour on a 24 hour clock, for example 19 at 19:45.
    fun currentHour(): Int {
        return Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    }

    // True if the slot has already started, so it can no longer be booked.
    // today and currentHour are passed in rather than read here, so tests can pick any "now".
    // Dates are year first text, so comparing them as text gives date order.
    fun slotHasStarted(date: String, slotHour: Int, today: String, currentHour: Int): Boolean {
        if (date < today) {
            return true
        }
        if (date == today && slotHour <= currentHour) {
            return true
        }
        return false
    }
}
