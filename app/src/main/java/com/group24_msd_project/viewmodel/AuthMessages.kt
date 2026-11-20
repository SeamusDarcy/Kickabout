package com.group24_msd_project.viewmodel

import com.group24_msd_project.R
import com.group24_msd_project.data.AuthResult

// Picks which message from strings.xml the screen shows for a Firebase answer.
// Register and Login both use the when is only written once for both screens
// gives back string id not text, only screen can turn an id into words (stringResource)
// ^ also keeps it out of Android so it runs in  normal unit test

// top level fun, not inside a class or object, kotlin lets a function sit on its own in a file
// java it would have to be a static method on some class
// Int? because null means there is no error message to show
fun authErrorMessage(result: AuthResult?): Int? {
    // when with is checks which case of the sealed class it is, same as the BookingResult one
    // when is used as a value here so whatever branch matches is what gets returned
    // when is similar to a switch statement in java
    return when (result) {
        null -> null // nothing tried yet, so no message
        is AuthResult.Success -> null // worked, screen moves on instead of showing text
        AuthResult.EmailInUse -> R.string.error_email_in_use // no 'is' needed for data objects, some Results are classes instead so need to check the actual data, here there is only one of each so it just checks equals
        AuthResult.UsernameTaken -> R.string.error_username_taken
        AuthResult.WrongCredentials -> R.string.error_wrong_credentials // one message for both wrong email and wrong password
        AuthResult.NoNetwork -> R.string.error_no_network
        AuthResult.UnknownError -> R.string.error_unknown
    }
    // no else branch because the class is sealed, so knows every case is covered
    // if a new AuthResult is ever added this stops compiling until it gets a message, which is what we want
}
