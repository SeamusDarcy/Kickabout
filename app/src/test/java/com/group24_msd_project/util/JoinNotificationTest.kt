package com.group24_msd_project.util

import com.group24_msd_project.data.Booking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

// Tests for when the host is told someone joined, one per rule and boundary.
// Every test is from the point of view of the user "me".
class JoinNotificationTest {

    // an open game that "me" hosts, 4 spots and only the host in it so far
    private val myGame = Booking(
        id = "game",
        hostId = "me",
        openGame = true,
        totalSpots = 4,
        filledSpots = 1,
        playerIds = listOf("me")
    )

    @Test
    fun someoneJoinedMyGame_notifies() {
        val afterJoin = myGame.copy(filledSpots = 2, playerIds = listOf("me", "friend"))

        assertTrue(JoinNotification.shouldNotify(myGame, afterJoin, "me"))
    }

    // not the host and nobody signed in are the same if line, so this one test covers both
    @Test
    fun gameSomeoneElseHosts_doesNotNotify() {
        val theirGame = myGame.copy(hostId = "friend", playerIds = listOf("friend"))
        val afterJoin = theirGame.copy(filledSpots = 2, playerIds = listOf("friend", "other"))

        assertFalse(JoinNotification.shouldNotify(theirGame, afterJoin, "me"))
    }

    // making a private game open takes filledSpots from 0 to 1 but adds nobody to playerIds, so it is not a join
    @Test
    fun hostMakingTheGameOpen_doesNotNotify() {
        val privateGame = myGame.copy(openGame = false, totalSpots = 0, filledSpots = 0)
        val nowOpen = privateGame.copy(openGame = true, totalSpots = 4, filledSpots = 1)

        assertFalse(JoinNotification.shouldNotify(privateGame, nowOpen, "me"))
    }

    @Test
    fun noOldRow_doesNotNotify() {
        assertFalse(JoinNotification.shouldNotify(null, myGame, "me"))
    }
}
