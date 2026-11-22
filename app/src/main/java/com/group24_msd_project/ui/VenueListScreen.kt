package com.group24_msd_project.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.group24_msd_project.R
import com.group24_msd_project.components.AppButton
import com.group24_msd_project.components.FilterField
import com.group24_msd_project.components.LoadingOrEmpty
import com.group24_msd_project.components.SearchField
import com.group24_msd_project.components.VenueCard
import com.group24_msd_project.components.VenueSearchBar
import com.group24_msd_project.viewmodel.VenueListViewModel

// View all, the text version of the map. Same venues as the map in the same order, nearest first once the position is known.
// The search and filters are shared with the map through MapFilters, so whatever is typed or ticked on one applies to the other.
// A small menu stays at the top (filter, search, Back to map) while the cards scroll underneath.
// focusSearch is true when the user tapped the search bar on the map, then the cursor goes straight into the search box
// Each venue's Open venue button opens the same venue screen the map's one does.
@Composable
fun VenueListScreen(
    onVenueClick: (String) -> Unit,
    onBackToMap: () -> Unit,
    focusSearch: Boolean = false,
    viewModel: VenueListViewModel = viewModel()
) {
    // null = Room still loading, empty = no venues match the search and filters, otherwise the cards to show
    val venues by viewModel.filteredVenues.collectAsState()
    val searchText by viewModel.searchText.collectAsState()
    val filtersOn by viewModel.filtersOn.collectAsState()
    val sports by viewModel.availableSports.collectAsState()
    val selectedSports by viewModel.selectedSports.collectAsState()
    val maxDistanceKm by viewModel.maxDistanceKm.collectAsState()
    val hasLocation by viewModel.hasLocation.collectAsState()

    var showFilters by rememberSaveable { mutableStateOf(false) }

    val focusManager = LocalFocusManager.current
    val searchFocus = remember { FocusRequester() }
    // Saveable so coming back from a venue doesn't put the cursor (and keyboard) back in the search box
    var focusedOnce by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (focusSearch && !focusedOnce) {
            focusedOnce = true
            searchFocus.requestFocus()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // The top menu, outside the list so it doesn't scroll away
        VenueSearchBar(
            filtersOn, { showFilters = true },
            end = {
                // closes the keyboard first so the map doesn't open with it still up
                AppButton(stringResource(R.string.venue_back_to_map), {
                    focusManager.clearFocus()
                    onBackToMap()
                })
            }
        ) {
            SearchField(searchText, viewModel::setSearchText, Modifier.weight(1f), searchFocus)
        }

        // weight(1f) gives the list all the height under the menu
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            // LazyColumn only builds the cards on screen, like a RecyclerView
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // while loading venues is null so give it an empty list, LoadingOrEmpty below shows the spinner instead
                // key ties each card to its venue id so cards don't get mixed up when the order changes
                items(venues ?: emptyList(), key = { it.venue.id }) { item ->
                    VenueCard(item) { onVenueClick(item.venue.id) }
                }
            }

            // Loading and empty states drawn on top of the list, same as on the map
            LoadingOrEmpty(venues, stringResource(R.string.map_no_venues))
        }
    }

    // Same filter sheet as the map
    if (showFilters) {
        FilterField(
            sports = sports,
            selected = selectedSports,
            onToggle = viewModel::toggleSport,
            maxDistanceKm = maxDistanceKm,
            hasLocation = hasLocation,
            onDistanceChange = viewModel::setMaxDistance,
            onDismiss = { showFilters = false }
        )
    }
}
