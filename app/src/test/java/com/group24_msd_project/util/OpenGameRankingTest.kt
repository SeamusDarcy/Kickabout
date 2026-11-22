package com.group24_msd_project.util

import com.group24_msd_project.data.Booking
import com.group24_msd_project.data.BookingStatus
import com.group24_msd_project.data.Venue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

// Tests for which open games a player can join, and the order they are shown in.
// One test per rule plus its boundary, not a large count. Every test uses a fixed "now" of 1 December 2026 at 12:30.
class OpenGameRankingTest {

    private val today = "2026-12-01"
    private val currentHour = 12

    // Pretend the user stands here. Every test venue is straight north of this point,
    // so a bigger latitude means further away.
    private val userLatitude = 53.35
    private val userLongitude = -6.26

    private val nearVenue = Venue(id = "near", name = "Near Pitch", latitude = 53.351, longitude = -6.26)
    private val farVenue = Venue(id = "far", name = "Far Pitch", latitude = 53.40, longitude = -6.26)
    private val allVenues = listOf(farVenue, nearVenue)

    // Builds a joinable game: open, Confirmed, 1 of 4 spots filled, tomorrow at 19:00.
    // Each test changes only the one field it is checking.
    private fun game(
        id: String,
        venueId: String = "near",
        date: String = "2026-12-02",
        slotHour: Int = 19,
        status: BookingStatus = BookingStatus.CONFIRMED,
        openGame: Boolean = true,
        totalSpots: Int = 4,
        filledSpots: Int = 1,
        playerIds: List<String> = emptyList()
    ): Booking {
        return Booking(
            id = id,
            venueId = venueId,
            date = date,
            slotHour = slotHour,
            status = status,
            openGame = openGame,
            totalSpots = totalSpots,
            filledSpots = filledSpots,
            playerIds = playerIds
        )
    }

    // The ids of the ranked games, in order, so a test can compare the order in one line
    private fun rankedIds(bookings: List<Booking>, latitude: Double?, longitude: Double?): List<String> {
        val ranked = OpenGameRanking.rankOpenGames(bookings, allVenues, latitude, longitude, today, currentHour)
        return ranked.map { it.booking.id }
    }

    // joinableGames

    // signed in as "me", mine has me in it and theirs does not, so only theirs is kept
    // the game with me in it is dropped whether I host it or joined it, both put me in playerIds
    @Test
    fun gameTheUserIsIn_isDropped_otherGamesKept() {
        val mine = game("mine", playerIds = listOf("host", "me"))
        val theirs = game("theirs", playerIds = listOf("host"))

        val result = OpenGameRanking.joinableGames(listOf(mine, theirs), today, currentHour, userId = "me")

        assertEquals(listOf(theirs), result)
    }

    // rankOpenGames has to pass the user on to joinableGames, otherwise the Open Games tab would still show my own games
    @Test
    fun rankedGames_leaveOutTheUsersOwnGames() {
        val mine = game("mine", playerIds = listOf("me"))
        val theirs = game("theirs", playerIds = listOf("host"))

        val ranked = OpenGameRanking.rankOpenGames(
            bookings = listOf(mine, theirs),
            venues = allVenues,
            userLatitude = userLatitude,
            userLongitude = userLongitude,
            today = today,
            currentHour = currentHour,
            userId = "me"
        )

        assertEquals(listOf("theirs"), ranked.map { it.booking.id })
    }

    @Test
    fun normalOpenGame_isKept() {
        val normal = game("normal")
        assertEquals(listOf(normal), OpenGameRanking.joinableGames(listOf(normal), today, currentHour))
    }

    @Test
    fun gameThatIsNotOpen_isDropped() {
        val closed = game("closed", openGame = false)
        assertEquals(emptyList<Booking>(), OpenGameRanking.joinableGames(listOf(closed), today, currentHour))
    }

