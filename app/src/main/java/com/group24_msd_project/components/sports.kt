package com.group24_msd_project.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.group24_msd_project.R

// The sport names are stored in English (VenueSeeder, Room, Firestore, filters all match on them) so only what the user sees goes through here.
// when on a String works like a switch in Java, and it is used as a value so the function just gives back the text.
// An unknown name falls back to itself, so a new sport never shows blank
@Composable
fun sportLabel(sport: String): String {
    return when (sport) {
        "Badminton" -> stringResource(R.string.sport_badminton)
        "Basketball" -> stringResource(R.string.sport_basketball)
        "Football" -> stringResource(R.string.sport_football)
        "Futsal" -> stringResource(R.string.sport_futsal)
        "GAA" -> stringResource(R.string.sport_gaa)
        "Tennis" -> stringResource(R.string.sport_tennis)
        else -> sport
    }
}

// For the "Basketball, Futsal" lines, translates each one then joins them. The lambda after joinToString runs once for each sport.
// It is called inside a composable lambda here so it has to be a composable too, hence the for loop and not map
@Composable
fun sportListLabel(sports: List<String>): String {
    val labels = mutableListOf<String>()
    for (sport in sports) {
        labels.add(sportLabel(sport))
    }
    return labels.joinToString(", ")
}
