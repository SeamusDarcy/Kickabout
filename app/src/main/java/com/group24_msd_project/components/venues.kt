package com.group24_msd_project.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.group24_msd_project.R
import com.group24_msd_project.data.VenueWithDistance

// One venue on the View all list, laid out like the My Bookings cards:
// the info on the left (name, address and distance, sports) and an Open venue button on the right
@Composable
fun VenueCard(item: VenueWithDistance, onOpen: () -> Unit) {
    val venue = item.venue
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // weight(1f) gives the info all the space the button doesn't use
            Column(modifier = Modifier.weight(1f)) {
                Text(venue.name, style = MaterialTheme.typography.titleMedium)
                // same text as the marker on the map, distance left off if we don't know where the user is
                Text(venueAddressWithDistance(item))
                Text(venue.sports.joinToString(", "))
            }
            AppButton(stringResource(R.string.map_open_venue), onOpen)
        }
    }
}
