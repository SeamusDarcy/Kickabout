package com.group24_msd_project.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.group24_msd_project.R
import com.group24_msd_project.components.LoadingOrEmpty
import com.group24_msd_project.components.OpenGameCardList
import com.group24_msd_project.viewmodel.OpenGamesViewModel

// Open games other players have made that still have a free spot, nearest first.
// Laid out like My Bookings, a list of cards, each with a Join button
@Composable
fun OpenGamesScreen(viewModel: OpenGamesViewModel = viewModel()) {
    val openGames by viewModel.openGames.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        OpenGameCardList(
            openGames,
            // TODO hook up once joining open games is built in the back end
            onJoin = {}
        )
        // spinner while loading, "No open games to join" if the list is empty
        LoadingOrEmpty(openGames, stringResource(R.string.open_games_none))
    }
}
