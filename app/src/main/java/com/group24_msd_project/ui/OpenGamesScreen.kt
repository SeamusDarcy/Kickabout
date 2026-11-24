package com.group24_msd_project.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.group24_msd_project.R
import com.group24_msd_project.components.BookingResultText
import com.group24_msd_project.components.LoadingOrEmpty
import com.group24_msd_project.components.OpenGameCardList
import com.group24_msd_project.viewmodel.BookingViewModel
import com.group24_msd_project.viewmodel.OpenGamesViewModel

// Open games other players have made that still have a free spot, nearest first.
// Laid out like My Bookings, a list of cards, each with a Join button.
// Jonah's file, Seamus only wired the Join button, Jonah styles it later
@Composable
fun OpenGamesScreen(
    viewModel: OpenGamesViewModel = viewModel(),
    bookingViewModel: BookingViewModel = viewModel() // second ViewModel on the same screen, each one is its own object kept for this screen, same as VenueDetailScreen
) {
    val openGames by viewModel.openGames.collectAsState()
    val bookingResult by bookingViewModel.bookingResult.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        // any problem from a join shows here above the list, nothing shows when there is no result yet
        BookingResultText(bookingResult)

        // weight(1f) in a Column means this child takes whatever height is left after the text above
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            OpenGameCardList(
                openGames,
                // Success shows no message, the game drops off the list because rankOpenGames leaves out games the user is already in, and it shows up in My Bookings.
                // GameFull, BookingChanged and the rest show through BookingResultText like on the venue screen
                onJoin = { item -> bookingViewModel.joinGame(item.booking.id) }
            )
            // spinner while loading, "No open games to join" if the list is empty
            LoadingOrEmpty(openGames, stringResource(R.string.open_games_none))
        }
    }
}
