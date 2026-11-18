package com.group24_msd_project.data

// What happened when the user tried to sign up, sign in or reset a password.
// The screen turns each case into a message from strings.xml.
// A sealed class, not an enum, so Success can carry the user ID.
// The local checks (email shape, password length, matching passwords, username shape) are in SignUpValidator.
// These cases are the ones only Firebase or Firestore can answer.
sealed class AuthResult {

    // It worked. Holds the Firebase user ID. For a password reset it holds an empty string.
    data class Success(val userId: String) : AuthResult()

    // Sign up: another account already uses this email.
    data object EmailInUse : AuthResult()

    // Sign up: another user already has this username.
    data object UsernameTaken : AuthResult()

    // Sign in: the email or password is wrong. One case for both, so we never reveal which one.
    data object WrongCredentials : AuthResult()

    // No network, so Firebase could not be reached.
    data object NoNetwork : AuthResult()

    // Anything else went wrong. The screen shows a general error message.
    data object UnknownError : AuthResult()
}
