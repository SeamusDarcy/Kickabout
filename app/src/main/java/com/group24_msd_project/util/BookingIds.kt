package com.group24_msd_project.util

// Builds the id a booking is saved under, in Room and in Firestore, so both use the exact same id.
// The id is made from the venue, date and hour so there can only ever be one document per slot
// thats what lets the Firestore transaction refuse a second booking of the same slot, it just checks if the doc is already there
object BookingIds {

    // for example "stoneybatter-astro", "2026-12-03", 19 gives "stoneybatter-astro_2026-12-03_19"
    // underscore as the separator because venue ids use - and dates use - so _ never shows up inside one of the parts
    // ${} is a string template, same as "" + venueId + "_" + date in java
    fun bookingDocId(venueId: String, date: String, slotHour: Int): String {
        return "${venueId}_${date}_${slotHour}"
    }
}
