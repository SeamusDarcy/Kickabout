package com.group24_msd_project.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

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

    // Turns what the date picker gives us into the app's date text, for example 1796083200000 into "2026-12-01".
    // The picker gives milliseconds since 1970 for midnight UTC on the day the user tapped, thats just a Long.
    // Has to be formatted in UTC as well, if we used the phone's time zone it could come out a day early or late.
    // Same SimpleDateFormat idea as todayAsText above, just with the time zone set.
    fun dateFromPickerMillis(utcMillis: Long): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        formatter.timeZone = TimeZone.getTimeZone("UTC") // timeZone is a property in kotlin, same as calling setTimeZone in java
        return formatter.format(Date(utcMillis))
    }

    // The other way round from dateFromPickerMillis, "2026-12-01" gives 1796083200000, midnight UTC on that day.
    // The date picker wants this number so it can highlight the day that is already chosen.
    // UTC again for the same reason, and null if the text isnt a real date, so the picker just starts with nothing highlighted
    // ?.time is a safe call, if parse gave null the whole thing is null instead of a crash (like an Optional.map in java)
    fun pickerMillisFromDate(date: String): Long? {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        formatter.timeZone = TimeZone.getTimeZone("UTC")
        return try {
            formatter.parse(date)?.time
        } catch (e: java.text.ParseException) {
            null // same as catching a checked exception in java, kotlin just doesnt force you to
        }
    }

    // Turns "2026-12-03" into "03/12/2026" for the screen. Stored dates stay year first so they sort as text.
    fun displayDate(date: String): String {
        // split gives a list of the pieces between the dashes, so index 0 is the year, 1 the month and 2 the day
        val parts = date.split("-")
        return "${parts[2]}/${parts[1]}/${parts[0]}" // string template, same as joining the pieces with + in java
    }

    // The day after a date, for example "2026-12-31" gives "2027-01-01". Used to spot "tomorrow" on the booking cards.
    // Calendar does the month and year roll over so we dont have to work out how many days each month has
    // UTC so a clock change night can't make it skip or repeat a day, same reason as dateFromPickerMillis above
    fun dayAfter(date: String): String {
        // same formatter as todayAsText, year first, digits always 0 to 9, and set to UTC
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        formatter.timeZone = TimeZone.getTimeZone("UTC")
        // a Calendar is the same java class currentHour uses, here one set to UTC so it matches the formatter
        val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        // parse turns the text back into a Date, time is a property in kotlin, same as calendar.setTime() in java
        // !! because parse can give null, it won't here since the app always builds dates in this format
        calendar.time = formatter.parse(date)!!
        // add one day, Calendar moves the month or year on by itself, so the 30th of November goes to the 1st of December
        calendar.add(Calendar.DAY_OF_MONTH, 1)
        return formatter.format(calendar.time) // back into "yyyy-MM-dd" text, getTime() in java
    }

    // Seven days after a date, for example "2026-11-28" gives "2026-12-05". Used by Quick Book to move the last booking a week on.
    // Same as dayAfter above but adds 7 days, so it lands on the same weekday. Kept as its own function so each one does one job.
    fun weekLater(date: String): String {
        // same UTC formatter and Calendar as dayAfter, same reason, so a clock change night can't shift the day
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        formatter.timeZone = TimeZone.getTimeZone("UTC")
        val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        // !! because parse can give null, it won't here since the app always builds dates in this format
        calendar.time = formatter.parse(date)!!
        // add 7 days, Calendar rolls the month or year over by itself
        calendar.add(Calendar.DAY_OF_MONTH, 7)
        return formatter.format(calendar.time)
    }

    // True if the date is today or later, so the date picker can grey out the past days.
    // Year first text compares in date order, same trick as slotHasStarted. Today is allowed, started hours are handled by the slots.
    fun dateIsTodayOrLater(date: String, today: String): Boolean {
        return date >= today
    }
}
