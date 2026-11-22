package com.group24_msd_project.util

import com.group24_msd_project.data.Booking

// The rule for when the host gets the "Someone joined your game" notification.
// Plain Kotlin with no Room, Firestore or Android, so it can be unit tested on its own.
// The booking listener calls it for each booking that changed, with the row Room had before and the one that just came in.
object JoinNotification {

    // True if the signed in user hosts this game and somebody has joined it since the old row.
    // before is Booking? because Room might not have the row at all. userId is String? because nobody might be signed in.
    fun shouldNotify(before: Booking?, after: Booking, userId: String?): Boolean {
        // only the host is told. Nobody signed in and being a game someone else hosts is one if line, so one test covers both
        if (userId == null || after.hostId != userId) {
            return false
        }

        // no old row means this phone never saw the game before, so there is nothing to compare with
        if (before == null) {
            return false
        }
        // after the null check above kotlin knows before is a plain Booking from here on, thats the smart cast

        // somebody joined if there are more players than before
        // playerIds and not filledSpots, because the host turning a private game open also takes filledSpots from 0 to 1
        // and that is not a join. Joining is the only thing that adds a player
        if (after.playerIds.size > before.playerIds.size) {
            return true
        }
        return false
    }
}
