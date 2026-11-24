package com.group24_msd_project.data

// enum again, same as BookingStatus
// Why Quick Book picked a slot, so the map button can show the reason under it.
// Stored as the enum and not as text so the screen picks the string itself, that way it can be translated to irish.
enum class QuickBookReason {
    // the user's last booking moved a week on, same venue, sport and hour
    SAME_AS_LAST,
    // the user has no history, so it is the closest venue with a free slot today
    NEAREST_FREE
}
