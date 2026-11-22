package com.group24_msd_project.util

import com.group24_msd_project.data.Booking
import com.group24_msd_project.data.BookingResult
import com.group24_msd_project.data.BookingStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

// Tests for the join rules, one per rule and boundary.
// Every test starts from the same open game with 4 spots and 2 filled, the host and one friend.
class GameJoinTest {

    private val openGame = Booking(
        id = "game",
        hostId = "host",
        openGame = true,
        totalSpots = 4,
        filledSpots = 2,
        playerIds = listOf("host", "friend")
    )

    @Test
    fun missingGame_isBookingChanged() {
        assertEquals(BookingResult.BookingChanged, GameJoin.checkJoin(null, "me"))
    }

    // not CONFIRMED and not open are the same if line, so the cancelled test stands for both
    @Test
    fun cancelledGame_isBookingChanged() {
        val cancelled = openGame.copy(status = BookingStatus.CANCELLED)

        assertEquals(BookingResult.BookingChanged, GameJoin.checkJoin(cancelled, "me"))
    }

    @Test
    fun alreadyInTheGame_isAlreadyHasBooking() {
        assertEquals(BookingResult.AlreadyHasBooking, GameJoin.checkJoin(openGame, "friend"))
    }

    // 4 of 4 is right on the limit
    @Test
    fun everySpotTaken_isGameFull() {
        val full = openGame.copy(filledSpots = 4, playerIds = listOf("host", "a", "b", "c"))

        assertEquals(BookingResult.GameFull, GameJoin.checkJoin(full, "me"))
    }

    // 3 of 4 is one under the limit, so the last spot is still free
    @Test
    fun oneSpotLeft_canJoin() {
        val oneLeft = openGame.copy(filledSpots = 3, playerIds = listOf("host", "a", "b"))

        assertNull(GameJoin.checkJoin(oneLeft, "me"))
    }

    // withPlayer adds the user to the end of the players and one to the spots, and nothing else changes
    @Test
    fun withPlayer_addsTheUserAndOneSpot() {
        val joined = GameJoin.withPlayer(openGame, "me")

        assertEquals(listOf("host", "friend", "me"), joined.playerIds)
        assertEquals(3, joined.filledSpots)
        assertEquals(openGame.copy(playerIds = joined.playerIds, filledSpots = 3), joined)
    }
}
