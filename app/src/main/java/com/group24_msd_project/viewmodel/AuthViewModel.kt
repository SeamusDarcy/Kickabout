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

    // TODO(Jonah): the backend is finished, the screen is not. To link it up fully:
    //  1. LoginScreen: add a "Forgot password?" link under the password field. Tapping it calls
    //     authViewModel.sendPasswordReset(email) with the email already typed in the email field
    //     (or open a small dialog or screen that asks for the email and then calls it).
    //  2. Watch authViewModel.resetResult with collectAsState(), NOT authResult. LoginScreen moves to the
    //     Map when authResult is Success, resetResult is separate so a sent link never looks like a sign in.
    //  3. Show the result:
    //       Success      -> new string in BOTH strings.xml files, for example "If an account exists, we sent a reset link"
    //                       (same text whether or not the email has an account, on purpose)
    //       NoNetwork or UnknownError -> authErrorMessage(resetResult), same helper as sign in
    //       bad email shape -> already in fieldErrors.emailInvalid, reuse the existing error_email_invalid text
    //  4. Reuse authViewModel.loading to show the spinner and turn the link off while waiting.
    //  5. Call clearResult() when the screen is left so an old message does not come back.
    //  6. Delete this TODO when it is done. Seamus will check the Irish string and test the email on a phone.
    // Checks the email shape locally, then asks the repository to send the reset link.
    // Shares loading and fieldErrors (emailInvalid) with signIn, only one screen is open at a time
    fun sendPasswordReset(email: String) {
        val emailBad = !SignUpValidator.emailLooksValid(email)
        _fieldErrors.value = AuthFieldErrors(emailInvalid = emailBad)
        _resetResult.value = null // old message goes before a new try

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
