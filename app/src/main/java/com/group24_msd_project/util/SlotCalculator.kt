package com.group24_msd_project.util

import com.group24_msd_project.data.Booking
import com.group24_msd_project.data.BookingStatus
import com.group24_msd_project.data.Slot
import com.group24_msd_project.data.Venue

// Works out which hours at a venue are free on one date.
//  Kotlin with no Room or Android, so it can be unit tested on its own.
object SlotCalculator {

    // Builds one Slot for every whole hour the venue is open.
    // bookings should be that venue's bookings for the chosen date.
    // An hour is taken if a CONFIRMED booking holds it. Cancelled bookings free the hour again.
    fun buildSlots(venue: Venue, bookings: List<Booking>): List<Slot> {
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
            val free = !takenHours.contains(hour)
            slots.add(Slot(hour = hour, free = free))
        }
        return slots
    }
}