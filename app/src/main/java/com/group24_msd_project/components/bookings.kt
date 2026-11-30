package com.group24_msd_project.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.group24_msd_project.R
import com.group24_msd_project.data.Booking
import com.group24_msd_project.data.BookingStatus
import com.group24_msd_project.data.BookingWithVenueName
import com.group24_msd_project.util.DateTimeHelper

// A scrolling list of booking cards. canEdit and canCancel say which cards get those buttons,
// onEdit and onCancel get the booking whose button was pressed
@Composable
fun BookingCardList(
    bookings: List<BookingWithVenueName>?,
    canEdit: (Booking) -> Boolean,
    canCancel: (Booking) -> Boolean,
    onEdit: (Booking) -> Unit,
    onCancel: (Booking) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // while loading bookings is null so give it an empty list, LoadingOrEmpty shows the spinner instead
        // key ties each card to its booking id so cards don't get mixed up when one moves to Past
        items(bookings ?: emptyList(), key = { it.booking.id }) { item ->
            BookingCard(
                item,
                // null means no button for that on this card
                onEdit = if (canEdit(item.booking)) { { onEdit(item.booking) } } else null,
                onCancel = if (canCancel(item.booking)) { { onCancel(item.booking) } } else null
            )
        }
    }
}

// One booking card: the info on the left (venue, when, sport, private or open, status)
// and Edit and Cancel buttons stacked inside the card on the right, each only when its lambda isn't null
@Composable
fun BookingCard(item: BookingWithVenueName, onEdit: (() -> Unit)?, onCancel: (() -> Unit)?) {
    val booking = item.booking
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // weight(1f) gives the info all the space the buttons don't use
            Column(modifier = Modifier.weight(1f)) {
                Text(item.venueName, style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.booking_when, DateTimeHelper.displayDate(booking.date), booking.slotHour))
                Text(sportLabel(booking.sport))
                if (booking.openGame) {
                    Text(stringResource(R.string.booking_open_game_players, booking.filledSpots, booking.totalSpots))
                } else {
                    Text(stringResource(R.string.booking_private_game))
                }
                BookingStatusText(booking.status)
            }
            // Past bookings have neither button, so the column is left out and the info gets the full width
            if (onEdit != null || onCancel != null) {
                // width(IntrinsicSize.Max) plus fillMaxWidth on each button makes both buttons as wide as the wider one
                Column(
                    modifier = Modifier.width(IntrinsicSize.Max),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (onEdit != null) {
                        AppButton(stringResource(R.string.booking_edit), onEdit, Modifier.fillMaxWidth())
                    }
                    if (onCancel != null) {
                        AppButton(stringResource(R.string.booking_cancel), onCancel, Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }
}

// "Cancelled" in the error colour or "Completed", nothing for a confirmed booking
@Composable
fun BookingStatusText(status: BookingStatus) {
    when (status) {
        // MOVED never reaches a card, BookingLists leaves it out, but when needs every case
        BookingStatus.CONFIRMED, BookingStatus.MOVED -> {}
        BookingStatus.CANCELLED -> Text(
            stringResource(R.string.booking_cancelled),
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.labelLarge
        )
        BookingStatus.COMPLETED -> Text(
            stringResource(R.string.booking_completed),
            style = MaterialTheme.typography.labelLarge
        )
    }
}
