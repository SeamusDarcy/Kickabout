package com.group24_msd_project.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.ComposeMapColorScheme
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.rememberCameraPositionState
import com.group24_msd_project.R
import com.group24_msd_project.components.AppButton
import com.group24_msd_project.components.BottomActionButton
import com.group24_msd_project.components.FilterField
import com.group24_msd_project.components.InfoDialog
import com.group24_msd_project.components.LoadingOrEmpty
import com.group24_msd_project.components.SearchButton
import com.group24_msd_project.components.ShakeEffect
import com.group24_msd_project.components.UserLocationEffect
import com.group24_msd_project.components.VenueSearchBar
import com.group24_msd_project.components.VenueMarkers
import com.group24_msd_project.components.rememberLocationPermission
import com.group24_msd_project.data.QuickBookSuggestion
import com.group24_msd_project.viewmodel.VenueListViewModel

// Where the map starts before we know where the user is
private val DUBLIN = LatLng(53.3498, -6.2603)

@Composable
fun MapScreen(
    onVenueClick: (String) -> Unit,
    onQuickBookClick: (QuickBookSuggestion) -> Unit, // gets the whole suggestion so MainMenuScreen can build the route
    onViewAllClick: () -> Unit,
    onSearchClick: () -> Unit,
    viewModel: VenueListViewModel = viewModel()
) {
    // Displays every venue as a marker. Tapping one shows a button to open that venue

    // null = Room still loading, empty = no venues, otherwise the venues to show as markers
    val venues by viewModel.filteredVenues.collectAsState()
    val selectedSports by viewModel.selectedSports.collectAsState()
    val maxDistanceKm by viewModel.maxDistanceKm.collectAsState()
    // Sports to show as checkboxes in the filter sheet
    val sports by viewModel.availableSports.collectAsState()
    val searchText by viewModel.searchText.collectAsState()
    val filtersOn by viewModel.filtersOn.collectAsState()
    // the one slot Quick Book suggests, null while loading or when there is nothing to suggest
    val quickBook by viewModel.quickBook.collectAsState()

    // Asks for location once. If refused, the map still works with no distances
    val hasLocationPermission = rememberLocationPermission()

    // Id of the venue whose marker was last tapped, or null if none is selected
    var selectedVenueId by rememberSaveable { mutableStateOf<String?>(null) }
    var showFilters by rememberSaveable { mutableStateOf(false) }
    // true while the "nothing to suggest" popup is open, saveable so it stays open on a rotation
    var showQuickBookError by rememberSaveable { mutableStateOf(false) }

    // Holds where the map camera is looking and how far it's zoomed in
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(DUBLIN, 14f)
    }
    var hasCentred by rememberSaveable { mutableStateOf(false) }

    UserLocationEffect(hasLocationPermission) { location ->
        // Hands the position to Seamus's ranking so venues get distances and sort nearest first
        viewModel.setUserLocation(location.latitude, location.longitude)
        if (!hasCentred) {
            cameraPositionState.move(CameraUpdateFactory.newLatLngZoom(location, 14f))
            hasCentred = true
        }
    }

    // Quick Book with a suggestion opens Venue Detail with the venue, date, hour and sport already picked,
    // with none (Room still loading or nothing free anywhere) it opens a popup saying so instead
    // copied into a local val so kotlin can smart cast it from QuickBookSuggestion? to QuickBookSuggestion
    val suggestion = quickBook
    // the click lives in one lambda stored in a val, type () -> Unit means no arguments and no result.
    // The Quick Book button and the shake both get this same lambda, so there is no copied code
    val openQuickBook: () -> Unit = {
        if (suggestion != null) {
            onQuickBookClick(suggestion)
        } else {
            showQuickBookError = true
        }
    }

    // The second sensor after GPS. A shake is a quick way to get a Quick Book suggestion without finding the button.
    // components/ is Jonah's folder, this file is Seamus's change. The listener stops when the map screen goes away
    ShakeEffect(onShake = openQuickBook)

    // Dark map when the app is dark. Checks the app's own background rather than the phone's setting,
    // so the Light / Dark choice in Settings applies to the map too. luminance is 0 for black up to 1 for white
    val darkMap = MaterialTheme.colorScheme.background.luminance() < 0.5f

    Box(modifier = Modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            // Blue dot and "go to my location" button, only allowed once permission is granted
            properties = MapProperties(isMyLocationEnabled = hasLocationPermission),
            // mapToolbarEnabled = false hides Google's two little buttons (open in Google Maps and directions)
            // that pop up in the corner when a marker is tapped, Open venue does that job instead
            uiSettings = MapUiSettings(
                myLocationButtonEnabled = hasLocationPermission,
                mapToolbarEnabled = false
            ),
            // keeps Google's own buttons (like go to my location) below the search bar instead of under it
            contentPadding = PaddingValues(top = 72.dp),
            // Google's own dark map style, no style file needed
            mapColorScheme = if (darkMap) ComposeMapColorScheme.DARK else ComposeMapColorScheme.LIGHT,
            // Tapping empty map clears the selected venue
            onMapClick = { selectedVenueId = null }
        ) {
            VenueMarkers(venues) { selectedVenueId = it }
        }

        // Loading and empty states drawn on top of the map
        LoadingOrEmpty(venues, stringResource(R.string.map_no_venues))

        // Filter on the left and search taking the rest, floating over the top of the map.
        // The search can't be typed in here, tapping it opens View all with the cursor in its search box
        // Quick Book on the right, where Back to map is on View all. It always shows and just says Quick Book.
        // The click is openQuickBook from above, the shake uses it too
        VenueSearchBar(
            filtersOn, { showFilters = true }, Modifier.align(Alignment.TopCenter),
            end = {
                AppButton(stringResource(R.string.quick_book_title), openQuickBook)
            }
        ) {
            SearchButton(searchText, onSearchClick, Modifier.weight(1f))
        }

        if (showQuickBookError) {
            InfoDialog(
                title = stringResource(R.string.quick_book_title),
                text = stringResource(R.string.quick_book_none),
                onDismiss = { showQuickBookError = false }
            )
        }
        if (showFilters) {
            FilterField(
                sports = sports,
                selected = selectedSports,
                onToggle = viewModel::toggleSport,
                maxDistanceKm = maxDistanceKm,
                hasLocation = hasLocationPermission,
                onDistanceChange = viewModel::setMaxDistance,
                onDismiss = { showFilters = false }
            )
        }

        // One button at the bottom: Open venue while a marker is selected, View all otherwise.
        // It drops down and pops back up whenever it switches between the two.
        // A venue hidden by the search or filters counts as not selected
        val selectedVenue = venues?.find { it.venue.id == selectedVenueId }
        // One button whose text changes, not two buttons in an if / else. Compose sees two separate calls as
        // two different buttons and just swaps them with no animation, one call lets AnimatedContent see the text change
        BottomActionButton(
            text = stringResource(if (selectedVenue != null) R.string.map_open_venue else R.string.view_all),
            onClick = {
                if (selectedVenue != null) {
                    onVenueClick(selectedVenue.venue.id)
                } else {
                    onViewAllClick()
                }
            }
        )
    }
}
