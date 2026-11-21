package com.group24_msd_project.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.group24_msd_project.R
import com.group24_msd_project.components.AppButton
import com.group24_msd_project.components.LoadingOrEmpty
import com.group24_msd_project.components.venueAddressWithDistance
import com.group24_msd_project.viewmodel.VenueListViewModel

// View all, the text version of the map. Same venues as the map in the same order, nearest first once the position is known.
// The filters are shared with the map through MapFilters, so whatever is ticked on the map applies here too.
// Tapping a row opens the same venue screen the map's "Open venue" button does.
// Kept plain on purpose, Jonah makes it look nice later.
@Composable
fun VenueListScreen(
    onVenueClick: (String) -> Unit,
    onBackToMap: () -> Unit,
    viewModel: VenueListViewModel = viewModel()
) {
    // null = Room still loading, empty = no venues match the filters, otherwise the rows to show
    val venues by viewModel.filteredVenues.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        // LazyColumn only builds the rows on screen, like a RecyclerView
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            // while loading venues is null so give it an empty list, LoadingOrEmpty below shows the spinner instead
            // key ties each row to its venue id so rows don't get mixed up when the order changes
            items(venues ?: emptyList(), key = { it.venue.id }) { item ->
                // One row: the name, then the address and distance, tap anywhere on it to open the venue
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onVenueClick(item.venue.id) }
                        .padding(16.dp)
                ) {
                    Text(item.venue.name, style = MaterialTheme.typography.titleMedium)
                    // same text as the marker snippet on the map, distance left off if we don't know where the user is
                    Text(venueAddressWithDistance(item))
                }
                HorizontalDivider()
            }
            // Last row of the list, the same Back to map button as the venue screen, same padding so it looks the same
            // item (not items) is one single row, so the button scrolls with the list like it does on the venue screen
            item {
                AppButton(
                    stringResource(R.string.venue_back_to_map),
                    onBackToMap,
                    Modifier.fillMaxWidth().padding(16.dp)
                )
            }
        }

        // Loading and empty states drawn on top of the list, same as on the map
        LoadingOrEmpty(venues, stringResource(R.string.map_no_venues))
    }
}
