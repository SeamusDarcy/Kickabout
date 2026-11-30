package com.group24_msd_project.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.group24_msd_project.PitchBookingApp
import com.group24_msd_project.data.AuthResult
import com.group24_msd_project.util.SignUpValidator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

// Data for the Sign In and Sign Up screens.
// Checks the form with SignUpValidator first, then asks AuthRepository to talk to Firebase.
// extends AndroidViewModel same as the other ViewModels so it can reach PitchBookingApp through application
class AuthViewModel(application: Application) : AndroidViewModel(application) {

    // as is just kotlin syntax for cast, application is a plain Application so cast it to ours to reach authRepository
    private val authRepository = (application as PitchBookingApp).authRepository

    // private mutable one the ViewModel writes to, public read only one the screen watches
    // the underscore is just a naming habit for the private version, same pattern as BookingViewModel
    // null means nothing has been tried yet, so the screen shows nothing
    private val _authResult = MutableStateFlow<AuthResult?>(null)
    val authResult: StateFlow<AuthResult?> = _authResult

    // true while we wait for Firebase, the screen uses it to show a spinner and turn the button off so it cant be pressed twice
    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    // which fields failed the local checks, all false at the start
    private val _fieldErrors = MutableStateFlow(AuthFieldErrors())
    val fieldErrors: StateFlow<AuthFieldErrors> = _fieldErrors

    // Runs the four local rules, and only if they all pass does it call Firebase.
    // no network needed for the local rules so the user gets the field errors straight away
    fun signUp(email: String, password: String, confirmPassword: String, username: String) {
        val errors = AuthFieldErrors(
            // the validator functions say true when the field is good, so ! flips it to mean there is an error
            emailInvalid = !SignUpValidator.emailLooksValid(email),
            passwordTooShort = !SignUpValidator.passwordLongEnough(password),
            passwordsDoNotMatch = !SignUpValidator.passwordsMatch(password, confirmPassword),
            usernameInvalid = !SignUpValidator.usernameValid(username)
        )
        _fieldErrors.value = errors
        // wipe the last Firebase answer, or an old "email in use" would stay on screen after the next press
        _authResult.value = null

        if (errors.hasErrors()) {
            // stop here, nothing is sent to Firebase and the screen shows the errors under the fields
            return
        }

        // launch starts a coroutine in viewModelScope, so it is cancelled by itself if the screen is closed
        // needed because signUp in the repository is a suspend fun and can only be called from a coroutine
        viewModelScope.launch {
            _loading.value = true
            _authResult.value = authRepository.signUp(email, password, username)
            _loading.value = false
        }
    }

    // Only the email shape is checked locally here, a wrong password is something only Firebase can answer.
    fun signIn(email: String, password: String) {
        val emailBad = !SignUpValidator.emailLooksValid(email)
        _fieldErrors.value = AuthFieldErrors(emailInvalid = emailBad)
        _authResult.value = null // same as signUp, old message goes before a new try
        _resetResult.value = null // an old reset message would sit on top of the sign in one

        if (emailBad) {
            return
        }

        viewModelScope.launch {
            _loading.value = true
            _authResult.value = authRepository.signIn(email, password)
            _loading.value = false
        }
    }

    // Answer for the Forgot password screen, kept apart from authResult so a reset Success never looks like a sign in
    // (the Login screen moves to the Map when authResult is Success)
    // Success means the link was sent, or there is no account for that email, the screen says the same thing for both
    private val _resetResult = MutableStateFlow<AuthResult?>(null)
    val resetResult: StateFlow<AuthResult?> = _resetResult

    // Checks the email shape locally, then asks the repository to send the reset link.
    // Shares loading and fieldErrors (emailInvalid) with signIn, only one screen is open at a time
    fun sendPasswordReset(email: String) {
        val emailBad = !SignUpValidator.emailLooksValid(email)
        _fieldErrors.value = AuthFieldErrors(emailInvalid = emailBad)
        _resetResult.value = null // old message goes before a new try
        _authResult.value = null // same the other way, an old wrong details message goes too

        if (emailBad) {
            return
        }

        viewModelScope.launch {
            _loading.value = true
            _resetResult.value = authRepository.sendPasswordReset(email)
            _loading.value = false
        }
    }

    // Not a coroutine because signOut in the repository is instant and needs no network.
    // the cached bookings are cleared by the auth state listener in PitchBookingApp when sign out happens, nothing to do here
    fun signOut() {
        authRepository.signOut()
        clearResult()
    }

    // The ID of the signed in user or null if nobody is, the navigation can use this to pick Login or the Map on start.
    fun currentUserId(): String? {
        return authRepository.currentUserId()
    }

    // The screen calls this after it has shown the result, so the same message is not shown twice.
    // also wipes the field errors so a fresh screen starts clean
    fun clearResult() {
        _authResult.value = null
        _resetResult.value = null
        _fieldErrors.value = AuthFieldErrors()
    }
}
