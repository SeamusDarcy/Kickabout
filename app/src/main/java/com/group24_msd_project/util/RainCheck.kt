package com.group24_msd_project.util

// The rain rule for outdoor bookings. Plain Kotlin with no network and no Android, so it can be unit tested on its own.
// Same idea as GameJoin, it only looks at the numbers it is given and says what should happen.
// The Open-Meteo call (Part 3) fetches the numbers and hands them to this.
object RainCheck {

    // 60 percent or more counts as rain likely (22 Nov plan). const val is a constant, same as public static final in java
    const val RAIN_LIMIT = 60

    // true if the chance of rain is high enough to warn the user.
    // Int? because the forecast can have a gap, null means we dont know, and not knowing shows no warning
    // >= so exactly 60 warns, the boundary is the one the test checks
    fun rainLikely(probability: Int?): Boolean {
        if (probability == null) {
            return false
        }
        // after the null check above kotlin knows probability is a plain Int, thats the smart cast again
        return probability >= RAIN_LIMIT
    }

    // The rain chance for one hour of the day. hourly is Open-Meteo's list for one date, 24 entries, index 0 is 00:00.
    // So slotHour 19 is index 19, no maths needed, as long as we ask for one date at a time.
    // getOrNull is like get but gives back null instead of crashing when the index is outside the list, so a short or empty list is safe
    // the entries are Int? because the forecast can leave a gap, same as above
    fun rainLikelyAtHour(hourly: List<Int?>, slotHour: Int): Boolean {
        val probability = hourly.getOrNull(slotHour) // this is Int? twice over (no entry or a gap), rainLikely takes both
        return rainLikely(probability)
    }
}