    @Test
    fun cancelledGame_isDropped() {
        val cancelled = game("cancelled", status = BookingStatus.CANCELLED)
        assertEquals(emptyList<Booking>(), OpenGameRanking.joinableGames(listOf(cancelled), today, currentHour))
    }

    @Test
    fun fullGame_isDropped() {
        val full = game("full", totalSpots = 4, filledSpots = 4)
        assertEquals(emptyList<Booking>(), OpenGameRanking.joinableGames(listOf(full), today, currentHour))
    }

    @Test
    fun gameWithOneSpotLeft_isKept() {
        // Boundary: 3 of 4 is not full yet
        val almostFull = game("almost-full", totalSpots = 4, filledSpots = 3)
        assertEquals(listOf(almostFull), OpenGameRanking.joinableGames(listOf(almostFull), today, currentHour))
    }

    @Test
    fun gameThatStartedThisHour_isDropped() {
        // Today at 12:00 has started, because "now" is 12:30
        val started = game("started", date = today, slotHour = 12)
        assertEquals(emptyList<Booking>(), OpenGameRanking.joinableGames(listOf(started), today, currentHour))
    }

    @Test
    fun gameStartingNextHour_isKept() {
        // Boundary: today at 13:00 has not started yet
        val upcoming = game("upcoming", date = today, slotHour = 13)
        assertEquals(listOf(upcoming), OpenGameRanking.joinableGames(listOf(upcoming), today, currentHour))
    }

    // rankOpenGames

    @Test
    fun nearestVenueFirst_evenWhenItsDateIsLater() {
        // The far game is earlier, so only a distance first sort puts the near game on top
        val farEarly = game("far-early", venueId = "far", date = "2026-12-02")
        val nearLate = game("near-late", venueId = "near", date = "2026-12-05")

        val ranked = OpenGameRanking.rankOpenGames(listOf(farEarly, nearLate), allVenues, userLatitude, userLongitude, today, currentHour)

        assertEquals(listOf("near-late", "far-early"), ranked.map { it.booking.id })
        assertEquals("Near Pitch", ranked[0].venueName)
        // 0.001 degrees of latitude is about 111 metres
        assertEquals(111.2, ranked[0].distanceMetres!!, 1.0)
    }

    @Test
    fun sameVenue_sortsByDateThenHour() {
        val laterDate = game("later-date", date = "2026-12-03", slotHour = 10)
        val sameDayLate = game("same-day-late", date = "2026-12-02", slotHour = 20)
        val sameDayEarly = game("same-day-early", date = "2026-12-02", slotHour = 18)

        val ids = rankedIds(listOf(laterDate, sameDayLate, sameDayEarly), userLatitude, userLongitude)

        assertEquals(listOf("same-day-early", "same-day-late", "later-date"), ids)
    }

    @Test
    fun unknownPosition_hasNoDistancesAndSortsByDateThenHour() {
        // The far game is earlier, and with no position the date decides the order
        val farEarly = game("far-early", venueId = "far", date = "2026-12-02")
        val nearLate = game("near-late", venueId = "near", date = "2026-12-03")

        val ranked = OpenGameRanking.rankOpenGames(listOf(nearLate, farEarly), allVenues, null, null, today, currentHour)

        assertEquals(listOf("far-early", "near-late"), ranked.map { it.booking.id })
        assertNull(ranked[0].distanceMetres)
        assertNull(ranked[1].distanceMetres)
    }

    @Test
    fun gameWithMissingVenue_showsTheVenueIdAndSortsLast() {
        // The missing venue game is the earliest, so only the null distance rule puts it last
        val missing = game("missing", venueId = "gone", date = "2026-12-02")
        val known = game("known", venueId = "far", date = "2026-12-09")

        val ranked = OpenGameRanking.rankOpenGames(listOf(missing, known), allVenues, userLatitude, userLongitude, today, currentHour)

        assertEquals(listOf("known", "missing"), ranked.map { it.booking.id })
        assertEquals("gone", ranked[1].venueName)
        assertNull(ranked[1].distanceMetres)
    }
}
