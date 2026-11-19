package com.group24_msd_project.viewmodel

// Which sign up fields the local checks rejected, so the screen can show an error under each one.
// true means that field has a problem, all false means everything passed.
// Not in the data folder because it is only for the screen and never gets saved anywhere.
// Every field has a default of false so AuthFieldErrors() on its own means no errors, same default idea as the entities.
data class AuthFieldErrors(
    val emailInvalid: Boolean = false,
    val passwordTooShort: Boolean = false,
    val passwordsDoNotMatch: Boolean = false,
    val usernameInvalid: Boolean = false
) {
    // true if any one field failed, the ViewModel uses this to decide whether to bother calling Firebase
    // a function inside a data class works just like a method in a java class, it can read the fields above
    fun hasErrors(): Boolean {
        return emailInvalid || passwordTooShort || passwordsDoNotMatch || usernameInvalid
    }
}
