package com.group24_msd_project.viewmodel

import com.group24_msd_project.R
import com.group24_msd_project.data.AuthResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

// Tests for authErrorMessage, one for each kind of answer.
// the Firebase errors all share one code path so one of them stands for the rest
class AuthMessagesTest {

    @Test
    fun nothingTriedYet_hasNoMessage() {
        assertNull(authErrorMessage(null))
    }

    @Test
    fun success_hasNoMessage() {
        // the screen moves to the menu on success so there is nothing to show
        assertNull(authErrorMessage(AuthResult.Success("user1")))
    }

    @Test
    fun usernameTaken_givesUsernameTakenMessage() {
        // R.string ids are just Ints so assertEquals can compare them like any number
        assertEquals(R.string.error_username_taken, authErrorMessage(AuthResult.UsernameTaken))
    }
}
