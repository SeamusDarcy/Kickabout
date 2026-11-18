package com.group24_msd_project.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.res.stringResource
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMapComposable
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.rememberMarkerState
import com.group24_msd_project.R
import com.group24_msd_project.data.VenueWithDistance

// "Address · 1.2 km", or just the address if we don't know where the user is
@Composable
fun venueAddressWithDistance(item: VenueWithDistance): String =
    item.distanceMetres?.let {
        stringResource(R.string.map_venue_distance, item.venue.address, it / 1000)
    } ?: item.venue.address

// One marker on the map for each venue. onVenueSelected gets the id of the venue whose marker was tapped.
// GoogleMapComposable means this can only be used inside a GoogleMap { }
@Composable
@GoogleMapComposable
fun VenueMarkers(venues: List<VenueWithDistance>?, onVenueSelected: (String) -> Unit) {
    venues?.forEach { item ->
        // key ties each marker to its venue id so markers don't get mixed up when the list reorders
        key(item.venue.id) {
            Marker(
                state = rememberMarkerState(position = LatLng(item.venue.latitude, item.venue.longitude)),
                title = item.venue.name,
                snippet = venueAddressWithDistance(item),
                contentDescription = item.venue.name, // read out by TalkBack
                onClick = {
                    onVenueSelected(item.venue.id)
                    false // false keeps the normal behaviour, camera moves to the marker and the title pops up
                }
            )
        }
    }
}
