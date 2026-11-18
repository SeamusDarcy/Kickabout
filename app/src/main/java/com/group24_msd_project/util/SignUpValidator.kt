package com.group24_msd_project.util

// The sign up rules that need no network, checked before we call Firebase.
// Plain Kotlin with no Android, so it can be unit tested on its own.
// One function per rule, because the screen shows an error under each field and several can fail at once.
// "Username taken" is not here. It needs Firestore, so AuthRepository checks it.
// Firebase also rejects bad emails and short passwords itself, so these are quick pre-checks.
object SignUpValidator {

    // Firebase's own minimum, so a password this short would be refused anyway.
    private const val MIN_PASSWORD_LENGTH = 6
    private const val MIN_USERNAME_LENGTH = 3
    private const val MAX_USERNAME_LENGTH = 20

    // True if the email has some text, one @, and a dot with text on both sides after the @.
    // A small hand rule, not android.util.Patterns, because that class is Android code and breaks unit tests.
    fun emailLooksValid(email: String): Boolean {
        if (email.contains(" ")) {
            return false
        }
        val atPosition = email.indexOf('@')
        val hasTextBeforeAt = atPosition >= 1
        if (!hasTextBeforeAt) {
            return false
        }
        val hasSecondAt = email.indexOf('@', atPosition + 1) != -1
        if (hasSecondAt) {
            return false
        }
        val domain = email.substring(atPosition + 1)
        val lastDot = domain.lastIndexOf('.')
        return lastDot > 0 && lastDot < domain.length - 1
    }

    // True if the password is at least 6 characters.
    fun passwordLongEnough(password: String): Boolean {
        return password.length >= MIN_PASSWORD_LENGTH
    }

    // True if both password fields hold exactly the same text.
    fun passwordsMatch(password: String, confirmPassword: String): Boolean {
        return password == confirmPassword
    }

    // True if the username is 3 to 20 characters and every one is a letter or a number.
    // isLetterOrDigit also accepts accented letters such as fadas, which suits Irish names.
    // It rejects commas, which keeps the comma separated lists in Converters.kt safe.
    fun usernameValid(username: String): Boolean {
        if (username.length !in MIN_USERNAME_LENGTH..MAX_USERNAME_LENGTH) {
            return false
        }
        for (character in username) {
            if (!character.isLetterOrDigit()) {
                return false
            }
        }
        return true
    }
}
