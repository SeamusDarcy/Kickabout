package com.group24_msd_project.util

import com.group24_msd_project.data.Booking
import com.group24_msd_project.data.BookingStatus
import com.group24_msd_project.data.Slot
import com.group24_msd_project.data.Venue

// Works out which hours at a venue are free on one date.
//  Kotlin with no Room or Android, so it can be unit tested on its own.
object SlotCalculator {

    // Builds one Slot for every whole hour the venue is open on the chosen date.
    // bookings should be that venue's bookings for that date.
    // An hour is not free if a CONFIRMED booking holds it, or if it has already started.
    // today and currentHour are passed in so tests can pick any "now".
    fun buildSlots(
        venue: Venue,
        date: String,
        bookings: List<Booking>,
        today: String,
        currentHour: Int
    ): List<Slot> {
        // Collect the taken hours first, so checking each hour is a quick lookup
        val takenHours = mutableSetOf<Int>()
        for (booking in bookings) {
            if (booking.status == BookingStatus.CONFIRMED) {
                takenHours.add(booking.slotHour)
            }
        }

        // One slot per hour. closingHour is not a slot, because a venue closing at 22 has its last slot at 21:00
        val slots = mutableListOf<Slot>()
        for (hour in venue.openingHour until venue.closingHour) {
            val taken = takenHours.contains(hour)
            val started = DateTimeHelper.slotHasStarted(date, hour, today, currentHour)
            val free = !taken && !started
            slots.add(Slot(hour = hour, free = free))
        }
        return slots
    }

    // The same slots without the hours that have already started, so the screen only shows times that
    // could still be booked. Taken hours stay in, the screen greys them out so the user can see they're gone
    // buildSlots above already marks started hours as not free, this just takes them off the screen altogether
    // date is the day being looked at, today and currentHour are "now" passed in so the tests can pick any time
    fun withoutStarted(slots: List<Slot>, date: String, today: String, currentHour: Int): List<Slot> {
        val result = mutableListOf<Slot>()
        for (slot in slots) {
            // same started rule as everywhere else, so a slot is gone from the screen at the exact moment it cant be booked
            val started = DateTimeHelper.slotHasStarted(
                date = date,
                slotHour = slot.hour,
                today = today,
                currentHour = currentHour
            )
            if (!started) {
                result.add(slot) // not started yet so it stays, free or taken
            }
        }
        return result
    }
}