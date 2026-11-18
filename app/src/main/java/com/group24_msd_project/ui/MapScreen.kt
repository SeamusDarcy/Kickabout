package com.group24_msd_project.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.rememberCameraPositionState
import com.group24_msd_project.R
import com.group24_msd_project.components.BottomActionButton
import com.group24_msd_project.components.LoadingOrEmpty
import com.group24_msd_project.components.UserLocationEffect
import com.group24_msd_project.components.VenueMarkers
import com.group24_msd_project.components.rememberLocationPermission
import com.group24_msd_project.viewmodel.VenueListViewModel

// Where the map starts before we know where the user is (Dublin city centre)
private val DUBLIN = LatLng(53.3498, -6.2603)

@Composable
fun MapScreen(onVenueClick: (String) -> Unit, viewModel: VenueListViewModel = viewModel()) {
    // Displays every venue as a marker. Tapping one shows a button to open that venue

    // null = Room still loading, empty = no venues, otherwise the venues to show as markers
    val venues by viewModel.rankedVenues.collectAsState()

    // Asks for location once. If refused, the map still works with no distances
    val hasLocationPermission = rememberLocationPermission()

    // Id of the venue whose marker was last tapped, or null if none is selected
    var selectedVenueId by rememberSaveable { mutableStateOf<String?>(null) }

    // Holds where the map camera is looking and how far it's zoomed in
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(DUBLIN, 12f)
    }

    UserLocationEffect(hasLocationPermission) { location ->
        // Hands the position to Seamus's ranking so venues get distances and sort nearest first
        viewModel.setUserLocation(location.latitude, location.longitude)
        cameraPositionState.move(CameraUpdateFactory.newLatLngZoom(location, 13f))
    }

    Box(modifier = Modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            // Blue dot and "go to my location" button, only allowed once permission is granted
            properties = MapProperties(isMyLocationEnabled = hasLocationPermission),
            uiSettings = MapUiSettings(myLocationButtonEnabled = hasLocationPermission),
            // Tapping empty map clears the selected venue
            onMapClick = { selectedVenueId = null }
        ) {
            VenueMarkers(venues) { selectedVenueId = it }
        }

        // Loading and empty states drawn on top of the map
        LoadingOrEmpty(venues, stringResource(R.string.map_no_venues))

        // Button to open the tapped venue, only shown while one is selected
        val selectedVenue = venues?.find { it.venue.id == selectedVenueId }
        if (selectedVenue != null) {
            BottomActionButton(stringResource(R.string.map_open_venue)) {
                onVenueClick(selectedVenue.venue.id)
            }
        }
    }
}
