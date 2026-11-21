package com.group24_msd_project.util

import com.group24_msd_project.data.Slot

// The small rules behind the booking form on the venue screen. No Android in here, so it can be unit tested on its own.
// Same idea as SlotCalculator, an object with plain functions that the ViewModel calls.
object BookingForm {

    // Open games need at least two people, the host plus one more. 10 is just a sensible top for the picker.
    // const val is fixed when the app is built, same as public static final in java
    const val MIN_SPOTS = 2
    const val MAX_SPOTS = 10

    // Adds change to the current spots but never lets it leave 2 to 10. Plus button gives 1, minus button gives -1.
    // coerceIn is kotlin for if its too low give back the lowest, if its too high give back the highest
    // Math.max(min, Math.min(max, value)) in java
    fun changeSpots(current: Int, change: Int): Int {
        return (current + change).coerceIn(MIN_SPOTS, MAX_SPOTS)
    }

    // Keeps the selected hour only if that slot is still free in the latest slots, otherwise gives back null so nothing is selected.
    // Slots change live, so someone else could book the hour we picked, or the hour could start while the screen is open.
    // Int? means the answer can be null, null here means no slot is selected
    fun keepSelectionIfFree(selectedHour: Int?, slots: List<Slot>): Int? {
        // nothing was selected, so nothing to keep
        if (selectedHour == null) {
            return null
        }
        // after the null check kotlin knows selectedHour is a plain Int, thats the smart cast
        for (slot in slots) {
            if (slot.hour == selectedHour && slot.free) {
                return selectedHour
            }
        }
        // not in the list or not free anymore
        return null
    }

    // The Book button is only enabled once the user has picked both a slot and a sport.
    fun readyToBook(selectedHour: Int?, selectedSport: String?): Boolean {
        return selectedHour != null && selectedSport != null
    }
}
