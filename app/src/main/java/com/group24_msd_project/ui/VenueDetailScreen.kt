package com.group24_msd_project.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.group24_msd_project.R
import com.group24_msd_project.components.BottomActionButton

@Composable
fun VenueDetailScreen(venueId: String, onBackToMap: () -> Unit) {
    // Displays one venue, opened from the map's "Open venue" button.
    // Blank for now, venueId will be used to load the venue with VenueDetailViewModel
    Box(modifier = Modifier.fillMaxSize()) {
        //Button to go back to the map
        BottomActionButton(stringResource(R.string.venue_back_to_map), onBackToMap)
    }
}
