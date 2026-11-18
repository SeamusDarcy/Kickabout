package com.group24_msd_project.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

// Tests for the sign up rules, one test per rule and its boundary.
class SignUpValidatorTest {

    // emailLooksValid

    @Test
    fun normalEmail_looksValid() {
        assertTrue(SignUpValidator.emailLooksValid("seamus@example.com"))
    }

    @Test
    fun emailWithNoAtSign_isRejected() {
        assertFalse(SignUpValidator.emailLooksValid("seamus.example.com"))
    }

    @Test
    fun emailWithNoDotAfterAt_isRejected() {
        assertFalse(SignUpValidator.emailLooksValid("seamus@example"))
    }

    @Test
    fun emailWithTwoAtSigns_isRejected() {
        assertFalse(SignUpValidator.emailLooksValid("sea@mus@example.com"))
    }

    // passwordLongEnough

    @Test
    fun passwordOfFiveCharacters_isTooShort() {
        assertFalse(SignUpValidator.passwordLongEnough("abcde"))
    }

    @Test
    fun passwordOfSixCharacters_isLongEnough() {
        assertTrue(SignUpValidator.passwordLongEnough("abcdef"))
    }

    // passwordsMatch

    @Test
    fun samePasswordTwice_matches() {
        assertTrue(SignUpValidator.passwordsMatch("abcdef", "abcdef"))
    }

    @Test
    fun differentPasswords_doNotMatch() {
        assertFalse(SignUpValidator.passwordsMatch("abcdef", "abcdeg"))
    }

    // usernameValid, the length boundaries are 2, 3, 20 and 21

    @Test
    fun usernameOfTwoCharacters_isTooShort() {
        assertFalse(SignUpValidator.usernameValid("ab"))
    }

    @Test
    fun usernameOfThreeCharacters_isValid() {
        assertTrue(SignUpValidator.usernameValid("abc"))
    }

    @Test
    fun usernameOfTwentyCharacters_isValid() {
        assertTrue(SignUpValidator.usernameValid("a".repeat(20)))
    }

    @Test
    fun usernameOfTwentyOneCharacters_isTooLong() {
        assertFalse(SignUpValidator.usernameValid("a".repeat(21)))
    }

    @Test
    fun usernameWithASymbol_isRejected() {
        assertFalse(SignUpValidator.usernameValid("sea,mus"))
    }
}
