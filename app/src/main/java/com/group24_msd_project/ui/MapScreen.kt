package com.group24_msd_project.ui

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberMarkerState
import com.group24_msd_project.R
import com.group24_msd_project.viewmodel.VenueListViewModel
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.ui.Alignment

// Where the map starts before we know where the user is (Dublin city centre)
private val DUBLIN = LatLng(53.3498, -6.2603)

// The permission check is done by hand with hasLocationPermission, so the lint warning is turned off
@SuppressLint("MissingPermission")
@Composable
fun MapScreen(onVenueClick: (String) -> Unit, viewModel: VenueListViewModel = viewModel()) {
    val context = LocalContext.current

    // null = Room still loading, empty = no venues, otherwise the venues to show as markers
    val venues by viewModel.rankedVenues.collectAsState()

    // True if the user has already allowed either fine or coarse location
    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        )
    }

    // rememberSaveable survives rotation, so the user isn't asked again every time the screen turns
    var askedForPermission by rememberSaveable { mutableStateOf(false) }
    var selectedVenueId by rememberSaveable { mutableStateOf<String?>(null) }

    // Shows the system permission popup. The lambda runs with the user's answer.
    // Either permission being granted is enough (coarse is less accurate but still works)
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        hasLocationPermission = results.values.any { it }
    }

    // Ask once when the screen first opens. If refused, the map still works with no distances.
    LaunchedEffect(Unit) {
        if (!hasLocationPermission && !askedForPermission) {
            askedForPermission = true
            permissionLauncher.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION)
            )
        }
    }

    // Holds where the map camera is looking and how far it's zoomed in
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(DUBLIN, 12f)
    }
    // Runs again whenever permission changes, so it fires right after the user taps Allow
    LaunchedEffect(hasLocationPermission) {
        if (hasLocationPermission) {
            LocationServices.getFusedLocationProviderClient(context)
            .getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null)
            .addOnSuccessListener { location ->
                // location can be null if the phone has no fix yet, so keep the Dublin view then
                if (location != null) {
                    // Hands the position to Seamus's ranking so venues get distances and sort nearest first
                    viewModel.setUserLocation(location.latitude, location.longitude)
                    cameraPositionState.move(
                        CameraUpdateFactory.newLatLngZoom(LatLng(location.latitude, location.longitude),
                        13f)
                    )
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            // Blue dot and "go to my location" button, only allowed once permission is granted
            properties = MapProperties(isMyLocationEnabled = hasLocationPermission),
            uiSettings = MapUiSettings(myLocationButtonEnabled = hasLocationPermission),
            // Tapping empty map closes the venue card
            onMapClick = { selectedVenueId = null }
        ) {
            venues?.forEach { item ->
                // key ties each marker to its venue id so markers don't get mixed up when the list reorders
                key(item.venue.id) {
                    val snippet = item.distanceMetres?.let {
                        stringResource(R.string.map_venue_distance, item.venue.address, it / 1000)
                    } ?: item.venue.address

                    Marker(
                        state = rememberMarkerState(position = LatLng(item.venue.latitude,
                            item.venue.longitude)),
                        title = item.venue.name,
                        snippet = snippet,
                        contentDescription = item.venue.name, // read out by TalkBack
                        onClick = {
                            selectedVenueId = item.venue.id
                            false // false keeps the normal behaviour, camera moves to the marker and the title pops up
                        }
                    )
                }
            }
        }

        // Loading and empty states drawn on top of the map
        when {
            venues == null -> CircularProgressIndicator(modifier =
                Modifier.align(Alignment.Center))
            venues!!.isEmpty() -> Text(
                text = stringResource(R.string.map_no_venues),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.align(Alignment.Center).padding(16.dp)
            )
        }
        val selectedVenue = venues?.find { it.venue.id == selectedVenueId }

        if (selectedVenue != null) {
            Button(
                { onVenueClick(selectedVenue.venue.id) },
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 120.dp, vertical = 16.dp)
            ) {
                Text(stringResource(R.string.map_open_venue))
            }
        }
    }
}