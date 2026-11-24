package com.group24_msd_project.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import com.group24_msd_project.data.OpenGameWithDistance
import com.group24_msd_project.util.DateTimeHelper

// A scrolling list of open game cards, like BookingCardList on My Bookings.
// onJoin gets the game whose Join button was pressed
@Composable
fun OpenGameCardList(games: List<OpenGameWithDistance>?, onJoin: (OpenGameWithDistance) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // while loading games is null so give it an empty list, LoadingOrEmpty shows the spinner instead
        // key ties each card to its booking id so cards don't get mixed up when the order changes
        items(games ?: emptyList(), key = { it.booking.id }) { item ->
            OpenGameCard(item, onJoin = { onJoin(item) })
        }
    }
}

// One open game on the Open Games tab, laid out like the My Bookings cards:
// the info on the left (venue and distance, when, sport, players) and a Join button on the right
@Composable
fun OpenGameCard(item: OpenGameWithDistance, onJoin: () -> Unit) {
    val booking = item.booking
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // weight(1f) gives the info all the space the button doesn't use
            Column(modifier = Modifier.weight(1f)) {
                // "Venue · 1.2 km", or just the venue name if we don't know where the user is
                Text(
                    item.distanceMetres?.let {
                        stringResource(R.string.map_venue_distance, item.venueName, it / 1000)
                    } ?: item.venueName,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(stringResource(R.string.booking_when, DateTimeHelper.displayDate(booking.date), booking.slotHour))
                Text(sportLabel(booking.sport))
                // how full the game is, like "Open game · 2/6 players"
                Text(stringResource(R.string.booking_open_game_players, booking.filledSpots, booking.totalSpots))
            }
            AppButton(stringResource(R.string.open_game_join), onJoin)
        }
    }
}
