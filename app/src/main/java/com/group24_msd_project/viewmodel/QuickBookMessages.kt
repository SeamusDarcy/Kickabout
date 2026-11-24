package com.group24_msd_project.viewmodel

import com.group24_msd_project.R
import com.group24_msd_project.data.QuickBookReason

// Picks the reason line from strings.xml for the Quick Book card on the map.
// Same idea as bookingMessage in BookingMessages.kt, it gives back a string id and only the screen turns it into words
// so the Irish version is picked by android on its own and this stays testable with no Context
// Int and not Int? because every reason has a line, there is no "nothing to show" case
fun quickBookReasonText(reason: QuickBookReason): Int {
    return when (reason) {
        QuickBookReason.SAME_AS_LAST -> R.string.quick_book_reason_last // the last booking moved a week on
        QuickBookReason.NEAREST_FREE -> R.string.quick_book_reason_nearest // no history so the nearest venue with a free hour today
    }
    // no else because QuickBookReason is an enum, when already knows every value, a new reason later wont compile until it gets a line
}
